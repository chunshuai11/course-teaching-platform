package com.tpt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tpt.entity.Course;
import org.apache.ibatis.annotations.Mapper;

/**
 * Course Mapper
 */
@Mapper
public interface CourseMapper extends BaseMapper<Course> {
}
