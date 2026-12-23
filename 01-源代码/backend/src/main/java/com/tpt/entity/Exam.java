package com.tpt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 考试
 */
@Data
@TableName("exam")
public class Exam {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long courseId;

    private String title;

    /** 时长(分钟) */
    private Integer duration;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private BigDecimal totalScore;

    private Long createdBy;

    private LocalDateTime createdAt;
}
