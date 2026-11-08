package com.zjgsu.tfy.model;

import jakarta.persistence.*;

@Entity
@Table(name = "pet")
public class Pet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Column(name = "birth_date")
    private String birthDate;
    @Column(name = "pet_type")
    private String petType;

    public Pet(){}

    public Pet(Long id, String name, String birthDate, String petType) {
        this.id = id;
        this.name = name;
        this.birthDate = birthDate;
        this.petType = petType;
    }

    public Long getId() {return id;}
    public void setId(Long id) {this.id = id;}
    public String getName() {return name;}
    public void setName(String name) {this.name = name;}
    public String getBirthDate() {return birthDate;}
    public void setBirthDate(String birthDate) {this.birthDate = birthDate;}
    public String getPetType() {return petType;}
    public void setPetType(String petType) {this.petType = petType;}
}