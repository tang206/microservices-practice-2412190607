package com.zjgsu.tfy.appointmentservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "pet-service", path = "/pet")
public interface PetClient {
    @GetMapping("/{id}")
    String getPet(@PathVariable("id") Long id);
}