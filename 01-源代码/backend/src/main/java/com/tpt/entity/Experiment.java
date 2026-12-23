package com.tpt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 实验
 */
@Data
@TableName("experiment")
public class Experiment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long courseId;

    private String title;

    /** 实验要求 */
    private String description;

    /** 语言 */
    private String language;

    /** 起始模板代码 */
    private String starterCode;

    /** 测试用例JSON [{"input":"","expected":""}] */
    private String testCases;

    /** 运行时限(毫秒) */
    private Integer timeLimitMs;

    private Long createdBy;

    private LocalDateTime createdAt;
}
