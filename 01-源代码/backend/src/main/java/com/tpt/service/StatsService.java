package com.tpt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tpt.common.UserContext;
import com.tpt.entity.AiSession;
import com.tpt.entity.ClassStudent;
import com.tpt.entity.Course;
import com.tpt.entity.CourseClass;
import com.tpt.entity.Exam;
import com.tpt.entity.ExamRecord;
import com.tpt.entity.Experiment;
import com.tpt.entity.ExperimentSubmission;
import com.tpt.entity.Homework;
import com.tpt.entity.HomeworkSubmission;
import com.tpt.entity.Question;
import com.tpt.entity.User;
import com.tpt.mapper.AiSessionMapper;
import com.tpt.mapper.ClazzMapper;
import com.tpt.mapper.ClassStudentMapper;
import com.tpt.mapper.CourseClassMapper;
import com.tpt.mapper.CourseMapper;
import com.tpt.mapper.ExamMapper;
import com.tpt.mapper.ExamRecordMapper;
import com.tpt.mapper.ExperimentMapper;
import com.tpt.mapper.ExperimentSubmissionMapper;
import com.tpt.mapper.HomeworkMapper;
import com.tpt.mapper.HomeworkSubmissionMapper;
import com.tpt.mapper.QuestionMapper;
import com.tpt.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 数据统计服务
 */
@Service
@RequiredArgsConstructor
public class StatsService {

    private final UserMapper userMapper;
    private final CourseMapper courseMapper;
    private final ClazzMapper clazzMapper;
    private final ClassStudentMapper classStudentMapper;
    private final HomeworkMapper homeworkMapper;
    private final HomeworkSubmissionMapper homeworkSubmissionMapper;
    private final ExamMapper examMapper;
    private final ExamRecordMapper examRecordMapper;
    private final QuestionMapper questionMapper;
    private final ExperimentMapper experimentMapper;
    private final ExperimentSubmissionMapper experimentSubmissionMapper;
    private final AiSessionMapper aiSessionMapper;
    private final ClassService classService;
    private final CourseClassMapper courseClassMapper;

