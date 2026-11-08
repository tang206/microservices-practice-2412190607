package com.zjgsu.tfy.dto;

public class VisitCreateDTO {
    private Long petId;
    private String description;
    private String visitDate;

    public Long getPetId() {return petId;}
    public void setPetId(Long petId) {this.petId = petId;}
    public String getDescription() {return description;}
    public void setDescription(String description) {this.description = description;}
    public String getVisitDate() {return visitDate;}
    public void setVisitDate(String visitDate) {this.visitDate = visitDate;}
}