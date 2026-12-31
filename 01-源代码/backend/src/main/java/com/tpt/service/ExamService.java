package com.tpt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tpt.common.BusinessException;
import com.tpt.common.UserContext;
import com.tpt.entity.Clazz;
import com.tpt.entity.ClassStudent;
import com.tpt.entity.Course;
import com.tpt.entity.Exam;
import com.tpt.entity.ExamClass;
import com.tpt.entity.ExamQuestion;
import com.tpt.entity.ExamRecord;
import com.tpt.entity.Question;
import com.tpt.entity.QuestionType;
import com.tpt.entity.User;
import com.tpt.mapper.ClazzMapper;
import com.tpt.mapper.ClassStudentMapper;
import com.tpt.mapper.CourseMapper;
import com.tpt.mapper.ExamClassMapper;
import com.tpt.mapper.ExamMapper;
import com.tpt.mapper.ExamQuestionMapper;
import com.tpt.mapper.ExamRecordMapper;
import com.tpt.mapper.QuestionMapper;
import com.tpt.mapper.QuestionTypeMapper;
import com.tpt.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 考试管理服务
 */
@Service
@RequiredArgsConstructor
public class ExamService {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final ExamMapper examMapper;
    private final ExamClassMapper examClassMapper;
    private final ExamQuestionMapper examQuestionMapper;
    private final ExamRecordMapper examRecordMapper;
    private final QuestionMapper questionMapper;
    private final QuestionTypeMapper questionTypeMapper;
    private final ClassStudentMapper classStudentMapper;
    private final ClazzMapper clazzMapper;
    private final CourseMapper courseMapper;
    private final UserMapper userMapper;
    private final ClassService classService;
    private final CourseService courseService;

    public static String statusOf(Exam e, LocalDateTime now) {
        if (now.isBefore(e.getStartTime())) {
            return "NOT_STARTED";
        }
        if (now.isAfter(e.getEndTime())) {
            return "ENDED";
        }
        return "IN_PROGRESS";
    }

    public Map<String, Object> page(Long courseId, String status, long page, long size) {
        LoginInfo li = login();
        LocalDateTime now = LocalDateTime.now();
        if ("STUDENT".equals(li.role)) {
            List<Long> myClassIds = classService.classIdsOfStudent(li.id);
            List<Long> myCourseIds = courseMapper.selectList(null).stream()
                    .filter(c -> courseService.studentInCourse(li.id, c.getId()))
                    .map(Course::getId).collect(Collectors.toList());
            if (myClassIds.isEmpty() && myCourseIds.isEmpty()) {
                Map<String, Object> empty = new HashMap<>();
                empty.put("total", 0L);
                empty.put("list", new ArrayList<>());
                return empty;
            }
            List<Exam> courseExams = courseId != null
                    ? examMapper.selectList(new LambdaQueryWrapper<Exam>().eq(Exam::getCourseId, courseId))
                    : (myCourseIds.isEmpty() ? new ArrayList<>() : examMapper.selectList(new LambdaQueryWrapper<Exam>()
                            .in(Exam::getCourseId, myCourseIds)));
            List<Exam> filtered = new ArrayList<>();
            for (Exam e : courseExams) {
                List<Long> ecClassIds = classIdsOfExam(e.getId());
                boolean visible;
                if (ecClassIds.isEmpty()) {
                    visible = myCourseIds.contains(e.getCourseId());
                } else {
                    visible = ecClassIds.stream().anyMatch(myClassIds::contains);
                }
                if (visible && (StringUtils.isBlank(status) || status.equals(statusOf(e, now)))) {
                    filtered.add(e);
                }
            }
            // 手工分页(学生视角数据量小)
            long total = filtered.size();
            long from = (page - 1) * size;
            long to = Math.min(from + size, total);
            List<Exam> exams = from < total ? filtered.subList((int) from, (int) to) : new ArrayList<>();
            Map<String, Object> res = new HashMap<>();
            res.put("total", total);
            res.put("list", toItems(exams, null, li));
            return res;
        } else {
            LambdaQueryWrapper<Exam> qw = new LambdaQueryWrapper<>();
            if ("TEACHER".equals(li.role)) {
                List<Long> myCourseIds = courseService.courseIdsOfTeacher(li.id);
                if (myCourseIds.isEmpty()) {
                    Map<String, Object> empty = new HashMap<>();
                    empty.put("total", 0L);
                    empty.put("list", new ArrayList<>());
                    return empty;
                }
                qw.in(Exam::getCourseId, myCourseIds);
            }
            if (courseId != null) {
                qw.eq(Exam::getCourseId, courseId);
            }
            applyStatusFilter(qw, status, now);
            qw.orderByDesc(Exam::getCreatedAt);
            Page<Exam> p = examMapper.selectPage(new Page<>(page, size), qw);
            Map<String, Object> res = new HashMap<>();
            res.put("total", p.getTotal());
            res.put("list", toItems(p.getRecords(), null, li));
            return res;
        }
    }

