package com.zjgsu.tfy.petservice.controller;

import com.zjgsu.tfy.petservice.entity.Pet;
import com.zjgsu.tfy.petservice.service.PetService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/pet")
public class PetController {

    private static final Logger log = LoggerFactory.getLogger(PetController.class);

    @Resource
    private PetService petService;

    @Value("${server.port}")
    private String port;

    @Value("${HOSTNAME:unknown}")
    private String hostname;

    @PostMapping("/add")
    public String add(@RequestBody Pet pet) {
        petService.addPet(pet);
        log.info("pet-service instance [{}:{}] add pet: {}", hostname, port, pet.getPetName());
        return "success";
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pet> getById(@PathVariable Long id) {
        log.info("pet-service instance [{}:{}] query pet id={}", hostname, port, id);
        Pet pet = petService.getPetById(id);
        if (pet == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(pet);
    }
}