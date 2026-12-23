package com.tpt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 题目
 */
@Data
@TableName("question")
public class Question {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long courseId;

    private Long typeId;

    /** 题干 */
    private String stem;

    /** 选项JSON(客观题) */
    private String options;

    /** 答案 */
    private String answer;

    /** 解析 */
    private String analysis;

    /** 难度 1简单 2中等 3困难 */
    private Integer difficulty;

    private Long createdBy;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
