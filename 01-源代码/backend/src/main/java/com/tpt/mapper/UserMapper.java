package com.tpt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tpt.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * User Mapper
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
