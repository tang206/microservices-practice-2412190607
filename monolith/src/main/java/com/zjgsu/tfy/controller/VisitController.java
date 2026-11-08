package com.zjgsu.tfy.controller;

import com.zjgsu.tfy.dto.VisitCreateDTO;
import com.zjgsu.tfy.model.Visit;
import com.zjgsu.tfy.service.VisitService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/visits")
public class VisitController {
    private final VisitService visitService;

    public VisitController(VisitService visitService) {
        this.visitService = visitService;
    }

    @PostMapping
    public ResponseEntity<Visit> create(@RequestBody VisitCreateDTO dto){
        Visit saved = visitService.createVisit(dto);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    // 新增：查询全部就诊记录
    @GetMapping
    public ResponseEntity<List<Visit>> listAllVisits(){
        return ResponseEntity.ok(visitService.findAllVisits());
    }

    @GetMapping("/pet/{petId}")
    public ResponseEntity<List<Visit>> getByPet(@PathVariable Long petId){
        return ResponseEntity.ok(visitService.getVisitsByPetId(petId));
    }
}