package com.zjgsu.tfy.repository;

import com.zjgsu.tfy.model.Visit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface VisitRepository extends JpaRepository<Visit,Long> {
    List<Visit> findByPetId(Long petId);
}