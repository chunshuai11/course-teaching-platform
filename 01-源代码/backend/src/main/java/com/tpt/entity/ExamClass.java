package com.tpt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 考试班级关联
 */
@Data
@TableName("exam_class")
public class ExamClass {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long examId;

    private Long classId;
}