    /** 把考试状态转换成 SQL 条件，必须在分页前生效，否则 total 与分页结果都会错。 */
    private void applyStatusFilter(LambdaQueryWrapper<Exam> qw, String status, LocalDateTime now) {
        if ("NOT_STARTED".equals(status)) {
            qw.gt(Exam::getStartTime, now);
        } else if ("ENDED".equals(status)) {
            qw.lt(Exam::getEndTime, now);
        } else if ("IN_PROGRESS".equals(status)) {
            qw.le(Exam::getStartTime, now);
            qw.ge(Exam::getEndTime, now);
        }
    }

    private List<Map<String, Object>> toItems(List<Exam> exams, String status, LoginInfo li) {
        LocalDateTime now = LocalDateTime.now();
        List<Map<String, Object>> list = new ArrayList<>();
        for (Exam e : exams) {
            String st = statusOf(e, now);
            if (StringUtils.isNotBlank(status) && !st.equals(status)) {
                continue;
            }
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", e.getId());
            m.put("title", e.getTitle());
            m.put("courseId", e.getCourseId());
            m.put("duration", e.getDuration());
            m.put("startTime", e.getStartTime());
            m.put("endTime", e.getEndTime());
            m.put("totalScore", e.getTotalScore());
            m.put("status", st);
            Course c = courseMapper.selectById(e.getCourseId());
            m.put("courseName", c == null ? "" : c.getName());
            m.put("mine", "TEACHER".equals(li.role) && c != null
                    && c.getTeacherId() != null && c.getTeacherId().equals(li.id));
            List<Long> cids = classIdsOfExam(e.getId());
            List<String> classNames = new ArrayList<>();
            if (!cids.isEmpty()) {
                classNames = clazzMapper.selectBatchIds(cids).stream().map(Clazz::getName).collect(Collectors.toList());
            }
            m.put("classNames", classNames);
            m.put("questionCount", examQuestionMapper.selectCount(new LambdaQueryWrapper<ExamQuestion>()
                    .eq(ExamQuestion::getExamId, e.getId())));
            if ("STUDENT".equals(li.role)) {
                ExamRecord rec = recordOf(e.getId(), li.id);
                if (rec != null) {
                    Map<String, Object> rm = new HashMap<>();
                    rm.put("id", rec.getId());
                    rm.put("status", rec.getStatus());
                    rm.put("finalScore", rec.getFinalScore());
                    rm.put("objectiveScore", rec.getObjectiveScore());
                    rm.put("submitTime", rec.getSubmitTime());
                    m.put("myRecord", rm);
                }
            }
            list.add(m);
        }
        return list;
    }

