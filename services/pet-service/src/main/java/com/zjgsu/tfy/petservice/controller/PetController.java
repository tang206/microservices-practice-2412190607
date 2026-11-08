package com.zjgsu.tfy.petservice.controller;

import com.zjgsu.tfy.petservice.entity.Pet;
import com.zjgsu.tfy.petservice.service.PetService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;

@RestController
@RequestMapping("/pet")
public class PetController {
    @Resource
    private PetService petService;

    @PostMapping("/add")
    public String add(@RequestBody Pet pet){
        petService.addPet(pet);
        return "success";
    }
}