package com.tpt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 考试记录
 */
@Data
@TableName("exam_record")
public class ExamRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long examId;

    private Long studentId;

    /** 答案JSON */
    private String answers;

    private BigDecimal objectiveScore;

    private BigDecimal finalScore;

    /** IN_PROGRESS / SUBMITTED / GRADED */
    private String status;

    private LocalDateTime startTime;

    private LocalDateTime submitTime;
}
