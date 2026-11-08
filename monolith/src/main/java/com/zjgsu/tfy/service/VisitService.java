package com.zjgsu.tfy.service;

import com.zjgsu.tfy.dto.VisitCreateDTO;
import com.zjgsu.tfy.model.Visit;
import com.zjgsu.tfy.repository.PetRepository;
import com.zjgsu.tfy.repository.VisitRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class VisitService {
    private final VisitRepository visitRepository;
    private final PetRepository petRepository;

    public VisitService(VisitRepository visitRepository, PetRepository petRepository) {
        this.visitRepository = visitRepository;
        this.petRepository = petRepository;
    }

    public Visit createVisit(VisitCreateDTO dto){
        if(petRepository.findById(dto.getPetId()).isEmpty()){
            throw new RuntimeException("该宠物不存在，无法添加就诊记录");
        }
        Visit visit = new Visit();
        visit.setPetId(dto.getPetId());
        visit.setDescription(dto.getDescription());
        visit.setVisitDate(dto.getVisitDate());
        return visitRepository.save(visit);
    }

    public List<Visit> getVisitsByPetId(Long petId){
        return visitRepository.findByPetId(petId);
    }

    public List<Visit> findAllVisits(){
        return visitRepository.findAll();
    }
}