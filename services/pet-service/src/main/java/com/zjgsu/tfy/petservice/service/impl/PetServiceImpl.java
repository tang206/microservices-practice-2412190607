package com.zjgsu.tfy.petservice.service.impl;

import com.zjgsu.tfy.petservice.entity.Pet;
import com.zjgsu.tfy.petservice.mapper.PetMapper;
import com.zjgsu.tfy.petservice.service.PetService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;

@Service
public class PetServiceImpl implements PetService {
    @Resource
    private PetMapper petMapper;

    @Override
    public void addPet(Pet pet) {
        petMapper.insert(pet);
    }

    @Override
    public Pet getPetById(Long id) {
        return petMapper.selectById(id);
    }
}