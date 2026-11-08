package com.zjgsu.tfy.userservice.mapper;

import com.zjgsu.tfy.userservice.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;

public interface UserMapper {
    @Insert("INSERT INTO t_user(name, age) VALUES(#{name}, #{age})")
    int insert(User user);
}