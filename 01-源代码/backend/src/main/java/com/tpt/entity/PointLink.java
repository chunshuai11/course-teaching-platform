package com.tpt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 知识点关联(题目/作业/实验 -> 知识点)
 */
@Data
@TableName("point_link")
public class PointLink {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long courseId;

    private Long kpId;

    /** question / homework / experiment */
    private String sourceType;

    private Long sourceId;
}
