package com.zjgsu.tfy.petservice.mapper;

import com.zjgsu.tfy.petservice.entity.Pet;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface PetMapper {
    @Insert("INSERT INTO t_pet(pet_name, type) VALUES(#{petName}, #{type})")
    int insert(Pet pet);
    @Select("SELECT id, pet_name AS petName, type FROM t_pet WHERE id = #{id}")
    Pet selectById(@Param("id") Long id);
    
}