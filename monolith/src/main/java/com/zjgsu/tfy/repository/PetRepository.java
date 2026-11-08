package com.zjgsu.tfy.repository;

import com.zjgsu.tfy.model.Pet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PetRepository extends JpaRepository<Pet,Long> {
}