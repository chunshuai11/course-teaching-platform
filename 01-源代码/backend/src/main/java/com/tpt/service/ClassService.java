package com.tpt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tpt.common.BusinessException;
import com.tpt.common.LoginUser;
import com.tpt.common.UserContext;
import com.tpt.entity.Clazz;
import com.tpt.entity.ClassStudent;
import com.tpt.entity.Course;
import com.tpt.entity.CourseClass;
import com.tpt.entity.ExamClass;
import com.tpt.entity.Homework;
import com.tpt.entity.HomeworkSubmission;
import com.tpt.entity.User;
import com.tpt.mapper.AiSessionMapper;
import com.tpt.mapper.ClazzMapper;
import com.tpt.mapper.ClassStudentMapper;
import com.tpt.mapper.CourseClassMapper;
import com.tpt.mapper.CourseMapper;
import com.tpt.mapper.ExamClassMapper;
import com.tpt.mapper.HomeworkMapper;
import com.tpt.mapper.HomeworkSubmissionMapper;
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
 * 班级和学生管理服务
 */
@Service
@RequiredArgsConstructor
public class ClassService {

    private final ClazzMapper clazzMapper;
    private final ClassStudentMapper classStudentMapper;
    private final CourseClassMapper courseClassMapper;
    private final CourseMapper courseMapper;
    private final UserMapper userMapper;
    private final HomeworkMapper homeworkMapper;
    private final HomeworkSubmissionMapper homeworkSubmissionMapper;
    private final ExamClassMapper examClassMapper;
    private final AiSessionMapper aiSessionMapper;
    private final AuthService authService;

    /** 按年级分组展示班级 */
    public List<Map<String, Object>> groupedList() {
        List<Clazz> list = clazzMapper.selectList(new LambdaQueryWrapper<Clazz>()
                .orderByDesc(Clazz::getGrade).orderByAsc(Clazz::getName));
        List<Long> scope = visibleClassIds();
        if (scope != null) {
            list = list.stream().filter(c -> scope.contains(c.getId())).collect(Collectors.toList());
        }
        Map<Long, User> teachers = userMap(list.stream().map(Clazz::getHeadTeacherId)
                .filter(java.util.Objects::nonNull).collect(Collectors.toList()));
        Map<String, List<Map<String, Object>>> groups = new LinkedHashMap<>();
        for (Clazz c : list) {
            Map<String, Object> m = toMap(c, teachers);
            String grade = StringUtils.defaultIfBlank(c.getGrade(), "未分年级");
            groups.computeIfAbsent(grade, k -> new ArrayList<>()).add(m);
        }
        List<Map<String, Object>> res = new ArrayList<>();
        for (Map.Entry<String, List<Map<String, Object>>> e : groups.entrySet()) {
            Map<String, Object> g = new HashMap<>();
            g.put("grade", e.getKey());
            g.put("classes", e.getValue());
            res.add(g);
        }
        return res;
    }

