package com.iam.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.iam.entity.AuthCode;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AuthCodeMapper extends BaseMapper<AuthCode> {
}
