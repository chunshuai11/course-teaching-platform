package com.tpt.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 在线评测服务：编译并运行学生提交的Java代码，与测试用例比对
 * 说明：评测在独立进程中执行，限时限内存，适用于课程实践环境。
 */
@Slf4j
@Service
public class JudgeService {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Value("${tpt.judge.work-dir:./judge-work}")
    private String workDir;

    /** 生产 Linux 环境开启：未联网命名空间 + judger 低权限用户运行学生代码 */
    @Value("${tpt.judge.sandbox-enabled:false}")
    private boolean sandboxEnabled;

    public static class CaseResult {
        public int index;
        public String input;
        public String expected;
        public String actual;
        public boolean pass;
        public String error;
        public long timeMs;
    }

    public Map<String, Object> runJava(String code, String testCasesJson, int timeLimitMs) {
        Map<String, Object> res = new HashMap<>();
        List<CaseResult> cases = new ArrayList<>();
        long startTotal = System.currentTimeMillis();
        try {
            Path dir = Files.createDirectories(Paths.get(workDir, "judge-" + UUID.randomUUID()))
                    .toAbsolutePath().normalize();
            Path source = dir.resolve("Main.java");
            Files.write(source, code.getBytes(StandardCharsets.UTF_8));

            // 1. 编译
            JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
            if (compiler == null) {
                throw new IllegalStateException("当前环境不是JDK，无法使用系统编译器");
            }
            DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
            StandardJavaFileManager fm = compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8);
            Iterable<? extends JavaFileObject> units = fm.getJavaFileObjects(source.toFile());
            List<String> options = new ArrayList<>();
            options.add("-encoding");
            options.add("UTF-8");
            options.add("-proc:none");
            options.add("-d");
            options.add(dir.toString());
            boolean ok = compiler.getTask(null, fm, diagnostics, options, null, units).call();
            fm.close();
            if (!ok) {
                StringBuilder sb = new StringBuilder();
                for (Diagnostic<? extends JavaFileObject> d : diagnostics.getDiagnostics()) {
                    sb.append("第").append(d.getLineNumber()).append("行: ")
                            .append(d.getMessage(null)).append("\n");
                }
                res.put("compileOk", false);
                res.put("compileMessage", sb.toString());
                res.put("status", "COMPILE_ERROR");
                res.put("cases", cases);
                res.put("passed", 0);
                res.put("total", 0);
                res.put("score", 0);
                return res;
            }
            res.put("compileOk", true);
            res.put("compileMessage", "编译成功");

            // 2. 解析测试用例并逐组运行
            List<Map<String, String>> tcList = parseCases(testCasesJson);
            int passed = 0;
            for (int i = 0; i < tcList.size(); i++) {
                Map<String, String> tc = tcList.get(i);
                CaseResult cr = runCase(dir, tc.get("input"), tc.get("expected"), timeLimitMs);
                cr.index = i + 1;
                if (cr.pass) {
                    passed++;
                }
                cases.add(cr);
            }
            int total = tcList.size();
            res.put("cases", cases);
            res.put("passed", passed);
            res.put("total", total);
            if (total == 0) {
                res.put("status", "NO_CASES");
                res.put("score", 0);
            } else if (passed == total) {
                res.put("status", "PASS");
                res.put("score", 100);
            } else {
                res.put("status", "FAIL");
                res.put("score", (int) Math.round(passed * 100.0 / total));
            }
            res.put("timeMs", System.currentTimeMillis() - startTotal);
            // 清理临时目录
            deleteDir(dir.toFile());
            return res;
        } catch (Exception e) {
            log.error("评测失败", e);
            res.put("compileOk", false);
            res.put("compileMessage", "评测系统错误: " + e.getMessage());
            res.put("status", "SYSTEM_ERROR");
            res.put("cases", cases);
            res.put("passed", 0);
            res.put("total", 0);
            res.put("score", 0);
            return res;
        }
    }

    private CaseResult runCase(Path dir, String input, String expected, int timeLimitMs) {
        CaseResult cr = new CaseResult();
        cr.input = input;
        cr.expected = expected;
        long start = System.currentTimeMillis();
        Process process = null;
        try {
            List<String> command = new ArrayList<>();
            if (sandboxEnabled) {
                // 新网络命名空间（无外网）+ 低权限用户 judger，避免学生代码以 root 读写服务器文件
                command.add("/usr/bin/unshare");
                command.add("-n");
                command.add("--");
                command.add("/usr/sbin/runuser");
                command.add("-u");
                command.add("judger");
                command.add("--");
                command.add("/usr/bin/java");
            } else {
                command.add("java");
            }
            command.add("-Xmx128m");
            command.add("-Dfile.encoding=UTF-8");
            command.add("-cp");
            command.add(dir.toString());
            command.add("Main");
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.directory(dir.toFile());
            if (sandboxEnabled) {
                pb.environment().clear();
                pb.environment().put("PATH", "/usr/bin:/bin:/usr/sbin:/sbin");
                pb.environment().put("LANG", "C.UTF-8");
            }
            pb.redirectErrorStream(false);
            process = pb.start();
            ByteArrayOutputStream stdout = new ByteArrayOutputStream();
            ByteArrayOutputStream stderr = new ByteArrayOutputStream();
            Thread outThread = pump(process.getInputStream(), stdout);
            Thread errThread = pump(process.getErrorStream(), stderr);
            try (OutputStream os = process.getOutputStream()) {
                if (input != null && !input.isEmpty()) {
                    os.write(input.getBytes(StandardCharsets.UTF_8));
                    os.flush();
                }
            }
            boolean finished = process.waitFor(Math.max(timeLimitMs, 1000), TimeUnit.MILLISECONDS);
            if (!finished) {
                process.destroyForcibly();
                process.waitFor(3, TimeUnit.SECONDS);
                cr.error = "运行超时(超过 " + timeLimitMs + "ms)";
                cr.actual = new String(stdout.toByteArray(), StandardCharsets.UTF_8);
                cr.pass = false;
                return cr;
            }
            outThread.join(5000);
            errThread.join(5000);
            String out = new String(stdout.toByteArray(), StandardCharsets.UTF_8);
            String err = new String(stderr.toByteArray(), StandardCharsets.UTF_8);
            if (process.exitValue() != 0) {
                cr.error = "运行出错(退出码 " + process.exitValue() + "): " + abbreviate(err, 300);
                cr.actual = out;
                cr.pass = false;
                return cr;
            }
            cr.actual = out;
            cr.pass = normalize(out).equals(normalize(expected));
            if (!cr.pass && cr.error == null) {
                cr.error = "输出与期望不一致";
            }
            return cr;
        } catch (Exception e) {
            cr.error = "运行异常: " + e.getMessage();
            cr.pass = false;
            return cr;
        } finally {
            cr.timeMs = System.currentTimeMillis() - start;
            if (process != null) {
                process.destroyForcibly();
            }
        }
    }

    private Thread pump(InputStream in, ByteArrayOutputStream out) {
        Thread t = new Thread(() -> {
            byte[] buf = new byte[8192];
            try {
                int n;
                while ((n = in.read(buf)) != -1) {
                    if (out.size() < 256 * 1024) {
                        out.write(buf, 0, n);
                    }
                }
            } catch (Exception ignored) {
            }
        });
        t.setDaemon(true);
        t.start();
        return t;
    }

    private List<Map<String, String>> parseCases(String json) {
        try {
            if (json == null || json.trim().isEmpty()) {
                return new ArrayList<>();
            }
            return MAPPER.readValue(json, new TypeReference<List<Map<String, String>>>() {
            });
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private String normalize(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\r\n", "\n").trim();
    }

    private String abbreviate(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() > max ? s.substring(0, max) + "..." : s;
    }

    private void deleteDir(File dir) {
        if (!dir.exists()) {
            return;
        }
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isDirectory()) {
                    deleteDir(f);
                } else {
                    f.delete();
                }
            }
        }
        dir.delete();
    }
}
