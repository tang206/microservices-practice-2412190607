package com.zjgsu.tfy.petservice.mapper;

import com.zjgsu.tfy.petservice.entity.Pet;
import org.apache.ibatis.annotations.Insert;

public interface PetMapper {
    @Insert("INSERT INTO t_pet(pet_name, type) VALUES(#{petName}, #{type})")
    int insert(Pet pet);
}