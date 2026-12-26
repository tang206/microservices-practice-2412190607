package com.zjgsu.tfy.petservice.service;

import com.zjgsu.tfy.petservice.entity.Pet;

public interface PetService {
    void addPet(Pet pet);
    Pet getPetById(Long id);
}