    /** 班级下拉列表 */
    public List<Map<String, Object>> simpleList() {
        List<Clazz> list = clazzMapper.selectList(new LambdaQueryWrapper<Clazz>().orderByAsc(Clazz::getName));
        List<Long> scope = visibleClassIds();
        if (scope != null) {
            list = list.stream().filter(c -> scope.contains(c.getId())).collect(Collectors.toList());
        }
        return list.stream().map(c -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", c.getId());
            m.put("name", c.getName());
            m.put("grade", c.getGrade());
            m.put("major", c.getMajor());
            m.put("headTeacherId", c.getHeadTeacherId());
            return m;
        }).collect(Collectors.toList());
    }

    public Map<String, Object> detail(Long id) {
        Clazz c = clazzMapper.selectById(id);
        if (c == null) {
            throw new BusinessException(404, "班级不存在");
        }
        requireReadAccess(id);
        Map<String, Object> res = toMap(c, userMap(c.getHeadTeacherId() == null
                ? new ArrayList<>() : java.util.Collections.singletonList(c.getHeadTeacherId())));
        // 学生名单
        List<Long> studentIds = classStudentMapper.selectList(new LambdaQueryWrapper<ClassStudent>()
                        .eq(ClassStudent::getClassId, id))
                .stream().map(ClassStudent::getStudentId).collect(Collectors.toList());
        List<Map<String, Object>> students = new ArrayList<>();
        if (!studentIds.isEmpty()) {
            for (User u : userMapper.selectBatchIds(studentIds)) {
                Map<String, Object> sm = new HashMap<>();
                sm.put("id", u.getId());
                sm.put("username", u.getUsername());
                sm.put("realName", u.getRealName());
                sm.put("studentNo", u.getStudentNo());
                sm.put("email", u.getEmail());
                sm.put("status", u.getStatus());
                students.add(sm);
            }
        }
        res.put("students", students);
        // 关联课程
        List<Long> courseIds = courseClassMapper.selectList(new LambdaQueryWrapper<CourseClass>()
                        .eq(CourseClass::getClassId, id))
                .stream().map(CourseClass::getCourseId).collect(Collectors.toList());
        List<Map<String, Object>> courses = new ArrayList<>();
        if (!courseIds.isEmpty()) {
            for (Course course : courseMapper.selectBatchIds(courseIds)) {
                Map<String, Object> cm = new HashMap<>();
                cm.put("id", course.getId());
                cm.put("name", course.getName());
                cm.put("code", course.getCode());
                User t = course.getTeacherId() == null ? null : userMapper.selectById(course.getTeacherId());
                cm.put("teacherName", t == null ? "" : t.getRealName());
                courses.add(cm);
            }
        }
        res.put("courses", courses);
        return res;
    }

    /** 校验当前教师是否为班主任(管理员放行)，否则拒绝管理 */
    public void requireOwner(Long classId) {
        com.tpt.common.LoginUser lu = com.tpt.common.UserContext.get();
        if ("ADMIN".equals(lu.getRole())) {
            return;
        }
        Clazz c = clazzMapper.selectById(classId);
        if (c == null) {
            throw new BusinessException(404, "班级不存在");
        }
        if (c.getHeadTeacherId() == null || !c.getHeadTeacherId().equals(lu.getId())) {
            throw new BusinessException(403, "只有本班班主任可以管理该班级");
        }
    }

    /** 读取班级范围：管理员全部；教师为担任班主任的班级 + 本人授课课程关联的班级；学生为本人班级 */
    public void requireReadAccess(Long classId) {
        Clazz c = clazzMapper.selectById(classId);
        if (c == null) {
            throw new BusinessException(404, "班级不存在");
        }
        LoginUser lu = UserContext.get();
        if ("ADMIN".equals(lu.getRole())) {
            return;
        }
        if ("TEACHER".equals(lu.getRole())) {
            if (!classIdsOfTeacher(lu.getId()).contains(classId)) {
                throw new BusinessException(403, "无权查看该班级");
            }
            return;
        }
        if ("STUDENT".equals(lu.getRole())) {
            if (!classIdsOfStudent(lu.getId()).contains(classId)) {
                throw new BusinessException(403, "你不是该班级成员，无法查看");
            }
            return;
        }
        throw new BusinessException(403, "无权查看该班级");
    }

    /** 批量导入学生：本班班主任或该班所属课程的授课教师都可以操作 */
    private void requireImportPermission(Long classId) {
        com.tpt.common.LoginUser lu = UserContext.get();
        if ("ADMIN".equals(lu.getRole())) {
            return;
        }
        Clazz c = clazzMapper.selectById(classId);
        if (c == null) {
            throw new BusinessException(404, "班级不存在");
        }
        if (c.getHeadTeacherId() != null && c.getHeadTeacherId().equals(lu.getId())) {
            return;
        }
        List<Long> courseIds = courseClassMapper.selectList(new LambdaQueryWrapper<CourseClass>()
                        .eq(CourseClass::getClassId, classId))
                .stream().map(CourseClass::getCourseId).collect(Collectors.toList());
        if (!courseIds.isEmpty()) {
            Long count = courseMapper.selectCount(new LambdaQueryWrapper<Course>()
                    .in(Course::getId, courseIds)
                    .eq(Course::getTeacherId, lu.getId()));
            if (count != null && count > 0) {
                return;
            }
        }
        throw new BusinessException(403, "只有本班班主任或本课程授课教师可以导入学生名单");
    }

    public Long save(Long id, Map<String, Object> body) {
        if (id != null) {
            requireOwner(id);
        }
        Clazz c = id == null ? new Clazz() : clazzMapper.selectById(id);
        if (c == null) {
            throw new BusinessException(404, "班级不存在");
        }
        String name = str(body.get("name"));
        if (StringUtils.isBlank(name)) {
            throw new BusinessException(400, "班级名称不能为空");
        }
        Long dup = clazzMapper.selectCount(new LambdaQueryWrapper<Clazz>()
                .eq(Clazz::getName, name.trim())
                .ne(id != null, Clazz::getId, id));
        if (dup > 0) {
            throw new BusinessException(400, "班级名称已存在");
        }
        c.setName(name.trim());
        c.setGrade(str(body.get("grade")));
        c.setMajor(str(body.get("major")));
        Long headTeacherId = body.get("headTeacherId") == null ? null
                : Long.valueOf(String.valueOf(body.get("headTeacherId")));
        if (headTeacherId != null) {
            User headTeacher = userMapper.selectById(headTeacherId);
            if (headTeacher == null || !"TEACHER".equals(headTeacher.getRole())) {
                throw new BusinessException(400, "班主任必须是有效的教师账号");
            }
            c.setHeadTeacherId(headTeacherId);
        } else if (c.getHeadTeacherId() == null) {
            c.setHeadTeacherId(UserContext.userId());
        }
        if (c.getId() == null) {
            clazzMapper.insert(c);
        } else {
            clazzMapper.updateById(c);
        }
        return c.getId();
    }

    @Transactional
    public void delete(Long id) {
        requireOwner(id);
        if (clazzMapper.selectById(id) == null) {
            throw new BusinessException(404, "班级不存在");
        }
        List<Long> hwIds = homeworkMapper.selectList(new LambdaQueryWrapper<Homework>()
                        .eq(Homework::getClassId, id))
                .stream().map(Homework::getId).collect(Collectors.toList());
        if (!hwIds.isEmpty()) {
            homeworkSubmissionMapper.delete(new LambdaQueryWrapper<HomeworkSubmission>().in(
                    HomeworkSubmission::getHomeworkId, hwIds));
            aiSessionMapper.delete(new LambdaQueryWrapper<com.tpt.entity.AiSession>().in(
                    com.tpt.entity.AiSession::getHomeworkId, hwIds));
        }
        homeworkMapper.delete(new LambdaQueryWrapper<Homework>().eq(Homework::getClassId, id));
        classStudentMapper.delete(new LambdaQueryWrapper<ClassStudent>().eq(ClassStudent::getClassId, id));
        courseClassMapper.delete(new LambdaQueryWrapper<CourseClass>().eq(CourseClass::getClassId, id));
        examClassMapper.delete(new LambdaQueryWrapper<ExamClass>().eq(ExamClass::getClassId, id));
        clazzMapper.deleteById(id);
    }

    /** 手动添加学生(按学号关联已有学生账号) */
    public void addStudent(Long classId, String studentNo) {
        requireOwner(classId);
        if (clazzMapper.selectById(classId) == null) {
            throw new BusinessException(404, "班级不存在");
        }
        if (StringUtils.isBlank(studentNo)) {
            throw new BusinessException(400, "学号不能为空");
        }
        User u = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getStudentNo, studentNo.trim()));
        if (u == null) {
            throw new BusinessException(400, "学号 " + studentNo + " 对应的学生账号不存在，请先批量导入建立账号");
        }
        if (!"STUDENT".equals(u.getRole())) {
            throw new BusinessException(400, "该账号不是学生账号");
        }
        Long exist = classStudentMapper.selectCount(new LambdaQueryWrapper<ClassStudent>()
                .eq(ClassStudent::getClassId, classId).eq(ClassStudent::getStudentId, u.getId()));
        if (exist == 0) {
            ClassStudent cs = new ClassStudent();
            cs.setClassId(classId);
            cs.setStudentId(u.getId());
            classStudentMapper.insert(cs);
        }
    }

    public void removeStudent(Long classId, Long studentId) {
        requireOwner(classId);
        classStudentMapper.delete(new LambdaQueryWrapper<ClassStudent>()
                .eq(ClassStudent::getClassId, classId)
                .eq(ClassStudent::getStudentId, studentId));
    }

    /** 批量导入学生名单并建立学生账号 */
    public Map<String, Object> importStudents(Long classId, List<Map<String, String>> rows) {
        requireImportPermission(classId);
        if (clazzMapper.selectById(classId) == null) {
            throw new BusinessException(404, "班级不存在");
        }
        int created = 0;
        int added = 0;
        List<Map<String, String>> failed = new ArrayList<>();
        for (Map<String, String> row : rows) {
            String studentNo = row.get("studentNo");
            String name = row.get("name");
            String password = StringUtils.defaultIfBlank(row.get("password"), "123456");
            if (StringUtils.isBlank(studentNo) || StringUtils.isBlank(name)) {
                Map<String, String> f = new HashMap<>(row);
                f.put("reason", "学号和姓名不能为空");
                failed.add(f);
                continue;
            }
            User u = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getStudentNo, studentNo.trim()));
            if (u == null) {
                u = new User();
                u.setUsername(studentNo.trim());
                u.setPassword(authService.encode(password));
                u.setRealName(name.trim());
                u.setRole("STUDENT");
                u.setStudentNo(studentNo.trim());
                u.setStatus(1);
                userMapper.insert(u);
                created++;
                ClassStudent cs = new ClassStudent();
                cs.setClassId(classId);
                cs.setStudentId(u.getId());
                classStudentMapper.insert(cs);
                added++;
            } else {
                // 学号已存在：提示不可导入，不创建账号也不加入班级
                Map<String, String> f = new HashMap<>(row);
                f.put("reason", "STUDENT".equals(u.getRole())
                        ? "该学号已存在账号，不可重复导入，请用\"手动添加学生\"关联"
                        : "学号已被非学生账号占用");
                failed.add(f);
            }
        }
        Map<String, Object> res = new HashMap<>();
        res.put("created", created);
        res.put("added", added);
        res.put("failed", failed);
        return res;
    }

    /** 学生的班级id列表 */
    public List<Long> classIdsOfStudent(Long studentId) {
        return classStudentMapper.selectList(new LambdaQueryWrapper<ClassStudent>()
                        .eq(ClassStudent::getStudentId, studentId))
                .stream().map(ClassStudent::getClassId).collect(Collectors.toList());
    }

    /** 教师可查看的班级：本人担任班主任的班级，以及本人授课课程关联的班级 */
    public List<Long> classIdsOfTeacher(Long teacherId) {
        List<Long> ids = clazzMapper.selectList(new LambdaQueryWrapper<Clazz>()
                        .eq(Clazz::getHeadTeacherId, teacherId))
                .stream().map(Clazz::getId).collect(Collectors.toList());
        List<Long> courseIds = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                        .eq(Course::getTeacherId, teacherId))
                .stream().map(Course::getId).collect(Collectors.toList());
        if (!courseIds.isEmpty()) {
            for (CourseClass cc : courseClassMapper.selectList(new LambdaQueryWrapper<CourseClass>()
                    .in(CourseClass::getCourseId, courseIds))) {
                if (!ids.contains(cc.getClassId())) {
                    ids.add(cc.getClassId());
                }
            }
        }
        return ids;
    }

    /** 当前登录用户的班级可见范围；null 表示管理员可看全部 */
    private List<Long> visibleClassIds() {
        LoginUser lu = UserContext.get();
        if ("ADMIN".equals(lu.getRole())) {
            return null;
        }
        if ("TEACHER".equals(lu.getRole())) {
            return classIdsOfTeacher(lu.getId());
        }
        if ("STUDENT".equals(lu.getRole())) {
            return classIdsOfStudent(lu.getId());
        }
        return new ArrayList<>();
    }

    /** 我的班级列表(学生)：班级基础资料 */
    public List<Map<String, Object>> myClasses(Long studentId) {
        List<Long> classIds = classIdsOfStudent(studentId);
        if (classIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Clazz> list = clazzMapper.selectBatchIds(classIds);
        Map<Long, User> teachers = userMap(list.stream().map(Clazz::getHeadTeacherId)
                .filter(java.util.Objects::nonNull).collect(Collectors.toList()));
        List<Map<String, Object>> res = new ArrayList<>();
        for (Clazz c : list) {
            res.add(toMap(c, teachers));
        }
        return res;
    }

    /** 我的班级详情(学生)：基础资料 + 本班同学名单，非本班成员禁止查看 */
    public Map<String, Object> myClassDetail(Long classId, Long studentId) {
        if (!classIdsOfStudent(studentId).contains(classId)) {
            throw new BusinessException(403, "你不是该班级成员，无法查看");
        }
        Clazz c = clazzMapper.selectById(classId);
        if (c == null) {
            throw new BusinessException(404, "班级不存在");
        }
        Map<String, Object> res = toMap(c, userMap(c.getHeadTeacherId() == null
                ? new ArrayList<>() : java.util.Collections.singletonList(c.getHeadTeacherId())));
        // 本班同学名单
        List<Long> studentIds = classStudentMapper.selectList(new LambdaQueryWrapper<ClassStudent>()
                        .eq(ClassStudent::getClassId, classId))
                .stream().map(ClassStudent::getStudentId).collect(Collectors.toList());
        List<Map<String, Object>> classmates = new ArrayList<>();
        if (!studentIds.isEmpty()) {
            for (User u : userMapper.selectBatchIds(studentIds)) {
                Map<String, Object> m = new HashMap<>();
                m.put("id", u.getId());
                m.put("studentNo", u.getStudentNo());
                m.put("realName", u.getRealName());
                m.put("email", u.getEmail());
                classmates.add(m);
            }
        }
        res.put("classmates", classmates);
        // 关联课程
        List<Long> courseIds = courseClassMapper.selectList(new LambdaQueryWrapper<CourseClass>()
                        .eq(CourseClass::getClassId, classId))
                .stream().map(CourseClass::getCourseId).collect(Collectors.toList());
        List<Map<String, Object>> courses = new ArrayList<>();
        if (!courseIds.isEmpty()) {
            for (Course course : courseMapper.selectBatchIds(courseIds)) {
                Map<String, Object> cm = new HashMap<>();
                cm.put("id", course.getId());
                cm.put("name", course.getName());
                User t = course.getTeacherId() == null ? null : userMapper.selectById(course.getTeacherId());
                cm.put("teacherName", t == null ? "" : t.getRealName());
                courses.add(cm);
            }
        }
        res.put("courses", courses);
        return res;
    }

    private Map<String, Object> toMap(Clazz c, Map<Long, User> teachers) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("name", c.getName());
        m.put("grade", c.getGrade());
        m.put("major", c.getMajor());
        m.put("headTeacherId", c.getHeadTeacherId());
        User t = c.getHeadTeacherId() == null ? null : teachers.get(c.getHeadTeacherId());
        m.put("headTeacherName", t == null ? "" : t.getRealName());
        m.put("studentCount", classStudentMapper.selectCount(new LambdaQueryWrapper<ClassStudent>()
                .eq(ClassStudent::getClassId, c.getId())));
        m.put("createdAt", c.getCreatedAt());
        return m;
    }

    private Map<Long, User> userMap(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashMap<>();
        }
        return userMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a));
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }
}
