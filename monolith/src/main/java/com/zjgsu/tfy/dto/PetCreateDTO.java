package com.zjgsu.tfy.dto;

public class PetCreateDTO {
    private String name;
    private String birthDate;
    private String petType;

    public String getName() {return name;}
    public void setName(String name) {this.name = name;}
    public String getBirthDate() {return birthDate;}
    public void setBirthDate(String birthDate) {this.birthDate = birthDate;}
    public String getPetType() {return petType;}
    public void setPetType(String petType) {this.petType = petType;}
}