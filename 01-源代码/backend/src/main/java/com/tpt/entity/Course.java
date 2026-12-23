package com.tpt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 课程
 */
@Data
@TableName("course")
public class Course {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String code;

    /** 授课教师 */
    private Long teacherId;

    /** 课程介绍(富文本) */
    private String intro;

    /** 课程大纲 */
    private String outline;

    /** OPEN开课 CLOSED结课 */
    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
