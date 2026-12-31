package com.tpt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tpt.common.BusinessException;
import com.tpt.entity.KnowledgeChapter;
import com.tpt.entity.KnowledgePoint;
import com.tpt.entity.PointLink;
import com.tpt.entity.Question;
import com.tpt.entity.Experiment;
import com.tpt.entity.Homework;
import com.tpt.mapper.ExperimentMapper;
import com.tpt.mapper.HomeworkMapper;
import com.tpt.mapper.KnowledgeChapterMapper;
import com.tpt.mapper.KnowledgePointMapper;
import com.tpt.mapper.PointLinkMapper;
import com.tpt.mapper.QuestionMapper;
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
 * 课程知识图谱服务
 */
@Service
@RequiredArgsConstructor
public class KnowledgeService {

    private final KnowledgeChapterMapper chapterMapper;
    private final KnowledgePointMapper pointMapper;
    private final PointLinkMapper pointLinkMapper;
    private final QuestionMapper questionMapper;
    private final HomeworkMapper homeworkMapper;
    private final ExperimentMapper experimentMapper;
    private final CourseService courseService;

    // ---------------- 章节 ----------------

    public List<Map<String, Object>> chapterList(Long courseId, String keyword) {
        courseService.requireReadAccess(courseId);
        LambdaQueryWrapper<KnowledgeChapter> qw = new LambdaQueryWrapper<>();
        qw.eq(KnowledgeChapter::getCourseId, courseId);
        if (StringUtils.isNotBlank(keyword)) {
            qw.like(KnowledgeChapter::getName, keyword);
        }
        qw.orderByAsc(KnowledgeChapter::getSortNo).orderByAsc(KnowledgeChapter::getId);
        List<Map<String, Object>> res = new ArrayList<>();
        for (KnowledgeChapter c : chapterMapper.selectList(qw)) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", c.getId());
            m.put("name", c.getName());
            m.put("description", c.getDescription());
            m.put("sortNo", c.getSortNo());
            m.put("pointCount", pointMapper.selectCount(new LambdaQueryWrapper<KnowledgePoint>()
                    .eq(KnowledgePoint::getChapterId, c.getId())));
            res.add(m);
        }
        return res;
    }

    public Long saveChapter(Long id, Map<String, Object> body) {
        Long courseId = Long.valueOf(String.valueOf(body.get("courseId")));
        courseService.requireOwner(courseId);
        KnowledgeChapter c = id == null ? new KnowledgeChapter() : chapterMapper.selectById(id);
        if (c == null) {
            throw new BusinessException(404, "章节不存在");
        }
        if (id != null) {
            courseService.requireOwner(c.getCourseId());
        }
        String name = str(body.get("name"));
        if (StringUtils.isBlank(name)) {
            throw new BusinessException(400, "章节名称不能为空");
        }
        c.setCourseId(Long.valueOf(String.valueOf(body.get("courseId"))));
        c.setName(name.trim());
        c.setDescription(str(body.get("description")));
        c.setSortNo(body.get("sortNo") == null ? 0 : Integer.valueOf(String.valueOf(body.get("sortNo"))));
        if (c.getId() == null) {
            chapterMapper.insert(c);
        } else {
            chapterMapper.updateById(c);
        }
        return c.getId();
    }

    @Transactional
    public void deleteChapter(Long id) {
        KnowledgeChapter ch = chapterMapper.selectById(id);
        if (ch == null) {
            throw new BusinessException(404, "章节不存在");
        }
        courseService.requireOwner(ch.getCourseId());
        List<KnowledgePoint> points = pointMapper.selectList(new LambdaQueryWrapper<KnowledgePoint>()
                .eq(KnowledgePoint::getChapterId, id));
        List<Long> kpIds = points.stream().map(KnowledgePoint::getId).collect(Collectors.toList());
        if (!kpIds.isEmpty()) {
            pointLinkMapper.delete(new LambdaQueryWrapper<PointLink>().in(PointLink::getKpId, kpIds));
            pointMapper.deleteBatchIds(kpIds);
        }
        chapterMapper.deleteById(id);
    }

    // ---------------- 知识点 ----------------

    public List<Map<String, Object>> pointList(Long courseId, Long chapterId, String keyword) {
        courseService.requireReadAccess(courseId);
        LambdaQueryWrapper<KnowledgePoint> qw = new LambdaQueryWrapper<>();
        qw.eq(KnowledgePoint::getCourseId, courseId);
        if (chapterId != null) {
            qw.eq(KnowledgePoint::getChapterId, chapterId);
        }
        if (StringUtils.isNotBlank(keyword)) {
            qw.and(w -> w.like(KnowledgePoint::getName, keyword)
                    .or().like(KnowledgePoint::getDescription, keyword));
        }
        qw.orderByAsc(KnowledgePoint::getSortNo).orderByAsc(KnowledgePoint::getId);
        List<Map<String, Object>> res = new ArrayList<>();
        for (KnowledgePoint p : pointMapper.selectList(qw)) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", p.getId());
            m.put("name", p.getName());
            m.put("description", p.getDescription());
            m.put("chapterId", p.getChapterId());
            m.put("sortNo", p.getSortNo());
            KnowledgeChapter ch = p.getChapterId() == null ? null : chapterMapper.selectById(p.getChapterId());
            m.put("chapterName", ch == null ? "" : ch.getName());
            m.put("linkCount", pointLinkMapper.selectCount(new LambdaQueryWrapper<PointLink>()
                    .eq(PointLink::getKpId, p.getId())));
            res.add(m);
        }
        return res;
    }

    public Long savePoint(Long id, Map<String, Object> body) {
        Long courseId = Long.valueOf(String.valueOf(body.get("courseId")));
        courseService.requireOwner(courseId);
        KnowledgePoint p = id == null ? new KnowledgePoint() : pointMapper.selectById(id);
        if (p == null) {
            throw new BusinessException(404, "知识点不存在");
        }
        if (id != null) {
            courseService.requireOwner(p.getCourseId());
        }
        String name = str(body.get("name"));
        if (StringUtils.isBlank(name)) {
            throw new BusinessException(400, "知识点名称不能为空");
        }
        p.setCourseId(Long.valueOf(String.valueOf(body.get("courseId"))));
        p.setChapterId(body.get("chapterId") == null ? null : Long.valueOf(String.valueOf(body.get("chapterId"))));
        p.setName(name.trim());
        p.setDescription(str(body.get("description")));
        p.setSortNo(body.get("sortNo") == null ? 0 : Integer.valueOf(String.valueOf(body.get("sortNo"))));
        if (p.getId() == null) {
            pointMapper.insert(p);
        } else {
            pointMapper.updateById(p);
        }
        return p.getId();
    }

    public void deletePoint(Long id) {
        KnowledgePoint p = pointMapper.selectById(id);
        if (p == null) {
            throw new BusinessException(404, "知识点不存在");
        }
        courseService.requireOwner(p.getCourseId());
        pointLinkMapper.delete(new LambdaQueryWrapper<PointLink>().eq(PointLink::getKpId, id));
        pointMapper.deleteById(id);
    }

    /** 图谱数据: 章节->知识点 树 + 知识点关联统计 */
    public Map<String, Object> graph(Long courseId) {
        courseService.requireReadAccess(courseId);
        List<KnowledgeChapter> chapters = chapterMapper.selectList(new LambdaQueryWrapper<KnowledgeChapter>()
                .eq(KnowledgeChapter::getCourseId, courseId)
                .orderByAsc(KnowledgeChapter::getSortNo));
        List<KnowledgePoint> points = pointMapper.selectList(new LambdaQueryWrapper<KnowledgePoint>()
                .eq(KnowledgePoint::getCourseId, courseId));
        List<Map<String, Object>> nodes = new ArrayList<>();
        List<Map<String, Object>> links = new ArrayList<>();
        Map<Long, Integer> linkCounts = new HashMap<>();
        for (KnowledgePoint p : points) {
            linkCounts.put(p.getId(), pointLinkMapper.selectCount(new LambdaQueryWrapper<PointLink>()
                    .eq(PointLink::getKpId, p.getId())).intValue());
        }
        for (KnowledgeChapter c : chapters) {
            Map<String, Object> node = new HashMap<>();
            node.put("id", "c" + c.getId());
            node.put("name", c.getName());
            node.put("category", 0);
            node.put("symbolSize", 60);
            nodes.add(node);
        }
        for (KnowledgePoint p : points) {
            Map<String, Object> node = new HashMap<>();
            node.put("id", "p" + p.getId());
            node.put("name", p.getName());
            node.put("category", 1);
            node.put("symbolSize", Math.max(20, 18 + linkCounts.getOrDefault(p.getId(), 0) * 2));
            node.put("linkCount", linkCounts.getOrDefault(p.getId(), 0));
            node.put("description", p.getDescription());
            node.put("chapterId", p.getChapterId());
            node.put("pointId", p.getId());
            nodes.add(node);
            if (p.getChapterId() != null) {
                Map<String, Object> link = new HashMap<>();
                link.put("source", "c" + p.getChapterId());
                link.put("target", "p" + p.getId());
                link.put("relation", "chapter");
                links.add(link);
            }
        }
        // 知识点-知识点关联(共享题目/作业/实验)
        Map<String, Integer> pairCount = new HashMap<>();
        for (KnowledgePoint p : points) {
            List<String> sources = pointLinkMapper.selectList(new LambdaQueryWrapper<PointLink>()
                            .eq(PointLink::getKpId, p.getId()))
                    .stream().map(l -> l.getSourceType() + ":" + l.getSourceId()).collect(Collectors.toList());
            for (KnowledgePoint q : points) {
                if (q.getId() <= p.getId()) {
                    continue;
                }
                List<String> sources2 = pointLinkMapper.selectList(new LambdaQueryWrapper<PointLink>()
                                .eq(PointLink::getKpId, q.getId()))
                        .stream().map(l -> l.getSourceType() + ":" + l.getSourceId()).collect(Collectors.toList());
                long common = sources2.stream().filter(sources::contains).count();
                if (common > 0) {
                    pairCount.put("p" + p.getId() + "->p" + q.getId(), (int) common);
                }
            }
        }
        for (Map.Entry<String, Integer> en : pairCount.entrySet()) {
            String[] parts = en.getKey().split("->");
            Map<String, Object> link = new HashMap<>();
            link.put("source", parts[0]);
            link.put("target", parts[1]);
            link.put("relation", "shared");
            link.put("weight", en.getValue());
            links.add(link);
        }
        Map<String, Object> res = new HashMap<>();
        res.put("nodes", nodes);
        res.put("links", links);
        return res;
    }

    /** 知识点关联的资源列表 */
    public Map<String, Object> pointLinks(Long kpId) {
        KnowledgePoint p = pointMapper.selectById(kpId);
        if (p == null) {
            throw new BusinessException(404, "知识点不存在");
        }
        courseService.requireReadAccess(p.getCourseId());
        List<PointLink> links = pointLinkMapper.selectList(new LambdaQueryWrapper<PointLink>()
                .eq(PointLink::getKpId, kpId));
        List<Map<String, Object>> questions = new ArrayList<>();
        List<Map<String, Object>> homeworks = new ArrayList<>();
        List<Map<String, Object>> experiments = new ArrayList<>();
        for (PointLink l : links) {
            if ("question".equals(l.getSourceType())) {
                Question q = questionMapper.selectById(l.getSourceId());
                if (q != null) {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", q.getId());
                    m.put("stem", abbreviate(q.getStem(), 80));
                    m.put("difficulty", q.getDifficulty());
                    questions.add(m);
                }
            } else if ("homework".equals(l.getSourceType())) {
                Homework h = homeworkMapper.selectById(l.getSourceId());
                if (h != null) {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", h.getId());
                    m.put("title", h.getTitle());
                    homeworks.add(m);
                }
            } else if ("experiment".equals(l.getSourceType())) {
                Experiment e = experimentMapper.selectById(l.getSourceId());
                if (e != null) {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", e.getId());
                    m.put("title", e.getTitle());
                    experiments.add(m);
                }
            }
        }
        Map<String, Object> res = new HashMap<>();
        res.put("point", p);
        res.put("questions", questions);
        res.put("homeworks", homeworks);
        res.put("experiments", experiments);
        return res;
    }

    /** 全局搜索知识点 */
    public List<Map<String, Object>> search(Long courseId, String keyword) {
        return pointList(courseId, null, keyword);
    }

    private String abbreviate(String s, int max) {
        if (s == null) {
            return "";
        }
        String plain = s.replaceAll("<[^>]+>", "");
        return plain.length() > max ? plain.substring(0, max) + "..." : plain;
    }

    private String str(Object o) {
        return o == null ? null : String.valueOf(o);
    }
}
