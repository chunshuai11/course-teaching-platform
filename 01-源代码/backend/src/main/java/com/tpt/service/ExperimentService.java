package com.tpt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tpt.common.BusinessException;
import com.tpt.common.UserContext;
import com.tpt.entity.Course;
import com.tpt.entity.Experiment;
import com.tpt.entity.ExperimentSubmission;
import com.tpt.entity.KnowledgePoint;
import com.tpt.entity.PointLink;
import com.tpt.entity.User;
import com.tpt.mapper.CourseMapper;
import com.tpt.mapper.ExperimentMapper;
import com.tpt.mapper.ExperimentSubmissionMapper;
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
 * 实验管理和在线评测服务
 */
@Service
@RequiredArgsConstructor
public class ExperimentService {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final ExperimentMapper experimentMapper;
    private final ExperimentSubmissionMapper submissionMapper;
    private final CourseMapper courseMapper;
    private final PointLinkMapper pointLinkMapper;
    private final KnowledgePointMapper pointMapper;
    private final UserMapper userMapper;
    private final JudgeService judgeService;
    private final CourseService courseService;

    public Map<String, Object> page(Long courseId, long page, long size) {
        LambdaQueryWrapper<Experiment> qw = new LambdaQueryWrapper<>();
        if (courseId != null) {
            qw.eq(Experiment::getCourseId, courseId);
        }
        if ("STUDENT".equals(UserContext.get().getRole())) {
            List<Long> myCourseIds = courseService.courseIdsOfStudent(UserContext.userId());
            if (myCourseIds.isEmpty()) {
                Map<String, Object> empty = new HashMap<>();
                empty.put("total", 0L);
                empty.put("list", new ArrayList<>());
                return empty;
            }
            qw.in(Experiment::getCourseId, myCourseIds);
        } else if ("TEACHER".equals(UserContext.get().getRole())) {
            List<Long> myCourseIds = courseService.courseIdsOfTeacher(UserContext.userId());
            if (myCourseIds.isEmpty()) {
                Map<String, Object> empty = new HashMap<>();
                empty.put("total", 0L);
                empty.put("list", new ArrayList<>());
                return empty;
            }
            qw.in(Experiment::getCourseId, myCourseIds);
        }
        qw.orderByDesc(Experiment::getCreatedAt);
        Page<Experiment> p = experimentMapper.selectPage(new Page<>(page, size), qw);
        Long studentId = "STUDENT".equals(UserContext.get().getRole()) ? UserContext.userId() : null;
        Long teacherId = "TEACHER".equals(UserContext.get().getRole()) ? UserContext.userId() : null;
        List<Map<String, Object>> list = new ArrayList<>();
        for (Experiment e : p.getRecords()) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", e.getId());
            m.put("title", e.getTitle());
            m.put("courseId", e.getCourseId());
            m.put("language", e.getLanguage());
            m.put("timeLimitMs", e.getTimeLimitMs());
            m.put("createdAt", e.getCreatedAt());
            Course c = courseMapper.selectById(e.getCourseId());
            m.put("courseName", c == null ? "" : c.getName());
            m.put("mine", teacherId != null && c != null
                    && c.getTeacherId() != null && c.getTeacherId().equals(teacherId));
            Long submitCount = submissionMapper.selectCount(new LambdaQueryWrapper<ExperimentSubmission>()
                    .eq(ExperimentSubmission::getExperimentId, e.getId()));
            m.put("submitCount", submitCount);
            if (studentId != null) {
                List<ExperimentSubmission> mine = submissionMapper.selectList(
                        new LambdaQueryWrapper<ExperimentSubmission>()
                                .eq(ExperimentSubmission::getExperimentId, e.getId())
                                .eq(ExperimentSubmission::getStudentId, studentId)
                                .orderByDesc(ExperimentSubmission::getId));
                if (!mine.isEmpty()) {
                    m.put("myBestScore", mine.stream().filter(s -> s.getScore() != null)
                            .map(s -> s.getScore().intValue()).max(Integer::compareTo).orElse(null));
                    m.put("myBestStatus", mine.get(0).getStatus());
                }
            }
            list.add(m);
        }
        Map<String, Object> res = new HashMap<>();
        res.put("total", p.getTotal());
        res.put("list", list);
        return res;
    }

    public Map<String, Object> detail(Long id) {
        Experiment e = experimentMapper.selectById(id);
        if (e == null) {
            throw new BusinessException(404, "实验不存在");
        }
        if ("STUDENT".equals(UserContext.get().getRole())
                && !courseService.courseIdsOfStudent(UserContext.userId()).contains(e.getCourseId())) {
            throw new BusinessException(403, "你未参加该课程的实验");
        }
        if ("TEACHER".equals(UserContext.get().getRole())) {
            courseService.requireOwner(e.getCourseId());
        }
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("id", e.getId());
        res.put("title", e.getTitle());
        res.put("description", e.getDescription());
        res.put("courseId", e.getCourseId());
        res.put("language", e.getLanguage());
        res.put("starterCode", e.getStarterCode());
        res.put("testCases", e.getTestCases());
        res.put("timeLimitMs", e.getTimeLimitMs());
        Course c = courseMapper.selectById(e.getCourseId());
        res.put("courseName", c == null ? "" : c.getName());
        // 知识点
        List<Long> kpIds = pointLinkMapper.selectList(new LambdaQueryWrapper<PointLink>()
                        .eq(PointLink::getSourceType, "experiment").eq(PointLink::getSourceId, id))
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
        // 提交记录
        List<ExperimentSubmission> subs;
        if ("STUDENT".equals(UserContext.get().getRole())) {
            subs = submissionMapper.selectList(new LambdaQueryWrapper<ExperimentSubmission>()
                    .eq(ExperimentSubmission::getExperimentId, id)
                    .eq(ExperimentSubmission::getStudentId, UserContext.userId())
                    .orderByDesc(ExperimentSubmission::getId));
        } else {
            subs = submissionMapper.selectList(new LambdaQueryWrapper<ExperimentSubmission>()
                    .eq(ExperimentSubmission::getExperimentId, id)
                    .orderByDesc(ExperimentSubmission::getId));
        }
        List<Map<String, Object>> submissions = new ArrayList<>();
        for (ExperimentSubmission s : subs) {
            Map<String, Object> sm = new HashMap<>();
            sm.put("id", s.getId());
            sm.put("studentId", s.getStudentId());
            User u = userMapper.selectById(s.getStudentId());
            sm.put("studentName", u == null ? "" : u.getRealName());
            sm.put("studentNo", u == null ? "" : u.getStudentNo());
            sm.put("status", s.getStatus());
            sm.put("score", s.getScore());
            sm.put("result", s.getResult());
            sm.put("submitTime", s.getSubmitTime());
            submissions.add(sm);
        }
        res.put("submissions", submissions);
        return res;
    }

    @Transactional
    public Long save(Long id, Map<String, Object> body) {
        Experiment e = id == null ? new Experiment() : experimentMapper.selectById(id);
        if (e == null) {
            throw new BusinessException(404, "实验不存在");
        }
        if (id != null) {
            courseService.requireOwner(e.getCourseId());
        }
        e.setTitle(str(body.get("title")));
        e.setDescription(str(body.get("description")));
        Long courseId = Long.valueOf(String.valueOf(body.get("courseId")));
        courseService.requireOwner(courseId);
        e.setCourseId(courseId);
        e.setLanguage(StringUtils.defaultIfBlank(str(body.get("language")), "java"));
        e.setStarterCode(str(body.get("starterCode")));
        String testCases = str(body.get("testCases"));
        if (StringUtils.isNotBlank(testCases)) {
            try {
                Object parsed = MAPPER.readValue(testCases, Object.class);
                if (!(parsed instanceof List)) {
                    throw new IllegalArgumentException("not array");
                }
                for (Object item : (List<?>) parsed) {
                    if (!(item instanceof Map)) {
                        throw new IllegalArgumentException("not object");
                    }
                    Map<?, ?> tc = (Map<?, ?>) item;
                    if (!tc.containsKey("input") || !tc.containsKey("expected")) {
                        throw new IllegalArgumentException("missing input/expected");
                    }
                }
            } catch (Exception ex) {
                throw new BusinessException(400, "测试用例JSON格式错误，需为 [{input, expected}] 数组");
            }
        }
        e.setTestCases(testCases);
        e.setTimeLimitMs(body.get("timeLimitMs") == null ? 5000
                : Integer.valueOf(String.valueOf(body.get("timeLimitMs"))));
        if (StringUtils.isBlank(e.getTitle())) {
            throw new BusinessException(400, "实验标题不能为空");
        }
        if (e.getId() == null) {
            e.setCreatedBy(UserContext.userId());
            experimentMapper.insert(e);
        } else {
            experimentMapper.updateById(e);
        }
        syncLinks(e.getId(), e.getCourseId(), body.get("kpIds"));
        return e.getId();
    }

    @Transactional
    public void delete(Long id) {
        Experiment e = experimentMapper.selectById(id);
        if (e == null) {
            throw new BusinessException(404, "实验不存在");
        }
        courseService.requireOwner(e.getCourseId());
        submissionMapper.delete(new LambdaQueryWrapper<ExperimentSubmission>()
                .eq(ExperimentSubmission::getExperimentId, id));
        pointLinkMapper.delete(new LambdaQueryWrapper<PointLink>()
                .eq(PointLink::getSourceType, "experiment").eq(PointLink::getSourceId, id));
        experimentMapper.deleteById(id);
    }

    /** 运行代码(可选择保存为提交) */
    @Transactional
    public Map<String, Object> run(Long id, String code, boolean saveSubmission) {
        Experiment e = experimentMapper.selectById(id);
        if (e == null) {
            throw new BusinessException(404, "实验不存在");
        }
        if ("STUDENT".equals(UserContext.get().getRole())
                && !courseService.courseIdsOfStudent(UserContext.userId()).contains(e.getCourseId())) {
            throw new BusinessException(403, "你未参加该课程的实验");
        }
        if ("TEACHER".equals(UserContext.get().getRole())) {
            courseService.requireOwner(e.getCourseId());
        }
        if (saveSubmission && !"STUDENT".equals(UserContext.get().getRole())) {
            throw new BusinessException(403, "只有学生可以保存实验提交");
        }
        if (StringUtils.isBlank(code)) {
            throw new BusinessException(400, "代码不能为空");
        }
        Map<String, Object> result = judgeService.runJava(code, e.getTestCases(), e.getTimeLimitMs());
        if (saveSubmission) {
            ExperimentSubmission s = new ExperimentSubmission();
            s.setExperimentId(id);
            s.setStudentId(UserContext.userId());
            s.setCode(code);
            try {
                s.setResult(MAPPER.writeValueAsString(result));
            } catch (Exception ex) {
                s.setResult("{}");
            }
            Object score = result.get("score");
            s.setScore(score == null ? null : new BigDecimal(String.valueOf(score)));
            s.setStatus(result.get("status") == null ? null : String.valueOf(result.get("status")));
            s.setSubmitTime(LocalDateTime.now());
            submissionMapper.insert(s);
            result.put("submissionId", s.getId());
        }
        return result;
    }

    private void syncLinks(Long sourceId, Long courseId, Object kpIdsObj) {
        pointLinkMapper.delete(new LambdaQueryWrapper<PointLink>()
                .eq(PointLink::getSourceType, "experiment").eq(PointLink::getSourceId, sourceId));
        if (kpIdsObj instanceof List) {
            List<?> kpIds = (List<?>) kpIdsObj;
            for (Object kp : kpIds) {
                PointLink pl = new PointLink();
                pl.setCourseId(courseId);
                pl.setKpId(Long.valueOf(String.valueOf(kp)));
                pl.setSourceType("experiment");
                pl.setSourceId(sourceId);
                pointLinkMapper.insert(pl);
            }
        }
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }
}
