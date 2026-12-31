package com.tpt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tpt.common.BusinessException;
import com.tpt.common.UserContext;
import com.tpt.entity.Clazz;
import com.tpt.entity.ClassStudent;
import com.tpt.entity.Course;
import com.tpt.entity.CourseClass;
import com.tpt.entity.User;
import com.tpt.mapper.AiMessageMapper;
import com.tpt.mapper.AiSessionMapper;
import com.tpt.mapper.ClazzMapper;
import com.tpt.mapper.ClassStudentMapper;
import com.tpt.mapper.CourseClassMapper;
import com.tpt.mapper.CourseMapper;
import com.tpt.mapper.ExamClassMapper;
import com.tpt.mapper.ExamMapper;
import com.tpt.mapper.ExamQuestionMapper;
import com.tpt.mapper.ExamRecordMapper;
import com.tpt.mapper.ExperimentMapper;
import com.tpt.mapper.ExperimentSubmissionMapper;
import com.tpt.mapper.HomeworkMapper;
import com.tpt.mapper.HomeworkSubmissionMapper;
import com.tpt.mapper.KnowledgeChapterMapper;
import com.tpt.mapper.KnowledgePointMapper;
import com.tpt.mapper.PointLinkMapper;
import com.tpt.mapper.QuestionMapper;
import com.tpt.mapper.QuestionTypeMapper;
import com.tpt.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 课程管理服务
 */
