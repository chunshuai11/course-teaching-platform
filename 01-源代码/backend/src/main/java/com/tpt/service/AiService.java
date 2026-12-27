package com.tpt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tpt.common.BusinessException;
import com.tpt.common.UserContext;
import com.tpt.entity.AiMessage;
import com.tpt.entity.AiSession;
import com.tpt.entity.Course;
import com.tpt.entity.Homework;
import com.tpt.entity.KnowledgePoint;
import com.tpt.entity.PointLink;
import com.tpt.entity.Question;
import com.tpt.entity.QuestionType;
import com.tpt.mapper.AiMessageMapper;
import com.tpt.mapper.AiSessionMapper;
import com.tpt.mapper.CourseMapper;
import com.tpt.mapper.HomeworkMapper;
import com.tpt.mapper.KnowledgePointMapper;
import com.tpt.mapper.PointLinkMapper;
import com.tpt.mapper.QuestionMapper;
import com.tpt.mapper.QuestionTypeMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 课程AI助教服务
 * 支持两种模式：未配置大模型API时使用内置规则引擎；配置后调用大模型(默认DeepSeek)。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AiService {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final AiSessionMapper sessionMapper;
    private final AiMessageMapper messageMapper;
    private final HomeworkMapper homeworkMapper;
    private final CourseMapper courseMapper;
    private final KnowledgePointMapper pointMapper;
    private final PointLinkMapper pointLinkMapper;
    private final QuestionMapper questionMapper;
    private final QuestionTypeMapper questionTypeMapper;
    private final com.tpt.mapper.ExperimentMapper experimentMapper;

    @Value("${tpt.ai.enabled:true}")
    private boolean aiEnabled;

    @Value("${tpt.ai.base-url:https://api.deepseek.com}")
    private String aiBaseUrl;

    @Value("${tpt.ai.api-key:}")
    private String aiApiKey;

    @Value("${tpt.ai.model:deepseek-chat}")
    private String aiModel;

    public List<Map<String, Object>> sessionList() {
        Long studentId = UserContext.userId();
        List<AiSession> list = sessionMapper.selectList(new LambdaQueryWrapper<AiSession>()
                .eq(AiSession::getStudentId, studentId)
                .orderByDesc(AiSession::getUpdatedAt));
        List<Map<String, Object>> res = new ArrayList<>();
        for (AiSession s : list) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", s.getId());
            m.put("title", s.getTitle());
            m.put("courseId", s.getCourseId());
            m.put("homeworkId", s.getHomeworkId());
            m.put("createdAt", s.getCreatedAt());
            m.put("updatedAt", s.getUpdatedAt());
            Long count = messageMapper.selectCount(new LambdaQueryWrapper<AiMessage>()
                    .eq(AiMessage::getSessionId, s.getId()));
            m.put("messageCount", count);
            res.add(m);
        }
        return res;
    }

    public AiSession createSession(String title, Long courseId, Long homeworkId) {
        AiSession s = new AiSession();
        s.setStudentId(UserContext.userId());
        s.setTitle(StringUtils.defaultIfBlank(title, "新会话"));
        s.setCourseId(courseId);
        s.setHomeworkId(homeworkId);
        sessionMapper.insert(s);
        return s;
    }

    public List<AiMessage> messages(Long sessionId) {
        AiSession s = sessionMapper.selectById(sessionId);
        if (s == null || !s.getStudentId().equals(UserContext.userId())) {
            throw new BusinessException(403, "无权访问该会话");
        }
        return messageMapper.selectList(new LambdaQueryWrapper<AiMessage>()
                .eq(AiMessage::getSessionId, sessionId)
                .orderByAsc(AiMessage::getId));
    }

    @Transactional
    public Map<String, Object> chat(Long sessionId, String message) {
        AiSession session = sessionMapper.selectById(sessionId);
        if (session == null || !session.getStudentId().equals(UserContext.userId())) {
            throw new BusinessException(403, "会话不存在");
        }
        if (StringUtils.isBlank(message)) {
            throw new BusinessException(400, "消息不能为空");
        }
        AiMessage userMsg = new AiMessage();
        userMsg.setSessionId(sessionId);
        userMsg.setRole("user");
        userMsg.setContent(message);
        messageMapper.insert(userMsg);

        String reply = generateReply(session, message);

        AiMessage aiMsg = new AiMessage();
        aiMsg.setSessionId(sessionId);
        aiMsg.setRole("assistant");
        aiMsg.setContent(reply);
        messageMapper.insert(aiMsg);
        session.setUpdatedAt(LocalDateTime.now());
        sessionMapper.updateById(session);

        Map<String, Object> res = new HashMap<>();
        res.put("message", aiMsg);
        res.put("sessionId", sessionId);
        return res;
    }

    /** 根据作业自动生成AI解析并创建会话(重复解析复用已有会话) */
    @Transactional
    public Map<String, Object> analyzeHomework(Long homeworkId) {
        Homework h = homeworkMapper.selectById(homeworkId);
        if (h == null) {
            throw new BusinessException(404, "作业不存在");
        }
        Long studentId = UserContext.userId();
        AiSession session = sessionMapper.selectOne(new LambdaQueryWrapper<AiSession>()
                .eq(AiSession::getStudentId, studentId)
                .eq(AiSession::getHomeworkId, homeworkId)
                .orderByDesc(AiSession::getId)
                .last("LIMIT 1"));
        AiMessage aiMsg;
        if (session == null) {
            session = new AiSession();
            session.setStudentId(studentId);
            session.setTitle("AI解析：" + h.getTitle());
            session.setCourseId(h.getCourseId());
            session.setHomeworkId(homeworkId);
            sessionMapper.insert(session);
            aiMsg = new AiMessage();
            aiMsg.setSessionId(session.getId());
            aiMsg.setRole("assistant");
            aiMsg.setContent(buildHomeworkAnalysis(h, true));
            messageMapper.insert(aiMsg);
        } else {
            List<AiMessage> last = messageMapper.selectList(new LambdaQueryWrapper<AiMessage>()
                    .eq(AiMessage::getSessionId, session.getId())
                    .orderByDesc(AiMessage::getId)
                    .last("LIMIT 1"));
            aiMsg = last.isEmpty() ? null : last.get(0);
            if (aiMsg == null) {
                aiMsg = new AiMessage();
                aiMsg.setSessionId(session.getId());
                aiMsg.setRole("assistant");
                aiMsg.setContent(buildHomeworkAnalysis(h, true));
                messageMapper.insert(aiMsg);
            }
        }
        Map<String, Object> res = new HashMap<>();
        res.put("session", session);
        res.put("message", aiMsg);
        return res;
    }

    // ---------------- 回复生成 ----------------

    private String generateReply(AiSession session, String message) {
        if (aiEnabled && StringUtils.isNotBlank(aiApiKey)) {
            try {
                return callLlm(session, message);
            } catch (Exception e) {
                log.warn("大模型调用失败，回退规则引擎: {}", e.getMessage());
            }
        }
        return ruleReply(session, message);
    }

    private String ruleReply(AiSession session, String message) {
        // 问候
        if (isGreeting(message)) {
            return "你好！我是课程AI助教 🤖\n"
                    + "我可以帮你：\n"
                    + "1. 解析作业题目，给出解题思路（在作业页点击\"AI解析\"或直接问我）\n"
                    + "2. 讲解课程知识点，请告诉我知识点或关键词\n"
                    + "3. 查找相关练习题与参考答案解析\n\n"
                    + "请直接输入你的问题，例如：\"帮我解析第3次作业\"、\"讲讲二叉树的遍历\"";
        }
        // 作业解析
        if (session.getHomeworkId() != null || containsAny(message, "作业", "解析", "题目", "这道题", "怎么做")) {
            Homework h = session.getHomeworkId() != null
                    ? homeworkMapper.selectById(session.getHomeworkId()) : null;
            if (h != null) {
                return buildHomeworkAnalysis(h, true);
            }
            // 没有绑定作业时按关键词找题
            String qa = answerByQuestions(message);
            if (qa != null) {
                return qa;
            }
        }
        // 知识点讲解
        String kp = answerByKnowledge(message);
        if (kp != null) {
            return kp;
        }
        // 题目检索
        String qa = answerByQuestions(message);
        if (qa != null) {
            return qa;
        }
        // 实验检索
        String ea = answerByExperiments(message);
        if (ea != null) {
            return ea;
        }
        return buildFallback(session, message);
    }

    /** 按实验标题/要求检索 */
    private String answerByExperiments(String message) {
        List<com.tpt.entity.Experiment> all = experimentMapper.selectList(
                new LambdaQueryWrapper<com.tpt.entity.Experiment>()
                        .orderByDesc(com.tpt.entity.Experiment::getId)
                        .last("LIMIT 200"));
        com.tpt.entity.Experiment best = null;
        double bestScore = 0;
        for (com.tpt.entity.Experiment e : all) {
            double score = dice(message, e.getTitle());
            if (StringUtils.isNotBlank(e.getDescription())) {
                score = Math.max(score, dice(message, plainText(e.getDescription())) * 0.6);
            }
            if (score > bestScore) {
                bestScore = score;
                best = e;
            }
        }
        if (best != null && bestScore >= 0.25) {
            return "🧪 找到相关实验：「" + best.getTitle() + "」\n\n"
                    + abbreviate(plainText(best.getDescription()), 200)
                    + "\n\n你可以到\"实验练习\"模块中打开该实验，在线编写代码并提交评测。";
        }
        return null;
    }

    private boolean isGreeting(String message) {
        String m = message.trim();
        return containsAny(m, "你好", "您好", "hi", "hello", "在吗", "早上好", "晚上好", "谢谢");
    }

    private boolean containsAny(String text, String... keys) {
        if (text == null) {
            return false;
        }
        String t = text.toLowerCase();
        for (String k : keys) {
            if (t.contains(k.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    /** 生成作业AI解析 */
    private String buildHomeworkAnalysis(Homework h, boolean withGuidance) {
        StringBuilder sb = new StringBuilder();
        sb.append("📚 作业解析：").append(h.getTitle()).append("\n\n");
        Course c = courseMapper.selectById(h.getCourseId());
        sb.append("所属课程：").append(c == null ? "" : c.getName()).append("\n");
        if (h.getDeadline() != null) {
            sb.append("截止时间：").append(h.getDeadline()).append("\n");
        }
        String plain = plainText(h.getContent());
        if (StringUtils.isNotBlank(plain)) {
            sb.append("\n【作业要求】\n").append(abbreviate(plain, 300)).append("\n");
        }
        // 关联知识点
        List<KnowledgePoint> kps = kpsOf("homework", h.getId());
        if (!kps.isEmpty()) {
            sb.append("\n【涉及知识点】\n");
            for (KnowledgePoint kp : kps) {
                sb.append("· ").append(kp.getName());
                if (StringUtils.isNotBlank(kp.getDescription())) {
                    sb.append("：").append(abbreviate(plainText(kp.getDescription()), 120));
                }
                sb.append("\n");
            }
        }
        // 相关题目
        List<Question> related = relatedQuestions(kps, plain);
        if (!related.isEmpty()) {
            sb.append("\n【相关练习题】(可参考解题方法)\n");
            int n = Math.min(3, related.size());
            for (int i = 0; i < n; i++) {
                Question q = related.get(i);
                sb.append(i + 1).append(". ").append(abbreviate(plainText(q.getStem()), 100)).append("\n");
                if (StringUtils.isNotBlank(q.getAnalysis())) {
                    sb.append("   解析：").append(abbreviate(plainText(q.getAnalysis()), 150)).append("\n");
                }
            }
        }
        if (withGuidance) {
            sb.append("\n【解题思路建议】\n");
            sb.append("1. 先通读作业要求，明确输入输出或交付物；\n");
            sb.append("2. 拆解问题为若干子问题，对应上述知识点逐个击破；\n");
            sb.append("3. 完成初稿后对照题目要求自查，注意边界情况；\n");
            sb.append("4. 如有编程题，可到\"实验在线评测\"模块提交代码自动验证。\n");
        }
        return sb.toString();
    }

    /** 按知识点关键词讲解 */
    private String answerByKnowledge(String message) {
        List<KnowledgePoint> points = pointMapper.selectList(null);
        String normalizedMsg = normalize(message);
        KnowledgePoint best = null;
        double bestScore = 0;
        for (KnowledgePoint p : points) {
            double score = dice(message, p.getName());
            // 知识点名完整出现在问题中，视为强匹配
            String np = normalize(p.getName());
            if (np.length() >= 2 && normalizedMsg.contains(np)) {
                score = Math.max(score, 0.65);
            }
            // 名称+描述的三字词命中加成，覆盖"事务ACID"这类跨字段问法
            score += 0.4 * threeGramBoost(message, p.getName() + " " + p.getDescription());
            if (score > bestScore) {
                bestScore = score;
                best = p;
            }
        }
        if (best != null && bestScore >= 0.3) {
            StringBuilder sb = new StringBuilder();
            sb.append("📖 知识点：").append(best.getName()).append("\n\n");
            if (StringUtils.isNotBlank(best.getDescription())) {
                sb.append(plainText(best.getDescription())).append("\n");
            } else {
                sb.append("该知识点暂未录入详细描述，教师可在知识图谱模块补充。\n");
            }
            List<Question> related = relatedQuestions(java.util.Collections.singletonList(best), null);
            if (!related.isEmpty()) {
                sb.append("\n【相关题目】\n");
                int n = Math.min(2, related.size());
                for (int i = 0; i < n; i++) {
                    Question q = related.get(i);
                    sb.append(i + 1).append(". ").append(abbreviate(plainText(q.getStem()), 100)).append("\n");
                    if (StringUtils.isNotBlank(q.getAnalysis())) {
                        sb.append("   解析：").append(abbreviate(plainText(q.getAnalysis()), 150)).append("\n");
                    }
                }
            }
            return sb.toString();
        }
        return null;
    }

    /** 按题干关键词检索题目 */
    private String answerByQuestions(String message) {
        List<Question> all = questionMapper.selectList(new LambdaQueryWrapper<Question>()
                .orderByDesc(Question::getId).last("LIMIT 500"));
        Question best = null;
        double bestScore = 0;
        for (Question q : all) {
            double score = dice(message, plainText(q.getStem()));
            score += 0.3 * threeGramBoost(message, plainText(q.getStem()));
            if (score > bestScore) {
                bestScore = score;
                best = q;
            }
        }
        if (best != null && bestScore >= 0.28) {
            StringBuilder sb = new StringBuilder();
            sb.append("💡 为你找到相关题目：\n\n");
            sb.append(plainText(best.getStem())).append("\n");
            QuestionType t = questionTypeMapper.selectById(best.getTypeId());
            sb.append("题型：").append(t == null ? "" : t.getName())
                    .append("  难度：").append(difficultyName(best.getDifficulty())).append("\n");
            if (StringUtils.isNotBlank(best.getAnalysis())) {
                sb.append("\n解析：").append(plainText(best.getAnalysis())).append("\n");
            }
            if (StringUtils.isNotBlank(best.getAnswer())) {
                sb.append("参考答案：").append(best.getAnswer()).append("\n");
            }
            return sb.toString();
        }
        return null;
    }

    /** 未匹配时的引导回复 */
    private String buildFallback(AiSession session, String message) {
        StringBuilder sb = new StringBuilder();
        sb.append("抱歉，我没有直接匹配到「").append(abbreviate(message, 20)).append("」相关的内容。\n\n你可以尝试：\n");
        List<KnowledgePoint> points;
        if (session != null && session.getCourseId() != null) {
            points = pointMapper.selectList(new LambdaQueryWrapper<KnowledgePoint>()
                    .eq(KnowledgePoint::getCourseId, session.getCourseId())
                    .orderByAsc(KnowledgePoint::getSortNo)
                    .last("LIMIT 10"));
        } else {
            points = pointMapper.selectList(new LambdaQueryWrapper<KnowledgePoint>()
                    .orderByAsc(KnowledgePoint::getSortNo)
                    .last("LIMIT 10"));
        }
        if (!points.isEmpty()) {
            sb.append("· 向我提问以下知识点：");
            for (int i = 0; i < points.size(); i++) {
                sb.append(points.get(i).getName());
                if (i < points.size() - 1) {
                    sb.append("、");
                }
            }
            sb.append("\n");
        }
        sb.append("· 在作业页面点击\"AI解析\"，让我自动分析作业题目\n");
        sb.append("· 换一种更简洁的说法描述你的问题");
        return sb.toString();
    }

    /** 字符bigram Dice相似度(0~1)，对短中文文本匹配效果好 */
    private double dice(String a, String b) {
        String na = normalize(a);
        String nb = normalize(b);
        if (na.length() < 2 || nb.length() < 2) {
            return 0;
        }
        java.util.Set<String> bigrams = new java.util.HashSet<>();
        for (int i = 0; i + 2 <= na.length(); i++) {
            bigrams.add(na.substring(i, i + 2));
        }
        int common = 0;
        for (int i = 0; i + 2 <= nb.length(); i++) {
            if (bigrams.contains(nb.substring(i, i + 2))) {
                common++;
            }
        }
        return 2.0 * common / (na.length() - 1 + nb.length() - 1);
    }

    /** 消息的三字词在文本中的命中率(0~1)，用于覆盖跨字段问法 */
    private double threeGramBoost(String message, String text) {
        String m = normalize(message);
        String t = normalize(text);
        if (m.length() < 3 || t.length() < 3) {
            return 0;
        }
        int hits = 0;
        int total = 0;
        for (int i = 0; i + 3 <= m.length(); i++) {
            total++;
            if (t.contains(m.substring(i, i + 3))) {
                hits++;
            }
        }
        return total == 0 ? 0 : 1.0 * hits / total;
    }

    /** 归一化：去空白/标点/常见提问词 */
    private String normalize(String s) {
        if (s == null) {
            return "";
        }
        String t = s.toLowerCase()
                .replaceAll("<[^>]+>", "")
                .replaceAll("[\\s\\p{Punct}，。！？、；：\"'（）()【】《》]", "")
                .replace("什么是", "")
                .replace("是什么", "")
                .replace("怎么", "")
                .replace("如何", "")
                .replace("请问", "")
                .replace("帮我", "")
                .replace("讲讲", "")
                .replace("讲解", "")
                .replace("解释", "")
                .replace("一下", "")
                .replace("告诉我", "")
                .replace("吗", "")
                .replace("呢", "");
        return t;
    }

    private List<KnowledgePoint> kpsOf(String sourceType, Long sourceId) {
        List<Long> kpIds = pointLinkMapper.selectList(new LambdaQueryWrapper<PointLink>()
                        .eq(PointLink::getSourceType, sourceType)
                        .eq(PointLink::getSourceId, sourceId))
                .stream().map(PointLink::getKpId).collect(Collectors.toList());
        if (kpIds.isEmpty()) {
            return new ArrayList<>();
        }
        return pointMapper.selectBatchIds(kpIds);
    }

    private List<Question> relatedQuestions(List<KnowledgePoint> kps, String keyword) {
        List<Question> res = new ArrayList<>();
        if (!kps.isEmpty()) {
            List<Long> kpIds = kps.stream().map(KnowledgePoint::getId).collect(Collectors.toList());
            List<Long> qids = pointLinkMapper.selectList(new LambdaQueryWrapper<PointLink>()
                            .eq(PointLink::getSourceType, "question")
                            .in(PointLink::getKpId, kpIds))
                    .stream().map(PointLink::getSourceId).distinct().collect(Collectors.toList());
            if (!qids.isEmpty()) {
                res.addAll(questionMapper.selectBatchIds(qids));
            }
        }
        if (res.size() < 3 && StringUtils.isNotBlank(keyword)) {
            List<Question> all = questionMapper.selectList(new LambdaQueryWrapper<Question>()
                    .orderByDesc(Question::getId).last("LIMIT 200"));
            for (Question q : all) {
                if (res.contains(q)) {
                    continue;
                }
                if (dice(keyword, plainText(q.getStem())) >= 0.35) {
                    res.add(q);
                }
                if (res.size() >= 5) {
                    break;
                }
            }
        }
        return res.stream().limit(5).collect(Collectors.toList());
    }

    // ---------------- 大模型调用 ----------------

    private String callLlm(AiSession session, String message) throws Exception {
        List<AiMessage> history = messageMapper.selectList(new LambdaQueryWrapper<AiMessage>()
                .eq(AiMessage::getSessionId, session.getId())
                .orderByDesc(AiMessage::getId)
                .last("LIMIT 10"));
        List<Map<String, String>> messages = new ArrayList<>();
        StringBuilder ctx = new StringBuilder();
        if (session.getHomeworkId() != null) {
            Homework h = homeworkMapper.selectById(session.getHomeworkId());
            if (h != null) {
                ctx.append("当前作业：").append(h.getTitle()).append("\n").append(plainText(h.getContent()));
            }
        }
        messages.add(mapOf("role", "system", "content",
                "你是课程智慧教学平台的AI助教，帮助学生解答课程问题、解析作业题目。回答简洁、有条理，使用中文。"
                        + (ctx.length() > 0 ? "\n上下文资料：\n" + abbreviate(ctx.toString(), 2000) : "")));
        for (int i = history.size() - 1; i >= 0; i--) {
            AiMessage m = history.get(i);
            messages.add(mapOf("role", m.getRole(), "content", m.getContent()));
        }
        messages.add(mapOf("role", "user", "content", message));

        Map<String, Object> body = new HashMap<>();
        body.put("model", aiModel);
        body.put("messages", messages);
        body.put("temperature", 0.7);
        body.put("max_tokens", 1000);

        URL url = new URL(aiBaseUrl.replaceAll("/$", "") + "/chat/completions");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + aiApiKey);
        conn.setDoOutput(true);
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(60000);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(MAPPER.writeValueAsBytes(body));
        }
        int code = conn.getResponseCode();
        if (code != 200) {
            throw new BusinessException("大模型接口返回 " + code);
        }
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        }
        JsonNode root = MAPPER.readTree(sb.toString());
        return root.path("choices").path(0).path("message").path("content").asText();
    }

    private Map<String, String> mapOf(String k1, String v1, String k2, String v2) {
        Map<String, String> m = new HashMap<>();
        m.put(k1, v1);
        m.put(k2, v2);
        return m;
    }

    private String plainText(String html) {
        if (html == null) {
            return "";
        }
        return html.replaceAll("<[^>]+>", "").replaceAll("&nbsp;", " ").trim();
    }

    private String abbreviate(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() > max ? s.substring(0, max) + "..." : s;
    }

    private String difficultyName(Integer d) {
        if (d == null) {
            return "未知";
        }
        return d == 1 ? "简单" : d == 2 ? "中等" : "困难";
    }
}
