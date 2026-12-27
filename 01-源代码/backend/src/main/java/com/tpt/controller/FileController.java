package com.tpt.controller;

import com.tpt.common.BusinessException;
import com.tpt.common.RequireRole;
import com.tpt.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传接口(作业附件等)
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    private static final long MAX_SIZE = 20L * 1024 * 1024;

    @Value("${tpt.upload-dir:./uploads}")
    private String uploadDir;

    @RequireRole
    @PostMapping("/upload")
    public Result<List<Map<String, Object>>> upload(@RequestParam("file") MultipartFile[] files) {
        List<Map<String, Object>> res = new ArrayList<>();
        if (files == null || files.length == 0) {
            throw new BusinessException(400, "未选择文件");
        }
        try {
            String month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
            // 统一使用绝对路径，避免 transferTo 与创建目录基准不一致
            Path root = Paths.get(uploadDir).toAbsolutePath().normalize();
            Path dir = root.resolve(month);
            Files.createDirectories(dir);
            for (MultipartFile f : files) {
                if (f.isEmpty()) {
                    continue;
                }
                if (f.getSize() > MAX_SIZE) {
                    throw new BusinessException(400, "文件 " + f.getOriginalFilename() + " 超过20MB限制");
                }
                String original = f.getOriginalFilename() == null ? "file" : f.getOriginalFilename();
                String ext = "";
                int dot = original.lastIndexOf('.');
                if (dot >= 0 && dot < original.length() - 1) {
                    ext = original.substring(dot);
                }
                String stored = UUID.randomUUID().toString().replace("-", "") + ext;
                f.transferTo(dir.resolve(stored).toFile());
                Map<String, Object> m = new HashMap<>();
                m.put("name", original);
                m.put("url", "/files/" + month + "/" + stored);
                m.put("size", f.getSize());
                res.add(m);
            }
            return Result.ok(res);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(500, "文件上传失败: " + e.getMessage());
        }
    }
}