    public Map<String, Object> detail(Long id) {
        Exam e = examMapper.selectById(id);
        if (e == null) {
            throw new BusinessException(404, "考试不存在");
        }
        LoginInfo li = login();
        if ("STUDENT".equals(li.role) && !visibleToStudent(e, li.id)) {
            throw new BusinessException(403, "你未参加该考试");
        }
        Map<String, Object> res = new HashMap<>();
        res.put("id", e.getId());
        res.put("title", e.getTitle());
        res.put("courseId", e.getCourseId());
        res.put("duration", e.getDuration());
        res.put("startTime", e.getStartTime());
        res.put("endTime", e.getEndTime());
        res.put("totalScore", e.getTotalScore());
        res.put("status", statusOf(e, LocalDateTime.now()));
        Course c = courseMapper.selectById(e.getCourseId());
        if ("TEACHER".equals(li.role) && (c == null || c.getTeacherId() == null
                || !c.getTeacherId().equals(li.id))) {
            throw new BusinessException(403, "只能查看本人授课课程的考试");
        }
        res.put("courseName", c == null ? "" : c.getName());
        res.put("mine", "TEACHER".equals(li.role) && c != null
                && c.getTeacherId() != null && c.getTeacherId().equals(li.id));
        res.put("classIds", classIdsOfExam(e.getId()));
        res.put("classNames", classNamesOfExam(e.getId()));
        List<Map<String, Object>> questions = examQuestions(id, "STUDENT".equals(li.role) && !"ENDED".equals(statusOf(e, LocalDateTime.now())));
        res.put("questions", questions);
        if ("STUDENT".equals(li.role)) {
            ExamRecord rec = recordOf(id, li.id);
            if (rec != null) {
                Map<String, Object> rm = new HashMap<>();
                rm.put("id", rec.getId());
                rm.put("status", rec.getStatus());
                rm.put("finalScore", rec.getFinalScore());
                rm.put("objectiveScore", rec.getObjectiveScore());
                rm.put("startTime", rec.getStartTime());
                rm.put("submitTime", rec.getSubmitTime());
                res.put("myRecord", rm);
                if (rec.getStartTime() != null && rec.getStatus().equals("IN_PROGRESS")) {
                    LocalDateTime limit = rec.getStartTime().plusMinutes(e.getDuration());
                    if (e.getEndTime() != null && e.getEndTime().isBefore(limit)) {
                        limit = e.getEndTime();
                    }
                    long remain = Duration.between(LocalDateTime.now(), limit).toMinutes();
                    res.put("remainMinutes", Math.max(remain, 0));
                }
            }
        }
        return res;
    }

    @Transactional
    public Long save(Long id, Map<String, Object> body) {
        Exam e = id == null ? new Exam() : examMapper.selectById(id);
        if (e == null) {
            throw new BusinessException(404, "考试不存在");
        }
        if (id != null) {
            courseService.requireOwner(e.getCourseId());
        }
        e.setTitle(str(body.get("title")));
        Long courseId = Long.valueOf(String.valueOf(body.get("courseId")));
        courseService.requireOwner(courseId);
        e.setCourseId(courseId);
        e.setDuration(body.get("duration") == null ? 60 : Integer.valueOf(String.valueOf(body.get("duration"))));
        e.setStartTime(body.get("startTime") == null ? null
                : LocalDateTime.parse(String.valueOf(body.get("startTime")).replace(" ", "T")));
        e.setEndTime(body.get("endTime") == null ? null
                : LocalDateTime.parse(String.valueOf(body.get("endTime")).replace(" ", "T")));
        e.setTotalScore(body.get("totalScore") == null ? null
                : new BigDecimal(String.valueOf(body.get("totalScore"))));
        if (StringUtils.isBlank(e.getTitle())) {
            throw new BusinessException(400, "考试名称不能为空");
        }
        if (e.getStartTime() == null || e.getEndTime() == null) {
            throw new BusinessException(400, "请设置考试开始和结束时间");
        }
        if (!e.getEndTime().isAfter(e.getStartTime())) {
            throw new BusinessException(400, "结束时间必须晚于开始时间");
        }
        if (e.getId() == null) {
            e.setCreatedBy(UserContext.userId());
            examMapper.insert(e);
        } else {
            examMapper.updateById(e);
        }
        // 同步班级
        Object classIdsObj = body.get("classIds");
        if (classIdsObj != null) {
            examClassMapper.delete(new LambdaQueryWrapper<ExamClass>().eq(ExamClass::getExamId, e.getId()));
            List<?> classIds = (List<?>) classIdsObj;
            for (Object cid : classIds) {
                ExamClass ec = new ExamClass();
                ec.setExamId(e.getId());
                ec.setClassId(Long.valueOf(String.valueOf(cid)));
                examClassMapper.insert(ec);
            }
        }
        // 同步题目
        Object questionsObj = body.get("questions");
        if (questionsObj != null) {
            examQuestionMapper.delete(new LambdaQueryWrapper<ExamQuestion>().eq(ExamQuestion::getExamId, e.getId()));
            List<?> qs = (List<?>) questionsObj;
            for (Object q : qs) {
                Map<?, ?> qm = (Map<?, ?>) q;
                ExamQuestion eq = new ExamQuestion();
                eq.setExamId(e.getId());
                eq.setQuestionId(Long.valueOf(String.valueOf(qm.get("questionId"))));
                eq.setScore(new BigDecimal(String.valueOf(qm.get("score"))));
                examQuestionMapper.insert(eq);
            }
        }
        return e.getId();
    }

