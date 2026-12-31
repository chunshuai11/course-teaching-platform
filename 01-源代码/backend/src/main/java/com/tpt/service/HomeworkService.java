package com.tpt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tpt.common.BusinessException;
import com.tpt.common.UserContext;
import com.tpt.entity.Clazz;
import com.tpt.entity.ClassStudent;
import com.tpt.entity.Course;
import com.tpt.entity.Homework;
import com.tpt.entity.HomeworkSubmission;
import com.tpt.entity.KnowledgePoint;
import com.tpt.entity.PointLink;
import com.tpt.entity.User;
import com.tpt.mapper.ClazzMapper;
import com.tpt.mapper.ClassStudentMapper;
import com.tpt.mapper.CourseMapper;
import com.tpt.mapper.HomeworkMapper;
import com.tpt.mapper.HomeworkSubmissionMapper;
import com.tpt.mapper.KnowledgePointMapper;
import com.tpt.mapper.PointLinkMapper;
import com.tpt.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 作业管理服务
 */
@Service
@RequiredArgsConstructor
public class HomeworkService {

    private final HomeworkMapper homeworkMapper;
    private final HomeworkSubmissionMapper submissionMapper;
    private final ClassStudentMapper classStudentMapper;
    private final ClazzMapper clazzMapper;
    private final CourseMapper courseMapper;
    private final UserMapper userMapper;
    private final PointLinkMapper pointLinkMapper;
    private final KnowledgePointMapper pointMapper;
    private final ClassService classService;
    private final CourseService courseService;

    /** 计算作业状态: NOT_STARTED / IN_PROGRESS / ENDED */
    public static String statusOf(Homework h, LocalDateTime now) {
        if (h.getStartTime() != null && now.isBefore(h.getStartTime())) {
            return "NOT_STARTED";
        }
        if (h.getDeadline() != null && now.isAfter(h.getDeadline())) {
            return "ENDED";
        }
        return "IN_PROGRESS";
    }

    public Map<String, Object> page(Long courseId, Long classId, String status, long page, long size) {
        LoginInfo li = login();
        LambdaQueryWrapper<Homework> qw = new LambdaQueryWrapper<>();
        if (courseId != null) {
            qw.eq(Homework::getCourseId, courseId);
        }
        if (classId != null) {
            qw.eq(Homework::getClassId, classId);
        }
        if ("STUDENT".equals(li.role)) {
            List<Long> myClassIds = classService.classIdsOfStudent(li.id);
            if (myClassIds.isEmpty()) {
                Map<String, Object> empty = new HashMap<>();
                empty.put("total", 0L);
                empty.put("list", new ArrayList<>());
                return empty;
            }
            qw.in(Homework::getClassId, myClassIds);
        } else if ("TEACHER".equals(li.role)) {
            List<Long> myCourseIds = courseService.courseIdsOfTeacher(li.id);
            if (myCourseIds.isEmpty()) {
                Map<String, Object> empty = new HashMap<>();
                empty.put("total", 0L);
                empty.put("list", new ArrayList<>());
                return empty;
            }
            qw.in(Homework::getCourseId, myCourseIds);
        }
        LocalDateTime now = LocalDateTime.now();
        if (StringUtils.isNotBlank(status)) {
            if ("NOT_STARTED".equals(status)) {
                qw.gt(Homework::getStartTime, now);
            } else if ("ENDED".equals(status)) {
                qw.lt(Homework::getDeadline, now);
            } else if ("IN_PROGRESS".equals(status)) {
                qw.and(w -> w.isNull(Homework::getStartTime).or().le(Homework::getStartTime, now));
                qw.and(w -> w.isNull(Homework::getDeadline).or().ge(Homework::getDeadline, now));
            }
        }
        qw.orderByDesc(Homework::getCreatedAt);
        Page<Homework> p = homeworkMapper.selectPage(new Page<>(page, size), qw);
        List<Map<String, Object>> list = new ArrayList<>();
        for (Homework h : p.getRecords()) {
            String st = statusOf(h, now);
            list.add(toListItem(h, st, li));
        }
        Map<String, Object> res = new HashMap<>();
        res.put("total", p.getTotal());
        res.put("list", list);
        return res;
    }

