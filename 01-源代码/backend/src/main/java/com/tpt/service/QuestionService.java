package com.tpt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tpt.common.BusinessException;
import com.tpt.common.UserContext;
import com.tpt.entity.PointLink;
import com.tpt.entity.Question;
import com.tpt.entity.QuestionType;
import com.tpt.mapper.ExamQuestionMapper;
import com.tpt.mapper.PointLinkMapper;
import com.tpt.mapper.QuestionMapper;
import com.tpt.mapper.QuestionTypeMapper;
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
 * 题型和题库管理服务
 */
@Service
@RequiredArgsConstructor
public class QuestionService {

    private final QuestionMapper questionMapper;
    private final QuestionTypeMapper questionTypeMapper;
    private final PointLinkMapper pointLinkMapper;
    private final ExamQuestionMapper examQuestionMapper;
    private final CourseService courseService;

    // ---------------- 题型 ----------------

    public List<Map<String, Object>> typeList(Long courseId) {
        courseService.requireOwner(courseId);
        List<QuestionType> types = questionTypeMapper.selectList(new LambdaQueryWrapper<QuestionType>()
                .eq(QuestionType::getCourseId, courseId).orderByAsc(QuestionType::getId));
        List<Map<String, Object>> res = new ArrayList<>();
        for (QuestionType t : types) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", t.getId());
            m.put("name", t.getName());
            m.put("description", t.getDescription());
            m.put("questionCount", questionMapper.selectCount(new LambdaQueryWrapper<Question>()
                    .eq(Question::getTypeId, t.getId())));
            res.add(m);
        }
        return res;
    }

    public Long saveType(Long id, Long courseId, Map<String, Object> body) {
        courseService.requireOwner(courseId);
        String name = str(body.get("name"));
        if (StringUtils.isBlank(name)) {
            throw new BusinessException(400, "题型名称不能为空");
        }
        Long dup = questionTypeMapper.selectCount(new LambdaQueryWrapper<QuestionType>()
                .eq(QuestionType::getCourseId, courseId)
                .eq(QuestionType::getName, name.trim())
                .ne(id != null, QuestionType::getId, id));
        if (dup > 0) {
            throw new BusinessException(400, "该题型已存在");
        }
        QuestionType t = id == null ? new QuestionType() : questionTypeMapper.selectById(id);
        if (t == null) {
            throw new BusinessException(404, "题型不存在");
        }
        if (id != null) {
            courseService.requireOwner(t.getCourseId());
        }
        t.setCourseId(courseId);
        t.setName(name.trim());
        t.setDescription(str(body.get("description")));
        if (t.getId() == null) {
            questionTypeMapper.insert(t);
        } else {
            questionTypeMapper.updateById(t);
        }
        return t.getId();
    }

    public void deleteType(Long id) {
        QuestionType t = questionTypeMapper.selectById(id);
        if (t != null) {
            courseService.requireOwner(t.getCourseId());
        }
        Long count = questionMapper.selectCount(new LambdaQueryWrapper<Question>().eq(Question::getTypeId, id));
        if (count > 0) {
            throw new BusinessException(400, "该题型下还有 " + count + " 道题目，请先删除题目");
        }
        questionTypeMapper.deleteById(id);
    }

    // ---------------- 题目 ----------------

    public Map<String, Object> questionPage(Long courseId, Long typeId, String keyword, Integer difficulty,
                                            long page, long size) {
        courseService.requireOwner(courseId);
        LambdaQueryWrapper<Question> qw = new LambdaQueryWrapper<>();
        qw.eq(Question::getCourseId, courseId);
        if (typeId != null) {
            qw.eq(Question::getTypeId, typeId);
        }
        if (difficulty != null) {
            qw.eq(Question::getDifficulty, difficulty);
        }
        if (StringUtils.isNotBlank(keyword)) {
            qw.like(Question::getStem, keyword);
        }
        qw.orderByDesc(Question::getCreatedAt);
        Page<Question> p = questionMapper.selectPage(new Page<>(page, size), qw);
        List<Long> typeIds = p.getRecords().stream().map(Question::getTypeId).distinct().collect(Collectors.toList());
        Map<Long, String> typeNames = new HashMap<>();
        if (!typeIds.isEmpty()) {
            typeNames = questionTypeMapper.selectBatchIds(typeIds).stream()
                    .collect(Collectors.toMap(QuestionType::getId, QuestionType::getName, (a, b) -> a));
        }
        List<Map<String, Object>> list = new ArrayList<>();
        for (Question q : p.getRecords()) {
            Map<String, Object> m = toMap(q);
            m.put("typeName", typeNames.getOrDefault(q.getTypeId(), ""));
            list.add(m);
        }
        Map<String, Object> res = new HashMap<>();
        res.put("total", p.getTotal());
        res.put("list", list);
        return res;
    }

    public Map<String, Object> get(Long id) {
        Question q = questionMapper.selectById(id);
        if (q == null) {
            throw new BusinessException(404, "题目不存在");
        }
        courseService.requireOwner(q.getCourseId());
        Map<String, Object> m = toMap(q);
        m.put("typeName", questionTypeMapper.selectById(q.getTypeId()).getName());
        m.put("kpIds", kpIds(id));
        return m;
    }

    @Transactional
    public Long save(Long id, Map<String, Object> body) {
        Question q = id == null ? new Question() : questionMapper.selectById(id);
        if (q == null) {
            throw new BusinessException(404, "题目不存在");
        }
        if (id != null) {
            courseService.requireOwner(q.getCourseId());
        }
        Long courseId = Long.valueOf(String.valueOf(body.get("courseId")));
        courseService.requireOwner(courseId);
        q.setCourseId(courseId);
        q.setTypeId(Long.valueOf(String.valueOf(body.get("typeId"))));
        q.setStem(str(body.get("stem")));
        q.setOptions(str(body.get("options")));
        q.setAnswer(str(body.get("answer")));
        q.setAnalysis(str(body.get("analysis")));
        q.setDifficulty(body.get("difficulty") == null ? 1 : Integer.valueOf(String.valueOf(body.get("difficulty"))));
        if (StringUtils.isBlank(q.getStem())) {
            throw new BusinessException(400, "题干不能为空");
        }
        if (q.getId() == null) {
            q.setCreatedBy(UserContext.userId());
            questionMapper.insert(q);
        } else {
            questionMapper.updateById(q);
        }
        syncLinks(q.getId(), body.get("kpIds"));
        return q.getId();
    }

    @Transactional
    public void delete(Long id) {
        Question q = questionMapper.selectById(id);
        if (q == null) {
            throw new BusinessException(404, "题目不存在");
        }
        courseService.requireOwner(q.getCourseId());
        Long used = examQuestionMapper.selectCount(new LambdaQueryWrapper<com.tpt.entity.ExamQuestion>()
                .eq(com.tpt.entity.ExamQuestion::getQuestionId, id));
        if (used > 0) {
            throw new BusinessException(400, "该题目已被考试引用，无法删除");
        }
        pointLinkMapper.delete(new LambdaQueryWrapper<PointLink>()
                .eq(PointLink::getSourceType, "question").eq(PointLink::getSourceId, id));
        questionMapper.deleteById(id);
    }

    @Transactional
    public void batchDelete(List<Long> ids) {
        for (Long id : ids) {
            delete(id);
        }
    }

    /** 题目批量操作：批量修改难度 / 批量改题型 */
    @Transactional
    public void batchUpdate(List<Long> ids, Long typeId, Integer difficulty) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(400, "请选择题目");
        }
        if (typeId == null && difficulty == null) {
            throw new BusinessException(400, "请选择要修改的内容");
        }
        if (difficulty != null && (difficulty < 1 || difficulty > 3)) {
            throw new BusinessException(400, "难度只能是1-3");
        }
        for (Long id : ids) {
            Question q = questionMapper.selectById(id);
            if (q == null) {
                throw new BusinessException(404, "题目不存在: " + id);
            }
            courseService.requireOwner(q.getCourseId());
            if (typeId != null) {
                QuestionType t = questionTypeMapper.selectById(typeId);
                if (t == null || !q.getCourseId().equals(t.getCourseId())) {
                    throw new BusinessException(400, "目标题型不存在或不属于该课程");
                }
                q.setTypeId(typeId);
            }
            if (difficulty != null) {
                q.setDifficulty(difficulty);
            }
            questionMapper.updateById(q);
        }
    }

    /** 同步知识点关联 */
    public void syncLinks(Long sourceId, Object kpIdsObj) {
        Long courseId = questionMapper.selectById(sourceId).getCourseId();
        pointLinkMapper.delete(new LambdaQueryWrapper<PointLink>()
                .eq(PointLink::getSourceType, "question").eq(PointLink::getSourceId, sourceId));
        if (kpIdsObj instanceof List) {
            List<?> kpIds = (List<?>) kpIdsObj;
            for (Object kp : kpIds) {
                PointLink pl = new PointLink();
                pl.setCourseId(courseId);
                pl.setKpId(Long.valueOf(String.valueOf(kp)));
                pl.setSourceType("question");
                pl.setSourceId(sourceId);
                pointLinkMapper.insert(pl);
            }
        }
    }

    private List<Long> kpIds(Long questionId) {
        return pointLinkMapper.selectList(new LambdaQueryWrapper<PointLink>()
                        .eq(PointLink::getSourceType, "question").eq(PointLink::getSourceId, questionId))
                .stream().map(PointLink::getKpId).collect(Collectors.toList());
    }

    private Map<String, Object> toMap(Question q) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", q.getId());
        m.put("courseId", q.getCourseId());
        m.put("typeId", q.getTypeId());
        m.put("stem", q.getStem());
        m.put("options", q.getOptions());
        m.put("answer", q.getAnswer());
        m.put("analysis", q.getAnalysis());
        m.put("difficulty", q.getDifficulty());
        m.put("createdAt", q.getCreatedAt());
        return m;
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }
}