    @Transactional
    public void delete(Long id) {
        Exam e = examMapper.selectById(id);
        if (e == null) {
            throw new BusinessException(404, "考试不存在");
        }
        courseService.requireOwner(e.getCourseId());
        examRecordMapper.delete(new LambdaQueryWrapper<ExamRecord>().eq(ExamRecord::getExamId, id));
        examQuestionMapper.delete(new LambdaQueryWrapper<ExamQuestion>().eq(ExamQuestion::getExamId, id));
        examClassMapper.delete(new LambdaQueryWrapper<ExamClass>().eq(ExamClass::getExamId, id));
        examMapper.deleteById(id);
    }

    /** 学生开始考试 */
    public Map<String, Object> startExam(Long examId) {
        Exam e = examMapper.selectById(examId);
        if (e == null) {
            throw new BusinessException(404, "考试不存在");
        }
        Long studentId = UserContext.userId();
        if (!visibleToStudent(e, studentId)) {
            throw new BusinessException(403, "你未参加该考试");
        }
        String st = statusOf(e, LocalDateTime.now());
        if ("NOT_STARTED".equals(st)) {
            throw new BusinessException(400, "考试尚未开始");
        }
        if ("ENDED".equals(st)) {
            throw new BusinessException(400, "考试已结束");
        }
        ExamRecord rec = recordOf(examId, studentId);
        if (rec == null) {
            rec = new ExamRecord();
            rec.setExamId(examId);
            rec.setStudentId(studentId);
            rec.setStatus("IN_PROGRESS");
            rec.setStartTime(LocalDateTime.now());
            rec.setAnswers("[]");
            examRecordMapper.insert(rec);
        } else if ("SUBMITTED".equals(rec.getStatus()) || "GRADED".equals(rec.getStatus())) {
            throw new BusinessException(400, "你已提交该考试，不能重复作答");
        }
        LocalDateTime limit = rec.getStartTime().plusMinutes(e.getDuration());
        if (e.getEndTime() != null && e.getEndTime().isBefore(limit)) {
            limit = e.getEndTime();
        }
        long remain = Duration.between(LocalDateTime.now(), limit).toMinutes();
        Map<String, Object> res = new HashMap<>();
        res.put("recordId", rec.getId());
        res.put("remainMinutes", Math.max(remain, 0));
        res.put("savedAnswers", parseAnswers(rec.getAnswers()));
        return res;
    }

    /** 学生提交考试 */
    public Map<String, Object> submitExam(Long recordId, List<Map<String, Object>> answers) {
        ExamRecord rec = examRecordMapper.selectById(recordId);
        if (rec == null) {
            throw new BusinessException(404, "考试记录不存在");
        }
        if (!rec.getStudentId().equals(UserContext.userId())) {
            throw new BusinessException(403, "无权操作");
        }
        if (!"IN_PROGRESS".equals(rec.getStatus())) {
            throw new BusinessException(400, "该考试已提交");
        }
        Exam e = examMapper.selectById(rec.getExamId());
        if (e == null) {
            throw new BusinessException(404, "考试不存在");
        }
        if (rec.getStartTime() != null) {
            LocalDateTime limit = rec.getStartTime().plusMinutes(e.getDuration());
            if (e.getEndTime() != null && e.getEndTime().isBefore(limit)) {
                limit = e.getEndTime();
            }
            if (LocalDateTime.now().isAfter(limit.plusMinutes(1))) {
                throw new BusinessException(400, "考试时间已到，无法提交");
            }
        }
        // 保存答案并自动判客观题
        List<Map<String, Object>> graded = gradeObjective(e, answers);
        BigDecimal objective = BigDecimal.ZERO;
        boolean hasSubjective = false;
        for (Map<String, Object> a : graded) {
            Object score = a.get("score");
            if (score != null) {
                objective = objective.add(new BigDecimal(String.valueOf(score)));
            } else {
                hasSubjective = true;
            }
        }
        String answersJson = writeJson(graded);
        rec.setAnswers(answersJson);
        rec.setObjectiveScore(objective);
        rec.setSubmitTime(LocalDateTime.now());
        if (hasSubjective) {
            rec.setStatus("SUBMITTED");
        } else {
            rec.setStatus("GRADED");
            rec.setFinalScore(objective);
        }
        examRecordMapper.updateById(rec);
        Map<String, Object> res = new HashMap<>();
        res.put("objectiveScore", objective);
        res.put("status", rec.getStatus());
        return res;
    }