@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseMapper courseMapper;
    private final CourseClassMapper courseClassMapper;
    private final ClazzMapper clazzMapper;
    private final ClassStudentMapper classStudentMapper;
    private final UserMapper userMapper;
    private final QuestionMapper questionMapper;
    private final QuestionTypeMapper questionTypeMapper;
    private final HomeworkMapper homeworkMapper;
    private final HomeworkSubmissionMapper homeworkSubmissionMapper;
    private final ExamMapper examMapper;
    private final ExamClassMapper examClassMapper;
    private final ExamQuestionMapper examQuestionMapper;
    private final ExamRecordMapper examRecordMapper;
    private final KnowledgeChapterMapper chapterMapper;
    private final KnowledgePointMapper pointMapper;
    private final PointLinkMapper pointLinkMapper;
    private final ExperimentMapper experimentMapper;
    private final ExperimentSubmissionMapper experimentSubmissionMapper;
    private final AiSessionMapper aiSessionMapper;
    private final AiMessageMapper aiMessageMapper;

    public List<Map<String, Object>> list(String keyword, String status) {
        LambdaQueryWrapper<Course> qw = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(keyword)) {
            qw.and(w -> w.like(Course::getName, keyword).or().like(Course::getCode, keyword));
        }
        if (StringUtils.isNotBlank(status)) {
            qw.eq(Course::getStatus, status);
        }
        List<Course> courses;
        LoginUserHolder holder = new LoginUserHolder();
        if ("STUDENT".equals(holder.role)) {
            List<Long> myClassIds = classStudentMapper.selectList(
                            new LambdaQueryWrapper<ClassStudent>().eq(ClassStudent::getStudentId, holder.id))
                    .stream().map(ClassStudent::getClassId).collect(Collectors.toList());
            if (myClassIds.isEmpty()) {
                return new ArrayList<>();
            }
            List<Long> courseIds = courseClassMapper.selectList(
                            new LambdaQueryWrapper<CourseClass>().in(CourseClass::getClassId, myClassIds))
                    .stream().map(CourseClass::getCourseId).distinct().collect(Collectors.toList());
            if (courseIds.isEmpty()) {
                return new ArrayList<>();
            }
            qw.in(Course::getId, courseIds);
            courses = courseMapper.selectList(qw);
        } else if ("TEACHER".equals(holder.role)) {
            // 教师只读自己授课的课程
            qw.eq(Course::getTeacherId, holder.id);
            qw.orderByDesc(Course::getCreatedAt);
            courses = courseMapper.selectList(qw);
        } else {
            qw.orderByDesc(Course::getCreatedAt);
            courses = courseMapper.selectList(qw);
        }
        Map<Long, User> teachers = userServiceMap(courses.stream().map(Course::getTeacherId)
                .filter(java.util.Objects::nonNull).collect(Collectors.toList()));
        List<Map<String, Object>> res = new ArrayList<>();
        for (Course c : courses) {
            Map<String, Object> m = toMap(c);
            User t = c.getTeacherId() == null ? null : teachers.get(c.getTeacherId());
            m.put("teacherName", t == null ? "" : t.getRealName());
            List<Long> classIds = classIdsOfCourse(c.getId());
            Long studentCount = classIds.isEmpty() ? 0L : classStudentMapper.selectCount(
                    new LambdaQueryWrapper<ClassStudent>().in(ClassStudent::getClassId, classIds));
            m.put("studentCount", studentCount);
            res.add(m);
        }
        return res;
    }

    public List<Map<String, Object>> simpleList() {
        LambdaQueryWrapper<Course> qw = new LambdaQueryWrapper<>();
        LoginUserHolder holder = new LoginUserHolder();
        if ("STUDENT".equals(holder.role)) {
            List<Long> myCourseIds = courseIdsOfStudent(holder.id);
            if (myCourseIds.isEmpty()) {
                return new ArrayList<>();
            }
            qw.in(Course::getId, myCourseIds);
        } else if ("TEACHER".equals(holder.role)) {
            qw.eq(Course::getTeacherId, holder.id);
        }
        List<Course> courses = courseMapper.selectList(qw.orderByAsc(Course::getId));
        return courses.stream().map(this::toMap).collect(Collectors.toList());
    }

    public Map<String, Object> detail(Long id) {
        Course c = courseMapper.selectById(id);
        if (c == null) {
            throw new BusinessException(404, "课程不存在");
        }
        requireReadAccess(c);
        Map<String, Object> res = toMap(c);
        User teacher = c.getTeacherId() == null ? null : userMapper.selectById(c.getTeacherId());
        res.put("teacherName", teacher == null ? "" : teacher.getRealName());
        // 关联班级
        List<Long> classIds = classIdsOfCourse(id);
        List<Map<String, Object>> classes = new ArrayList<>();
        if (!classIds.isEmpty()) {
            List<Clazz> clazzList = clazzMapper.selectBatchIds(classIds);
            for (Clazz cl : clazzList) {
                Map<String, Object> cm = new HashMap<>();
                cm.put("id", cl.getId());
                cm.put("name", cl.getName());
                cm.put("grade", cl.getGrade());
                cm.put("major", cl.getMajor());
                cm.put("studentCount", classStudentMapper.selectCount(
                        new LambdaQueryWrapper<ClassStudent>().eq(ClassStudent::getClassId, cl.getId())));
                classes.add(cm);
            }
        }
        res.put("classes", classes);
        // 统计数据
        Map<String, Object> stats = new HashMap<>();
        stats.put("chapterCount", chapterMapper.selectCount(new LambdaQueryWrapper<com.tpt.entity.KnowledgeChapter>()
                .eq(com.tpt.entity.KnowledgeChapter::getCourseId, id)));
        stats.put("pointCount", pointMapper.selectCount(new LambdaQueryWrapper<com.tpt.entity.KnowledgePoint>()
                .eq(com.tpt.entity.KnowledgePoint::getCourseId, id)));
        stats.put("questionCount", questionMapper.selectCount(new LambdaQueryWrapper<com.tpt.entity.Question>()
                .eq(com.tpt.entity.Question::getCourseId, id)));
        stats.put("homeworkCount", homeworkMapper.selectCount(new LambdaQueryWrapper<com.tpt.entity.Homework>()
                .eq(com.tpt.entity.Homework::getCourseId, id)));
        stats.put("examCount", examMapper.selectCount(new LambdaQueryWrapper<com.tpt.entity.Exam>()
                .eq(com.tpt.entity.Exam::getCourseId, id)));
        stats.put("experimentCount", experimentMapper.selectCount(new LambdaQueryWrapper<com.tpt.entity.Experiment>()
                .eq(com.tpt.entity.Experiment::getCourseId, id)));
        res.put("stats", stats);
        return res;
    }

    public Long save(Long id, Map<String, Object> body) {
        if (id != null) {
            requireOwner(id);
        }
        Course c = id == null ? new Course() : courseMapper.selectById(id);
        if (c == null) {
            throw new BusinessException(404, "课程不存在");
        }
        c.setName(str(body.get("name")));
        c.setCode(str(body.get("code")));
        Long requestedTeacherId = body.get("teacherId") == null
                ? null : Long.valueOf(String.valueOf(body.get("teacherId")));
        LoginUserHolder holder = new LoginUserHolder();
        if ("TEACHER".equals(holder.role)) {
            // 普通教师只能创建/维护自己的课程，不能把课程指派给其他教师
            if (requestedTeacherId != null && !requestedTeacherId.equals(holder.id)) {
                throw new BusinessException(403, "授课教师只能为当前登录教师");
            }
            c.setTeacherId(holder.id);
        } else if (requestedTeacherId != null) {
            User teacher = userMapper.selectById(requestedTeacherId);
            if (teacher == null || !"TEACHER".equals(teacher.getRole())) {
                throw new BusinessException(400, "授课教师必须是有效的教师账号");
            }
            c.setTeacherId(requestedTeacherId);
        } else if (c.getTeacherId() == null) {
            c.setTeacherId(holder.id);
        }
        c.setIntro(str(body.get("intro")));
        c.setOutline(str(body.get("outline")));
        c.setStatus(StringUtils.defaultIfBlank(str(body.get("status")), "OPEN"));
        if (c.getName() == null || c.getName().trim().isEmpty()) {
            throw new BusinessException(400, "课程名称不能为空");
        }
        if (c.getId() == null) {
            courseMapper.insert(c);
        } else {
            courseMapper.updateById(c);
        }
        // 同步关联班级
        Object classIdsObj = body.get("classIds");
        if (classIdsObj != null) {
            courseClassMapper.delete(new LambdaQueryWrapper<CourseClass>().eq(CourseClass::getCourseId, c.getId()));
            List<?> classIds = (List<?>) classIdsObj;
            for (Object cid : classIds) {
                CourseClass cc = new CourseClass();
                cc.setCourseId(c.getId());
                cc.setClassId(Long.valueOf(String.valueOf(cid)));
                courseClassMapper.insert(cc);
            }
        }
        return c.getId();
    }

    public void updateStatus(Long id, String status) {
        requireOwner(id);
        Course c = courseMapper.selectById(id);
        if (c == null) {
            throw new BusinessException(404, "课程不存在");
        }
        c.setStatus(status);
        courseMapper.updateById(c);
    }

    @Transactional
    public void delete(Long id) {
        requireOwner(id);
        Course c = courseMapper.selectById(id);
        if (c == null) {
            throw new BusinessException(404, "课程不存在");
        }
        List<Long> examIds = examMapper.selectList(new LambdaQueryWrapper<com.tpt.entity.Exam>()
                        .eq(com.tpt.entity.Exam::getCourseId, id))
                .stream().map(com.tpt.entity.Exam::getId).collect(Collectors.toList());
        if (!examIds.isEmpty()) {
            examRecordMapper.delete(new LambdaQueryWrapper<com.tpt.entity.ExamRecord>().in(
                    com.tpt.entity.ExamRecord::getExamId, examIds));
            examQuestionMapper.delete(new LambdaQueryWrapper<com.tpt.entity.ExamQuestion>().in(
                    com.tpt.entity.ExamQuestion::getExamId, examIds));
            examClassMapper.delete(new LambdaQueryWrapper<com.tpt.entity.ExamClass>().in(
                    com.tpt.entity.ExamClass::getExamId, examIds));
        }
        examMapper.delete(new LambdaQueryWrapper<com.tpt.entity.Exam>().eq(com.tpt.entity.Exam::getCourseId, id));

        List<Long> hwIds = homeworkMapper.selectList(new LambdaQueryWrapper<com.tpt.entity.Homework>()
                        .eq(com.tpt.entity.Homework::getCourseId, id))
                .stream().map(com.tpt.entity.Homework::getId).collect(Collectors.toList());
        if (!hwIds.isEmpty()) {
            homeworkSubmissionMapper.delete(new LambdaQueryWrapper<com.tpt.entity.HomeworkSubmission>().in(
                    com.tpt.entity.HomeworkSubmission::getHomeworkId, hwIds));
            aiSessionMapper.delete(new LambdaQueryWrapper<com.tpt.entity.AiSession>().in(
                    com.tpt.entity.AiSession::getHomeworkId, hwIds));
        }
        homeworkMapper.delete(new LambdaQueryWrapper<com.tpt.entity.Homework>().eq(
                com.tpt.entity.Homework::getCourseId, id));

        List<Long> expIds = experimentMapper.selectList(new LambdaQueryWrapper<com.tpt.entity.Experiment>()
                        .eq(com.tpt.entity.Experiment::getCourseId, id))
                .stream().map(com.tpt.entity.Experiment::getId).collect(Collectors.toList());
        if (!expIds.isEmpty()) {
            experimentSubmissionMapper.delete(new LambdaQueryWrapper<com.tpt.entity.ExperimentSubmission>().in(
                    com.tpt.entity.ExperimentSubmission::getExperimentId, expIds));
        }
        experimentMapper.delete(new LambdaQueryWrapper<com.tpt.entity.Experiment>().eq(
                com.tpt.entity.Experiment::getCourseId, id));

        questionMapper.delete(new LambdaQueryWrapper<com.tpt.entity.Question>().eq(
                com.tpt.entity.Question::getCourseId, id));
        questionTypeMapper.delete(new LambdaQueryWrapper<com.tpt.entity.QuestionType>().eq(
                com.tpt.entity.QuestionType::getCourseId, id));
        pointLinkMapper.delete(new LambdaQueryWrapper<com.tpt.entity.PointLink>().eq(
                com.tpt.entity.PointLink::getCourseId, id));
        pointMapper.delete(new LambdaQueryWrapper<com.tpt.entity.KnowledgePoint>().eq(
                com.tpt.entity.KnowledgePoint::getCourseId, id));
        chapterMapper.delete(new LambdaQueryWrapper<com.tpt.entity.KnowledgeChapter>().eq(
                com.tpt.entity.KnowledgeChapter::getCourseId, id));
        courseClassMapper.delete(new LambdaQueryWrapper<CourseClass>().eq(CourseClass::getCourseId, id));
        courseMapper.deleteById(id);
    }

    public List<Long> classIdsOfCourse(Long courseId) {
        return courseClassMapper.selectList(new LambdaQueryWrapper<CourseClass>()
                        .eq(CourseClass::getCourseId, courseId))
                .stream().map(CourseClass::getClassId).collect(Collectors.toList());
    }

    /** 学生所在班级关联的课程 id（用于学生端数据范围过滤） */
    public List<Long> courseIdsOfStudent(Long studentId) {
        List<Long> myClassIds = classStudentMapper.selectList(
                        new LambdaQueryWrapper<ClassStudent>().eq(ClassStudent::getStudentId, studentId))
                .stream().map(ClassStudent::getClassId).collect(Collectors.toList());
        if (myClassIds.isEmpty()) {
            return new ArrayList<>();
        }
        return courseClassMapper.selectList(new LambdaQueryWrapper<CourseClass>()
                        .in(CourseClass::getClassId, myClassIds))
                .stream().map(CourseClass::getCourseId).distinct().collect(Collectors.toList());
    }

    /** 教师授课的课程 id */
    public List<Long> courseIdsOfTeacher(Long teacherId) {
        return courseMapper.selectList(new LambdaQueryWrapper<Course>()
                        .eq(Course::getTeacherId, teacherId))
                .stream().map(Course::getId).collect(Collectors.toList());
    }

    /** 学生是否选修该课程(在其班级关联中) */
    public boolean studentInCourse(Long studentId, Long courseId) {
        List<Long> myClassIds = classStudentMapper.selectList(new LambdaQueryWrapper<ClassStudent>()
                        .eq(ClassStudent::getStudentId, studentId))
                .stream().map(ClassStudent::getClassId).collect(Collectors.toList());
        if (myClassIds.isEmpty()) {
            return false;
        }
        return courseClassMapper.selectCount(new LambdaQueryWrapper<CourseClass>()
                .eq(CourseClass::getCourseId, courseId)
                .in(CourseClass::getClassId, myClassIds)) > 0;
    }

    /** 校验当前教师是否为课程授课教师(管理员放行)，否则拒绝管理 */
    public void requireOwner(Long courseId) {
        LoginUserHolder holder = new LoginUserHolder();
        if ("ADMIN".equals(holder.role)) {
            return;
        }
        Course c = courseMapper.selectById(courseId);
        if (c == null) {
            throw new BusinessException(404, "课程不存在");
        }
        if (c.getTeacherId() == null || !c.getTeacherId().equals(holder.id)) {
            throw new BusinessException(403, "只有本课程的授课教师可以管理该课程");
        }
    }

    /** 读取课程及其教学资源的范围：管理员全部；教师本人授课；学生所在班级关联 */
    public void requireReadAccess(Long courseId) {
        Course c = courseMapper.selectById(courseId);
        if (c == null) {
            throw new BusinessException(404, "课程不存在");
        }
        requireReadAccess(c);
    }

    private void requireReadAccess(Course c) {
        LoginUserHolder holder = new LoginUserHolder();
        if ("ADMIN".equals(holder.role)) {
            return;
        }
        if ("TEACHER".equals(holder.role)) {
            if (c.getTeacherId() == null || !c.getTeacherId().equals(holder.id)) {
                throw new BusinessException(403, "只能查看本人授课的课程");
            }
            return;
        }
        if ("STUDENT".equals(holder.role)) {
            if (!studentInCourse(holder.id, c.getId())) {
                throw new BusinessException(403, "只能查看本人所在班级关联的课程");
            }
            return;
        }
        throw new BusinessException(403, "无权查看该课程");
    }

    private Map<Long, User> userServiceMap(List<Long> ids) {
        if (ids.isEmpty()) {
            return new HashMap<>();
        }
        return userMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));
    }

    private Map<String, Object> toMap(Course c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("name", c.getName());
        m.put("code", c.getCode());
        m.put("teacherId", c.getTeacherId());
        m.put("intro", c.getIntro());
        m.put("outline", c.getOutline());
        m.put("status", c.getStatus());
        m.put("createdAt", c.getCreatedAt());
        return m;
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }

    /** 内部当前用户持有者 */
    private static class LoginUserHolder {
        final Long id = UserContext.userId();
        final String role = UserContext.get().getRole();
    }
}
