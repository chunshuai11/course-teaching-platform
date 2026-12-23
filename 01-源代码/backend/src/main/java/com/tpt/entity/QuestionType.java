package com.tpt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 题型
 */
@Data
@TableName("question_type")
public class QuestionType {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long courseId;

    private String name;

    private String description;
}
