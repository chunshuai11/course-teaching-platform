package com.tpt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 实验提交
 */
@Data
@TableName("experiment_submission")
public class ExperimentSubmission {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long experimentId;

    private Long studentId;

    private String code;

    /** 评测结果JSON */
    private String result;

    private BigDecimal score;

    /** PASS/FAIL/COMPILE_ERROR/RUNTIME_ERROR */
    private String status;

    private LocalDateTime submitTime;
}
