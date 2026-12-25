package com.tpt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志
 */
@Data
@TableName("op_log")
public class OpLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 操作人ID(未登录操作为null) */
    private Long userId;

    private String username;

    /** ADMIN / TEACHER / STUDENT */
    private String role;

    /** 业务模块 */
    private String module;

    /** 操作动作 */
    private String action;

    /** 操作详情 */
    private String detail;

    private String ip;

    private LocalDateTime createdAt;
}
