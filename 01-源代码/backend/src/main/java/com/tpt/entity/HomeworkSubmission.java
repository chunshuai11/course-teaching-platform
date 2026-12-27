package com.tpt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 作业提交
 */
@Data
@TableName("homework_submission")
public class HomeworkSubmission {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long homeworkId;

    private Long studentId;

    private String content;

    /** 附件JSON [{"name":"","url":"","size":0}] */
    private String attachments;

    private BigDecimal score;

    private String comment;

    private LocalDateTime submitTime;

    private LocalDateTime gradeTime;
}
