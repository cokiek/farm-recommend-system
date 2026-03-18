package org.example.farmrecommendsystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.farmrecommendsystem.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
    // 继承BaseMapper后，自带CRUD方法，无需手动写SQL
}