    public Map<String, Object> detail(Long id) {
        Homework h = homeworkMapper.selectById(id);
        if (h == null) {
            throw new BusinessException(404, "作业不存在");
        }
        LoginInfo li = login();
        if ("STUDENT".equals(li.role)
                && !classService.classIdsOfStudent(li.id).contains(h.getClassId())) {
            throw new BusinessException(403, "你不是该作业所在班级的学生");
        }
        if ("TEACHER".equals(li.role)) {
            courseService.requireOwner(h.getCourseId());
        }
        Map<String, Object> res = new HashMap<>();
        res.put("id", h.getId());
        res.put("title", h.getTitle());
        res.put("content", h.getContent());
        res.put("courseId", h.getCourseId());
        res.put("classId", h.getClassId());
        res.put("startTime", h.getStartTime());
        res.put("deadline", h.getDeadline());
        res.put("status", statusOf(h, LocalDateTime.now()));
        Course course = courseMapper.selectById(h.getCourseId());
        Clazz clazz = clazzMapper.selectById(h.getClassId());
        res.put("courseName", course == null ? "" : course.getName());
        res.put("className", clazz == null ? "" : clazz.getName());
        res.put("mine", "TEACHER".equals(li.role) && course != null
                && course.getTeacherId() != null && course.getTeacherId().equals(li.id));
        // 知识点
        List<Long> kpIds = pointLinkMapper.selectList(new LambdaQueryWrapper<PointLink>()
                        .eq(PointLink::getSourceType, "homework").eq(PointLink::getSourceId, id))
                .stream().map(PointLink::getKpId).collect(Collectors.toList());
        List<Map<String, Object>> kps = new ArrayList<>();
        if (!kpIds.isEmpty()) {
            for (KnowledgePoint kp : pointMapper.selectBatchIds(kpIds)) {
                Map<String, Object> km = new HashMap<>();
                km.put("id", kp.getId());
                km.put("name", kp.getName());
                kps.add(km);
            }
        }
        res.put("knowledgePoints", kps);
        // 提交情况
        if ("STUDENT".equals(li.role)) {
            HomeworkSubmission my = submissionMapper.selectOne(new LambdaQueryWrapper<HomeworkSubmission>()
                    .eq(HomeworkSubmission::getHomeworkId, id)
                    .eq(HomeworkSubmission::getStudentId, li.id));
            res.put("mySubmission", my);
            res.put("myAttachments", attachmentList(my == null ? null : my.getAttachments()));
        } else {
            List<Long> studentIds = classStudentMapper.selectList(new LambdaQueryWrapper<ClassStudent>()
                            .eq(ClassStudent::getClassId, h.getClassId()))
                    .stream().map(ClassStudent::getStudentId).collect(Collectors.toList());
            List<HomeworkSubmission> subs = submissionMapper.selectList(new LambdaQueryWrapper<HomeworkSubmission>()
                    .eq(HomeworkSubmission::getHomeworkId, id));
            Map<Long, User> students = new HashMap<>();
            if (!studentIds.isEmpty()) {
                students = userMapper.selectBatchIds(studentIds).stream()
                        .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));
            }
            List<Map<String, Object>> submissions = new ArrayList<>();
            for (HomeworkSubmission s : subs) {
                Map<String, Object> sm = new HashMap<>();
                sm.put("id", s.getId());
                sm.put("studentId", s.getStudentId());
                User u = students.get(s.getStudentId());
                sm.put("studentName", u == null ? "未知" : u.getRealName());
                sm.put("studentNo", u == null ? "" : u.getStudentNo());
                sm.put("content", s.getContent());
                sm.put("score", s.getScore());
                sm.put("comment", s.getComment());
                sm.put("submitTime", s.getSubmitTime());
                sm.put("gradeTime", s.getGradeTime());
                sm.put("attachments", attachmentList(s.getAttachments()));
                sm.put("late", h.getDeadline() != null && s.getSubmitTime() != null
                        && s.getSubmitTime().isAfter(h.getDeadline()));
                submissions.add(sm);
            }
            res.put("submissions", submissions);
            res.put("studentCount", studentIds.size());
            res.put("submittedCount", subs.size());
            // 未提交学生名单
            java.util.Set<Long> submittedIds = subs.stream()
                    .map(HomeworkSubmission::getStudentId).collect(Collectors.toSet());
            List<Map<String, Object>> unsubmitted = new ArrayList<>();
            for (Long sid : studentIds) {
                if (submittedIds.contains(sid)) {
                    continue;
                }
                User u = students.get(sid);
                if (u == null) {
                    continue;
                }
                Map<String, Object> m = new HashMap<>();
                m.put("studentId", sid);
                m.put("studentNo", u.getStudentNo());
                m.put("realName", u.getRealName());
                unsubmitted.add(m);
            }
            res.put("unsubmitted", unsubmitted);
        }
        return res;
    }

    @Transactional
    public Long save(Long id, Map<String, Object> body) {
        Homework h = id == null ? new Homework() : homeworkMapper.selectById(id);
        if (h == null) {
            throw new BusinessException(404, "作业不存在");
        }
        if (id != null) {
            courseService.requireOwner(h.getCourseId());
        }
        h.setTitle(str(body.get("title")));
        h.setContent(str(body.get("content")));
        Long courseId = Long.valueOf(String.valueOf(body.get("courseId")));
        courseService.requireOwner(courseId);
        h.setCourseId(courseId);
        h.setClassId(Long.valueOf(String.valueOf(body.get("classId"))));
        h.setStartTime(body.get("startTime") == null ? null
                : LocalDateTime.parse(String.valueOf(body.get("startTime")).replace(" ", "T")));
        h.setDeadline(body.get("deadline") == null ? null
                : LocalDateTime.parse(String.valueOf(body.get("deadline")).replace(" ", "T")));
        if (StringUtils.isBlank(h.getTitle())) {
            throw new BusinessException(400, "作业标题不能为空");
        }
        if (h.getDeadline() == null) {
            throw new BusinessException(400, "请设置作业截止时间");
        }
        if (h.getId() == null) {
            h.setCreatedBy(UserContext.userId());
            homeworkMapper.insert(h);
        } else {
            homeworkMapper.updateById(h);
        }
        syncLinks(h.getId(), h.getCourseId(), body.get("kpIds"));
        return h.getId();
    }

    @Transactional
    public void delete(Long id) {
        Homework h = homeworkMapper.selectById(id);
        if (h == null) {
            throw new BusinessException(404, "作业不存在");
        }
        courseService.requireOwner(h.getCourseId());
        submissionMapper.delete(new LambdaQueryWrapper<HomeworkSubmission>()
                .eq(HomeworkSubmission::getHomeworkId, id));
        pointLinkMapper.delete(new LambdaQueryWrapper<PointLink>()
                .eq(PointLink::getSourceType, "homework").eq(PointLink::getSourceId, id));
        homeworkMapper.deleteById(id);
    }

    /** 学生提交作业 */
    public void submit(Long homeworkId, String content, String attachments) {
        Homework h = homeworkMapper.selectById(homeworkId);
        if (h == null) {
            throw new BusinessException(404, "作业不存在");
        }
        Long studentId = UserContext.userId();
        List<Long> myClassIds = classService.classIdsOfStudent(studentId);
        if (!myClassIds.contains(h.getClassId())) {
            throw new BusinessException(403, "你不是该作业所在班级的学生");
        }
        LocalDateTime now = LocalDateTime.now();
        if (h.getStartTime() != null && now.isBefore(h.getStartTime())) {
            throw new BusinessException(400, "作业尚未开始，无法提交");
        }
        if (h.getDeadline() != null && now.isAfter(h.getDeadline())) {
            throw new BusinessException(400, "作业已截止，无法提交");
        }
        if (StringUtils.isBlank(content) && StringUtils.isBlank(attachments)) {
            throw new BusinessException(400, "提交内容不能为空");
        }
        String attJson = parseAttachmentsJson(attachments);
        HomeworkSubmission s = submissionMapper.selectOne(new LambdaQueryWrapper<HomeworkSubmission>()
                .eq(HomeworkSubmission::getHomeworkId, homeworkId)
                .eq(HomeworkSubmission::getStudentId, studentId));
        if (s == null) {
            s = new HomeworkSubmission();
            s.setHomeworkId(homeworkId);
            s.setStudentId(studentId);
            s.setContent(content);
            s.setAttachments(attJson);
            s.setSubmitTime(LocalDateTime.now());
            submissionMapper.insert(s);
        } else {
            // 重新提交后清除旧成绩与评语，等待教师重新批改
            // 注意：updateById 默认忽略 null 字段，须用 UpdateWrapper 显式置空
            submissionMapper.update(null, new LambdaUpdateWrapper<HomeworkSubmission>()
                    .eq(HomeworkSubmission::getId, s.getId())
                    .set(HomeworkSubmission::getContent, content)
                    .set(HomeworkSubmission::getAttachments, attJson)
                    .set(HomeworkSubmission::getSubmitTime, LocalDateTime.now())
                    .set(HomeworkSubmission::getScore, null)
                    .set(HomeworkSubmission::getComment, null)
                    .set(HomeworkSubmission::getGradeTime, null));
        }
    }

    /** 校验并规范化附件JSON */
    private String parseAttachmentsJson(String attachments) {
        if (StringUtils.isBlank(attachments)) {
            return null;
        }
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return mapper.writeValueAsString(mapper.readValue(attachments, java.util.List.class));
        } catch (Exception e) {
            throw new BusinessException(400, "附件数据格式错误");
        }
    }

    /** 解析附件JSON为列表 */
    private List<Map<String, Object>> attachmentList(String attachmentsJson) {
        List<Map<String, Object>> res = new ArrayList<>();
        if (StringUtils.isBlank(attachmentsJson)) {
            return res;
        }
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            List<?> list = mapper.readValue(attachmentsJson, List.class);
            for (Object o : list) {
                if (o instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> m = (Map<String, Object>) o;
                    res.add(m);
                }
            }
        } catch (Exception ignored) {
        }
        return res;
    }

    /** 教师批改作业 */
    public void grade(Long submissionId, BigDecimal score, String comment) {
        HomeworkSubmission s = submissionMapper.selectById(submissionId);
        if (s == null) {
            throw new BusinessException(404, "提交记录不存在");
        }
        Homework h = homeworkMapper.selectById(s.getHomeworkId());
        if (h != null) {
            courseService.requireOwner(h.getCourseId());
        }
        if (score != null && (score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(BigDecimal.valueOf(100)) > 0)) {
            throw new BusinessException(400, "分数应在0-100之间");
        }
        s.setScore(score);
        s.setComment(comment);
        s.setGradeTime(LocalDateTime.now());
        submissionMapper.updateById(s);
    }

    private void syncLinks(Long sourceId, Long courseId, Object kpIdsObj) {
        pointLinkMapper.delete(new LambdaQueryWrapper<PointLink>()
                .eq(PointLink::getSourceType, "homework").eq(PointLink::getSourceId, sourceId));
        if (kpIdsObj instanceof List) {
            List<?> kpIds = (List<?>) kpIdsObj;
            for (Object kp : kpIds) {
                PointLink pl = new PointLink();
                pl.setCourseId(courseId);
                pl.setKpId(Long.valueOf(String.valueOf(kp)));
                pl.setSourceType("homework");
                pl.setSourceId(sourceId);
                pointLinkMapper.insert(pl);
            }
        }
    }

    private Map<String, Object> toListItem(Homework h, String status, LoginInfo li) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", h.getId());
        m.put("title", h.getTitle());
        m.put("courseId", h.getCourseId());
        m.put("classId", h.getClassId());
        m.put("startTime", h.getStartTime());
        m.put("deadline", h.getDeadline());
        m.put("status", status);
        m.put("createdAt", h.getCreatedAt());
        Course course = courseMapper.selectById(h.getCourseId());
        Clazz clazz = clazzMapper.selectById(h.getClassId());
        m.put("courseName", course == null ? "" : course.getName());
        m.put("className", clazz == null ? "" : clazz.getName());
        m.put("mine", "TEACHER".equals(li.role) && course != null
                && course.getTeacherId() != null && course.getTeacherId().equals(li.id));
        Long total = classStudentMapper.selectCount(new LambdaQueryWrapper<ClassStudent>()
                .eq(ClassStudent::getClassId, h.getClassId()));
        Long submitted = submissionMapper.selectCount(new LambdaQueryWrapper<HomeworkSubmission>()
                .eq(HomeworkSubmission::getHomeworkId, h.getId()));
        m.put("totalCount", total);
        m.put("submittedCount", submitted);
        if ("STUDENT".equals(li.role)) {
            HomeworkSubmission my = submissionMapper.selectOne(new LambdaQueryWrapper<HomeworkSubmission>()
                    .eq(HomeworkSubmission::getHomeworkId, h.getId())
                    .eq(HomeworkSubmission::getStudentId, li.id));
            m.put("mySubmitted", my != null);
            m.put("myScore", my == null ? null : my.getScore());
            m.put("myComment", my == null ? null : my.getComment());
        }
        return m;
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
