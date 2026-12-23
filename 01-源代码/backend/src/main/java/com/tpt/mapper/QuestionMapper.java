package com.tpt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tpt.entity.Question;
import org.apache.ibatis.annotations.Mapper;

/**
 * Question Mapper
 */
@Mapper
public interface QuestionMapper extends BaseMapper<Question> {
}
