package com.tpt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 作业
 */
@Data
@TableName("homework")
public class Homework {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long courseId;

    private Long classId;

    private String title;

    /** 作业要求(富文本) */
    private String content;

    private LocalDateTime startTime;

    private LocalDateTime deadline;

    private Long createdBy;

    private LocalDateTime createdAt;
}
