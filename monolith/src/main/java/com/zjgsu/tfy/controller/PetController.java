package com.zjgsu.tfy.controller;

import com.zjgsu.tfy.dto.PetCreateDTO;
import com.zjgsu.tfy.model.Pet;
import com.zjgsu.tfy.service.PetService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/pets")
public class PetController {
    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    @PostMapping
    public ResponseEntity<Pet> create(@RequestBody PetCreateDTO dto){
        Pet saved = petService.createPet(dto);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pet> getOne(@PathVariable Long id){
        Optional<Pet> opt = petService.getPetById(id);
        return opt.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<Pet>> listAll(){
        return ResponseEntity.ok(petService.findAllPets());
    }

    
}