    /** 管理员首页 */
    public Map<String, Object> adminDashboard() {
        Map<String, Object> res = new HashMap<>();
        res.put("teacherCount", userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, "TEACHER")));
        res.put("studentCount", userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getRole, "STUDENT")));
        res.put("courseCount", courseMapper.selectCount(null));
        res.put("classCount", clazzMapper.selectCount(null));
        res.put("questionCount", questionMapper.selectCount(null));
        res.put("homeworkCount", homeworkMapper.selectCount(null));
        res.put("examCount", examMapper.selectCount(null));
        res.put("experimentCount", experimentMapper.selectCount(null));
        res.put("aiSessionCount", aiSessionMapper.selectCount(null));
        // 各课程学生数
        List<Course> courses = courseMapper.selectList(new LambdaQueryWrapper<Course>().orderByDesc(Course::getId));
        List<Map<String, Object>> courseStats = new ArrayList<>();
        for (Course c : courses) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", c.getId());
            m.put("name", c.getName());
            m.put("homeworkCount", homeworkMapper.selectCount(new LambdaQueryWrapper<Homework>()
                    .eq(Homework::getCourseId, c.getId())));
            m.put("examCount", examMapper.selectCount(new LambdaQueryWrapper<Exam>()
                    .eq(Exam::getCourseId, c.getId())));
            m.put("questionCount", questionMapper.selectCount(new LambdaQueryWrapper<Question>()
                    .eq(Question::getCourseId, c.getId())));
            courseStats.add(m);
        }
        res.put("courseStats", courseStats);
        // 最近注册用户
        List<User> recentUsers = userMapper.selectList(new LambdaQueryWrapper<User>()
                .orderByDesc(User::getCreatedAt).last("LIMIT 5"));
        List<Map<String, Object>> recent = new ArrayList<>();
        for (User u : recentUsers) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", u.getId());
            m.put("username", u.getUsername());
            m.put("realName", u.getRealName());
            m.put("role", u.getRole());
            m.put("createdAt", u.getCreatedAt());
            recent.add(m);
        }
        res.put("recentUsers", recent);
        return res;
    }

    /** 教师首页 */
    public Map<String, Object> teacherDashboard() {
        Long teacherId = UserContext.userId();
        Map<String, Object> res = new HashMap<>();
        res.put("courseCount", courseMapper.selectCount(new LambdaQueryWrapper<Course>()
                .eq(Course::getTeacherId, teacherId)));
        List<Long> myClassIds = classService.classIdsOfTeacher(teacherId);
        res.put("classCount", myClassIds.size());
        List<Long> myCourseIds = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                        .eq(Course::getTeacherId, teacherId))
                .stream().map(Course::getId).collect(Collectors.toList());
        long questionCount = 0;
        long homeworkCount = 0;
        long examCount = 0;
        long experimentCount = 0;
        if (!myCourseIds.isEmpty()) {
            questionCount = questionMapper.selectCount(new LambdaQueryWrapper<Question>().in(Question::getCourseId, myCourseIds));
            homeworkCount = homeworkMapper.selectCount(new LambdaQueryWrapper<Homework>().in(Homework::getCourseId, myCourseIds));
            examCount = examMapper.selectCount(new LambdaQueryWrapper<Exam>().in(Exam::getCourseId, myCourseIds));
            experimentCount = experimentMapper.selectCount(new LambdaQueryWrapper<Experiment>()
                    .in(Experiment::getCourseId, myCourseIds));
        }
        res.put("questionCount", questionCount);
        res.put("homeworkCount", homeworkCount);
        res.put("examCount", examCount);
        res.put("experimentCount", experimentCount);
        long studentCount = 0;
        if (!myClassIds.isEmpty()) {
            studentCount = classStudentMapper.selectList(new LambdaQueryWrapper<ClassStudent>()
                            .in(ClassStudent::getClassId, myClassIds))
                    .stream().map(ClassStudent::getStudentId).distinct().count();
        }
        res.put("studentCount", studentCount);
        // 待批改
        long pendingHomework = 0;
        if (!myCourseIds.isEmpty()) {
            List<Long> hwIds = homeworkMapper.selectList(new LambdaQueryWrapper<Homework>()
                            .in(Homework::getCourseId, myCourseIds))
                    .stream().map(Homework::getId).collect(Collectors.toList());
            if (!hwIds.isEmpty()) {
                pendingHomework = homeworkSubmissionMapper.selectCount(new LambdaQueryWrapper<HomeworkSubmission>()
                        .in(HomeworkSubmission::getHomeworkId, hwIds)
                        .isNull(HomeworkSubmission::getScore));
            }
        }
        res.put("pendingHomeworkCount", pendingHomework);
        long pendingExam = 0;
        if (!myCourseIds.isEmpty()) {
            List<Long> myExamIds = examMapper.selectList(new LambdaQueryWrapper<Exam>()
                            .in(Exam::getCourseId, myCourseIds))
                    .stream().map(Exam::getId).collect(Collectors.toList());
            if (!myExamIds.isEmpty()) {
                pendingExam = examRecordMapper.selectCount(new LambdaQueryWrapper<ExamRecord>()
                        .in(ExamRecord::getExamId, myExamIds)
                        .eq(ExamRecord::getStatus, "SUBMITTED"));
            }
        }
        res.put("pendingExamCount", pendingExam);
        // 最近作业
        List<Map<String, Object>> recentHomework = new ArrayList<>();
        if (!myCourseIds.isEmpty()) {
            LambdaQueryWrapper<Homework> hwQw = new LambdaQueryWrapper<>();
            hwQw.in(Homework::getCourseId, myCourseIds);
            hwQw.orderByDesc(Homework::getCreatedAt).last("LIMIT 5");
            for (Homework h : homeworkMapper.selectList(hwQw)) {
                Map<String, Object> m = new HashMap<>();
                m.put("id", h.getId());
                m.put("title", h.getTitle());
                m.put("deadline", h.getDeadline());
                m.put("submittedCount", homeworkSubmissionMapper.selectCount(new LambdaQueryWrapper<HomeworkSubmission>()
                        .eq(HomeworkSubmission::getHomeworkId, h.getId())));
                m.put("totalCount", classStudentMapper.selectCount(new LambdaQueryWrapper<ClassStudent>()
                        .eq(ClassStudent::getClassId, h.getClassId())));
                recentHomework.add(m);
            }
        }
        res.put("recentHomework", recentHomework);
        // 我的课程列表
        List<Map<String, Object>> myCourseItems = new ArrayList<>();
        for (Long cid : myCourseIds) {
            Course c = courseMapper.selectById(cid);
            if (c == null) {
                continue;
            }
            Map<String, Object> m = new HashMap<>();
            m.put("id", c.getId());
            m.put("name", c.getName());
            m.put("homeworkCount", homeworkMapper.selectCount(new LambdaQueryWrapper<Homework>()
                    .eq(Homework::getCourseId, cid)));
            m.put("examCount", examMapper.selectCount(new LambdaQueryWrapper<Exam>()
                    .eq(Exam::getCourseId, cid)));
            m.put("experimentCount", experimentMapper.selectCount(new LambdaQueryWrapper<Experiment>()
                    .eq(Experiment::getCourseId, cid)));
            myCourseItems.add(m);
        }
        res.put("myCourses", myCourseItems);
        // 待批作业明细
        List<Map<String, Object>> pendingHw = new ArrayList<>();
        if (!myCourseIds.isEmpty()) {
            List<Long> hwIds = homeworkMapper.selectList(new LambdaQueryWrapper<Homework>()
                            .in(Homework::getCourseId, myCourseIds))
                    .stream().map(Homework::getId).collect(Collectors.toList());
            if (!hwIds.isEmpty()) {
                List<HomeworkSubmission> subs = homeworkSubmissionMapper.selectList(
                        new LambdaQueryWrapper<HomeworkSubmission>()
                                .in(HomeworkSubmission::getHomeworkId, hwIds)
                                .isNull(HomeworkSubmission::getScore)
                                .orderByAsc(HomeworkSubmission::getSubmitTime)
                                .last("LIMIT 6"));
                for (HomeworkSubmission s : subs) {
                    Homework h = homeworkMapper.selectById(s.getHomeworkId());
                    User stu = userMapper.selectById(s.getStudentId());
                    Map<String, Object> m = new HashMap<>();
                    m.put("submissionId", s.getId());
                    m.put("homeworkId", s.getHomeworkId());
                    m.put("homeworkTitle", h == null ? "" : h.getTitle());
                    m.put("studentName", stu == null ? "" : stu.getRealName());
                    m.put("studentNo", stu == null ? "" : stu.getStudentNo());
                    m.put("submitTime", s.getSubmitTime());
                    pendingHw.add(m);
                }
            }
        }
        res.put("pendingHomeworkItems", pendingHw);
        // 待批试卷明细
        List<Map<String, Object>> pendingEx = new ArrayList<>();
        if (!myCourseIds.isEmpty()) {
            List<Exam> myExams = examMapper.selectList(new LambdaQueryWrapper<Exam>()
                    .in(Exam::getCourseId, myCourseIds));
            if (!myExams.isEmpty()) {
                List<Long> examIds = myExams.stream().map(Exam::getId).collect(Collectors.toList());
                List<ExamRecord> recs = examRecordMapper.selectList(new LambdaQueryWrapper<ExamRecord>()
                        .in(ExamRecord::getExamId, examIds)
                        .eq(ExamRecord::getStatus, "SUBMITTED")
                        .orderByAsc(ExamRecord::getSubmitTime)
                        .last("LIMIT 6"));
                for (ExamRecord r : recs) {
                    Exam e = examMapper.selectById(r.getExamId());
                    User stu = userMapper.selectById(r.getStudentId());
                    Map<String, Object> m = new HashMap<>();
                    m.put("recordId", r.getId());
                    m.put("examId", r.getExamId());
                    m.put("examTitle", e == null ? "" : e.getTitle());
                    m.put("studentName", stu == null ? "" : stu.getRealName());
                    m.put("studentNo", stu == null ? "" : stu.getStudentNo());
                    m.put("submitTime", r.getSubmitTime());
                    pendingEx.add(m);
                }
            }
        }
        res.put("pendingExamItems", pendingEx);
        return res;
    }

    /** 学生首页 */
    public Map<String, Object> studentDashboard() {
        Long studentId = UserContext.userId();
        Map<String, Object> res = new HashMap<>();
        List<Long> myClassIds = classService.classIdsOfStudent(studentId);
        List<Homework> myHomeworks = new ArrayList<>();
        long myCourseCount = 0;
        if (!myClassIds.isEmpty()) {
            myHomeworks = homeworkMapper.selectList(new LambdaQueryWrapper<Homework>()
                    .in(Homework::getClassId, myClassIds));
            myCourseCount = courseClassMapper.selectCount(new LambdaQueryWrapper<CourseClass>()
                    .in(CourseClass::getClassId, myClassIds));
        }
        res.put("courseCount", myCourseCount);
        res.put("homeworkTotal", myHomeworks.size());
        long pending = 0;
        long done = 0;
        BigDecimal scoreSum = BigDecimal.ZERO;
        int gradedCount = 0;
        for (Homework h : myHomeworks) {
            HomeworkSubmission s = homeworkSubmissionMapper.selectOne(new LambdaQueryWrapper<HomeworkSubmission>()
                    .eq(HomeworkSubmission::getHomeworkId, h.getId())
                    .eq(HomeworkSubmission::getStudentId, studentId));
            if (s == null) {
                if (!"ENDED".equals(HomeworkService.statusOf(h, LocalDateTime.now()))) {
                    pending++;
                }
            } else {
                done++;
                if (s.getScore() != null) {
                    scoreSum = scoreSum.add(s.getScore());
                    gradedCount++;
                }
            }
        }
        res.put("homeworkPending", pending);
        res.put("homeworkDone", done);
        res.put("avgHomeworkScore", gradedCount == 0 ? null
                : scoreSum.divide(BigDecimal.valueOf(gradedCount), 1, BigDecimal.ROUND_HALF_UP));
        // 我的实验
        List<ExperimentSubmission> mySubs = experimentSubmissionMapper.selectList(
                new LambdaQueryWrapper<ExperimentSubmission>()
                        .eq(ExperimentSubmission::getStudentId, studentId));
        long passCount = mySubs.stream().filter(s -> s.getScore() != null && s.getScore().intValue() >= 100).count();
        res.put("experimentSubmitCount", mySubs.size());
        res.put("experimentPassCount", passCount);
        // 即将截止的作业
        List<Map<String, Object>> upcoming = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (Homework h : myHomeworks) {
            if (h.getDeadline() != null && h.getDeadline().isAfter(now) && h.getDeadline().isBefore(now.plusDays(7))) {
                HomeworkSubmission s = homeworkSubmissionMapper.selectOne(new LambdaQueryWrapper<HomeworkSubmission>()
                        .eq(HomeworkSubmission::getHomeworkId, h.getId())
                        .eq(HomeworkSubmission::getStudentId, studentId));
                if (s == null) {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", h.getId());
                    m.put("title", h.getTitle());
                    m.put("deadline", h.getDeadline());
                    upcoming.add(m);
                }
            }
        }
        res.put("upcomingHomework", upcoming);
        res.put("aiSessionCount", aiSessionMapper.selectCount(new LambdaQueryWrapper<AiSession>()
                .eq(AiSession::getStudentId, studentId)));
        // 我的课程列表
        List<Map<String, Object>> myCourseItems = new ArrayList<>();
        if (!myClassIds.isEmpty()) {
            List<Long> cids = courseClassMapper.selectList(new LambdaQueryWrapper<CourseClass>()
                            .in(CourseClass::getClassId, myClassIds))
                    .stream().map(CourseClass::getCourseId).distinct().collect(Collectors.toList());
            for (Long cid : cids) {
                Course c = courseMapper.selectById(cid);
                if (c == null) {
                    continue;
                }
                User t = c.getTeacherId() == null ? null : userMapper.selectById(c.getTeacherId());
                Map<String, Object> m = new HashMap<>();
                m.put("id", c.getId());
                m.put("name", c.getName());
                m.put("teacherName", t == null ? "" : t.getRealName());
                myCourseItems.add(m);
            }
        }
        res.put("myCourses", myCourseItems);
        return res;
    }
}
