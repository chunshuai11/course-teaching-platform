package com.tpt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 知识图谱章节
 */
@Data
@TableName("knowledge_chapter")
public class KnowledgeChapter {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long courseId;

    private String name;

    private String description;

    private Integer sortNo;
}