    private List<Map<String, Object>> gradeObjective(Exam e, List<Map<String, Object>> answers) {
        Map<Long, Question> qMap = questionMapOfExam(e.getId());
        Map<Long, ExamQuestion> eqMap = examQuestionMapper.selectList(new LambdaQueryWrapper<ExamQuestion>()
                        .eq(ExamQuestion::getExamId, e.getId()))
                .stream().collect(Collectors.toMap(ExamQuestion::getQuestionId, x -> x, (a, b) -> a));
        Map<Long, QuestionType> tMap = typeMapOfExam(e.getId());
        List<Map<String, Object>> res = new ArrayList<>();
        if (answers == null) {
            return res;
        }
        // 同一道题只取一次答案；防止重复提交同一正确答案反复加分
        LinkedHashMap<Long, String> answerMap = new LinkedHashMap<>();
        for (Map<String, Object> a : answers) {
            if (a == null || a.get("questionId") == null) {
                continue;
            }
            try {
                Long qid = Long.valueOf(String.valueOf(a.get("questionId")));
                answerMap.put(qid, a.get("answer") == null ? "" : String.valueOf(a.get("answer")).trim());
            } catch (NumberFormatException ignored) {
                // 忽略格式非法的 questionId
            }
        }
        for (Map.Entry<Long, String> en : answerMap.entrySet()) {
            Long qid = en.getKey();
            String answer = en.getValue();
            Map<String, Object> out = new HashMap<>();
            out.put("questionId", qid);
            out.put("answer", answer);
            Question q = qMap.get(qid);
            ExamQuestion eq = eqMap.get(qid);
            if (q == null || eq == null) {
                continue;
            }
            QuestionType t = tMap.get(q.getTypeId());
            String typeName = t == null ? "" : t.getName();
            boolean auto = isObjective(typeName);
            out.put("auto", auto);
            if (auto) {
                boolean correct = checkAnswer(q.getAnswer(), answer);
                out.put("correct", correct);
                if (correct) {
                    out.put("score", eq.getScore());
                } else {
                    out.put("score", 0);
                }
            }
            res.add(out);
        }
        return res;
    }

    private boolean isObjective(String typeName) {
        return "单选题".equals(typeName) || "判断题".equals(typeName) || "填空题".equals(typeName)
                || "选择题".equals(typeName);
    }

    private boolean checkAnswer(String stdAnswer, String answer) {
        if (StringUtils.isBlank(stdAnswer)) {
            return false;
        }
        String std = stdAnswer.trim();
        String ans = answer.trim();
        if (std.contains("|") || ans.contains("|")) {
            String[] stdParts = std.split("\\|");
            String[] ansParts = ans.split("\\|");
            if (stdParts.length != ansParts.length) {
                return false;
            }
            for (int i = 0; i < stdParts.length; i++) {
                if (!stdParts[i].trim().equalsIgnoreCase(ansParts[i].trim())) {
                    return false;
                }
            }
            return true;
        }
        return std.equalsIgnoreCase(ans);
    }

    /** 教师批改主观题: scores = [{questionId, score}] */
    @Transactional
    public Map<String, Object> gradeExam(Long recordId, List<Map<String, Object>> scores) {
        ExamRecord rec = examRecordMapper.selectById(recordId);
        if (rec == null) {
            throw new BusinessException(404, "考试记录不存在");
        }
        if (!"SUBMITTED".equals(rec.getStatus()) && !"GRADED".equals(rec.getStatus())) {
            throw new BusinessException(400, "学生尚未交卷，不能批改");
        }
        Exam e = examMapper.selectById(rec.getExamId());
        if (e != null) {
            courseService.requireOwner(e.getCourseId());
        }
        List<Map<String, Object>> answers = parseAnswers(rec.getAnswers());
        BigDecimal subjective = BigDecimal.ZERO;
        for (Map<String, Object> a : answers) {
            if (Boolean.FALSE.equals(a.get("auto"))) {
                Long qid = Long.valueOf(String.valueOf(a.get("questionId")));
                BigDecimal s = null;
                if (scores != null) {
                    for (Map<String, Object> sc : scores) {
                        if (String.valueOf(sc.get("questionId")).equals(String.valueOf(qid))) {
                            s = new BigDecimal(String.valueOf(sc.get("score")));
                            break;
                        }
                    }
                }
                a.put("score", s);
                if (s != null) {
                    subjective = subjective.add(s);
                }
            }
        }
        rec.setAnswers(writeJson(answers));
        BigDecimal objective = rec.getObjectiveScore() == null ? BigDecimal.ZERO : rec.getObjectiveScore();
        rec.setFinalScore(objective.add(subjective));
        rec.setStatus("GRADED");
        examRecordMapper.updateById(rec);
        Map<String, Object> res = new HashMap<>();
        res.put("finalScore", rec.getFinalScore());
        return res;
    }

