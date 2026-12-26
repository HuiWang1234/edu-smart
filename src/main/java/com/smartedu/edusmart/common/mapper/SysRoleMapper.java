package com.smartedu.edusmart.common.mapper;

import com.smartedu.edusmart.common.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SysRoleMapper {

    @Select("SELECT role_id, role_code, role_name FROM sys_role WHERE role_code = #{roleCode}::enum_role_code")
    SysRole findByCode(String roleCode);
}
