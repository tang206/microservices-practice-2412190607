package com.zjgsu.tfy.userservice.mapper;

import com.zjgsu.tfy.userservice.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface UserMapper {
    @Insert("INSERT INTO t_user(name, age) VALUES(#{name}, #{age})")
    int insert(User user);
    @Select("SELECT id, name, age FROM t_user WHERE id = #{id}")
    User selectById(@Param("id") Long id);
}