    /** 考试记录列表(教师) */
    public List<Map<String, Object>> records(Long examId) {
        Exam e = examMapper.selectById(examId);
        if (e == null) {
            throw new BusinessException(404, "考试不存在");
        }
        courseService.requireOwner(e.getCourseId());
        List<ExamRecord> recs = examRecordMapper.selectList(new LambdaQueryWrapper<ExamRecord>()
                .eq(ExamRecord::getExamId, examId).orderByAsc(ExamRecord::getSubmitTime));
        List<Long> sids = recs.stream().map(ExamRecord::getStudentId).collect(Collectors.toList());
        Map<Long, User> students = new HashMap<>();
        if (!sids.isEmpty()) {
            students = userMapper.selectBatchIds(sids).stream()
                    .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));
        }
        List<Map<String, Object>> res = new ArrayList<>();
        for (ExamRecord r : recs) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", r.getId());
            m.put("studentId", r.getStudentId());
            User u = students.get(r.getStudentId());
            m.put("studentName", u == null ? "未知" : u.getRealName());
            m.put("studentNo", u == null ? "" : u.getStudentNo());
            m.put("status", r.getStatus());
            m.put("objectiveScore", r.getObjectiveScore());
            m.put("finalScore", r.getFinalScore());
            m.put("startTime", r.getStartTime());
            m.put("submitTime", r.getSubmitTime());
            res.add(m);
        }
        return res;
    }

    /** 考试记录详情(含每道题作答与得分) */
    public Map<String, Object> recordDetail(Long recordId) {
        ExamRecord rec = examRecordMapper.selectById(recordId);
        if (rec == null) {
            throw new BusinessException(404, "考试记录不存在");
        }
        Exam e = examMapper.selectById(rec.getExamId());
        LoginInfo li = login();
        if ("STUDENT".equals(li.role)) {
            if (!rec.getStudentId().equals(li.id)) {
                throw new BusinessException(403, "无权查看该答卷");
            }
            if ("IN_PROGRESS".equals(rec.getStatus())) {
                throw new BusinessException(400, "考试尚未交卷，不能查看答卷");
            }
        } else if ("TEACHER".equals(li.role) && e != null) {
            courseService.requireOwner(e.getCourseId());
        }
        Map<String, Object> res = new HashMap<>();
        res.put("id", rec.getId());
        res.put("examId", rec.getExamId());
        res.put("examTitle", e.getTitle());
        res.put("status", rec.getStatus());
        res.put("objectiveScore", rec.getObjectiveScore());
        res.put("finalScore", rec.getFinalScore());
        res.put("startTime", rec.getStartTime());
        res.put("submitTime", rec.getSubmitTime());
        User u = userMapper.selectById(rec.getStudentId());
        res.put("studentName", u == null ? "" : u.getRealName());
        res.put("studentNo", u == null ? "" : u.getStudentNo());
        // 题目作答明细
        Map<Long, Map<String, Object>> ansMap = new HashMap<>();
        for (Map<String, Object> a : parseAnswers(rec.getAnswers())) {
            ansMap.put(Long.valueOf(String.valueOf(a.get("questionId"))), a);
        }
        boolean hideAnswer = e != null && "STUDENT".equals(li.role)
                && !"ENDED".equals(statusOf(e, LocalDateTime.now()));
        List<Map<String, Object>> qs = examQuestions(rec.getExamId(), hideAnswer);
        for (Map<String, Object> q : qs) {
            Long qid = Long.valueOf(String.valueOf(q.get("questionId")));
            Map<String, Object> a = ansMap.get(qid);
            q.put("myAnswer", a == null ? null : a.get("answer"));
            q.put("myScore", a == null ? null : a.get("score"));
            q.put("correct", a == null ? null : a.get("correct"));
            q.put("auto", a != null && a.get("auto") != null
                    ? a.get("auto") : isObjective(String.valueOf(q.get("typeName"))));
        }
        res.put("questions", qs);
        return res;
    }

    /** 成绩分析(教师) */
    public Map<String, Object> analysis(Long examId) {
        Exam e = examMapper.selectById(examId);
        if (e == null) {
            throw new BusinessException(404, "考试不存在");
        }
        courseService.requireOwner(e.getCourseId());
        List<ExamRecord> recs = examRecordMapper.selectList(new LambdaQueryWrapper<ExamRecord>()
                .eq(ExamRecord::getExamId, examId));
        List<Long> examClassIds = classIdsOfExam(examId);
        // 不选班级表示课程全体学生应考；有选班级则按所选班级统计
        List<Long> targetClassIds = examClassIds.isEmpty()
                ? courseService.classIdsOfCourse(e.getCourseId()) : examClassIds;
        long studentCount = 0;
        if (!targetClassIds.isEmpty()) {
            studentCount = classStudentMapper.selectList(new LambdaQueryWrapper<ClassStudent>()
                            .in(ClassStudent::getClassId, targetClassIds))
                    .stream().map(ClassStudent::getStudentId).distinct().count();
        }
        List<ExamRecord> graded = recs.stream()
                .filter(r -> r.getFinalScore() != null)
                .collect(Collectors.toList());
        Map<String, Object> res = new HashMap<>();
        res.put("examTitle", e.getTitle());
        res.put("studentCount", studentCount);
        res.put("submittedCount", recs.size());
        res.put("gradedCount", graded.size());
        double avg = graded.stream().mapToDouble(r -> r.getFinalScore().doubleValue()).average().orElse(0);
        double max = graded.stream().mapToDouble(r -> r.getFinalScore().doubleValue()).max().orElse(0);
        double min = graded.stream().mapToDouble(r -> r.getFinalScore().doubleValue()).min().orElse(0);
        res.put("avgScore", round1(avg));
        res.put("maxScore", max);
        res.put("minScore", min);
        // 分数段分布
        int[] buckets = new int[5];
        for (ExamRecord r : graded) {
            double s = r.getFinalScore().doubleValue();
            if (s < 60) buckets[0]++;
            else if (s < 70) buckets[1]++;
            else if (s < 80) buckets[2]++;
            else if (s < 90) buckets[3]++;
            else buckets[4]++;
        }
        String[] labels = {"0-59", "60-69", "70-79", "80-89", "90-100"};
        List<Map<String, Object>> distribution = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            Map<String, Object> d = new HashMap<>();
            d.put("range", labels[i]);
            d.put("count", buckets[i]);
            distribution.add(d);
        }
        res.put("distribution", distribution);
        // 每题正确率
        Map<Long, ExamQuestion> eqMap = examQuestionMapper.selectList(new LambdaQueryWrapper<ExamQuestion>()
                        .eq(ExamQuestion::getExamId, examId))
                .stream().collect(Collectors.toMap(ExamQuestion::getQuestionId, x -> x, (a, b) -> a));
        Map<Long, Question> qMap = questionMapOfExam(examId);
        Map<Long, Integer> correctCount = new HashMap<>();
        for (ExamRecord r : graded) {
            for (Map<String, Object> a : parseAnswers(r.getAnswers())) {
                if (Boolean.TRUE.equals(a.get("correct"))) {
                    Long qid = Long.valueOf(String.valueOf(a.get("questionId")));
                    correctCount.merge(qid, 1, Integer::sum);
                }
            }
        }
        List<Map<String, Object>> perQuestion = new ArrayList<>();
        for (Map.Entry<Long, ExamQuestion> en : eqMap.entrySet()) {
            Question q = qMap.get(en.getKey());
            if (q == null) {
                continue;
            }
            Map<String, Object> m = new HashMap<>();
            m.put("questionId", en.getKey());
            m.put("stem", abbreviate(q.getStem(), 60));
            m.put("score", en.getValue().getScore());
            int correct = correctCount.getOrDefault(en.getKey(), 0);
            m.put("correctCount", correct);
            m.put("accuracy", graded.isEmpty() ? 0
                    : round1(correct * 100.0 / graded.size()));
            perQuestion.add(m);
        }
        res.put("perQuestion", perQuestion);
        return res;
    }

    // ---------------- 工具方法 ----------------

    public List<Map<String, Object>> examQuestions(Long examId, boolean hideAnswer) {
        List<ExamQuestion> eqs = examQuestionMapper.selectList(new LambdaQueryWrapper<ExamQuestion>()
                .eq(ExamQuestion::getExamId, examId));
        Map<Long, Question> qMap = questionMapOfExam(examId);
        Map<Long, QuestionType> tMap = typeMapOfExam(examId);
        List<Map<String, Object>> res = new ArrayList<>();
        for (ExamQuestion eq : eqs) {
            Question q = qMap.get(eq.getQuestionId());
            if (q == null) {
                continue;
            }
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", eq.getId());
            m.put("questionId", q.getId());
            m.put("stem", q.getStem());
            m.put("options", q.getOptions());
            m.put("difficulty", q.getDifficulty());
            m.put("score", eq.getScore());
            QuestionType t = tMap.get(q.getTypeId());
            m.put("typeName", t == null ? "" : t.getName());
            if (!hideAnswer) {
                m.put("answer", q.getAnswer());
                m.put("analysis", q.getAnalysis());
            }
            res.add(m);
        }
        return res;
    }

    private Map<Long, Question> questionMapOfExam(Long examId) {
        List<Long> qids = examQuestionMapper.selectList(new LambdaQueryWrapper<ExamQuestion>()
                        .eq(ExamQuestion::getExamId, examId))
                .stream().map(ExamQuestion::getQuestionId).collect(Collectors.toList());
        if (qids.isEmpty()) {
            return new HashMap<>();
        }
        return questionMapper.selectBatchIds(qids).stream()
                .collect(Collectors.toMap(Question::getId, q -> q, (a, b) -> a));
    }

    private Map<Long, QuestionType> typeMapOfExam(Long examId) {
        Map<Long, Question> qMap = questionMapOfExam(examId);
        List<Long> tids = qMap.values().stream().map(Question::getTypeId).distinct().collect(Collectors.toList());
        if (tids.isEmpty()) {
            return new HashMap<>();
        }
        return questionTypeMapper.selectBatchIds(tids).stream()
                .collect(Collectors.toMap(QuestionType::getId, t -> t, (a, b) -> a));
    }

    public List<Long> classIdsOfExam(Long examId) {
        return examClassMapper.selectList(new LambdaQueryWrapper<ExamClass>()
                        .eq(ExamClass::getExamId, examId))
                .stream().map(ExamClass::getClassId).collect(Collectors.toList());
    }

    public List<String> classNamesOfExam(Long examId) {
        List<Long> cids = classIdsOfExam(examId);
        if (cids.isEmpty()) {
            return new ArrayList<>();
        }
        return clazzMapper.selectBatchIds(cids).stream().map(Clazz::getName).collect(Collectors.toList());
    }

    private boolean visibleToStudent(Exam e, Long studentId) {
        List<Long> myClassIds = classService.classIdsOfStudent(studentId);
        List<Long> ecIds = classIdsOfExam(e.getId());
        if (ecIds.isEmpty()) {
            return courseService.studentInCourse(studentId, e.getCourseId());
        }
        return ecIds.stream().anyMatch(myClassIds::contains);
    }

    private ExamRecord recordOf(Long examId, Long studentId) {
        return examRecordMapper.selectOne(new LambdaQueryWrapper<ExamRecord>()
                .eq(ExamRecord::getExamId, examId)
                .eq(ExamRecord::getStudentId, studentId));
    }

    private List<Map<String, Object>> parseAnswers(String json) {
        try {
            if (StringUtils.isBlank(json)) {
                return new ArrayList<>();
            }
            return MAPPER.readValue(json, new TypeReference<List<Map<String, Object>>>() {
            });
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private String writeJson(Object o) {
        try {
            return MAPPER.writeValueAsString(o);
        } catch (Exception e) {
            throw new BusinessException(500, "数据序列化失败");
        }
    }

    private String abbreviate(String s, int max) {
        if (s == null) {
            return "";
        }
        String plain = s.replaceAll("<[^>]+>", "");
        return plain.length() > max ? plain.substring(0, max) + "..." : plain;
    }

    private double round1(double v) {
        return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    private LoginInfo login() {
        LoginInfo li = new LoginInfo();
        li.id = UserContext.userId();
        li.role = UserContext.get().getRole();
        return li;
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    private static class LoginInfo {
        Long id;
        String role;
    }
}
