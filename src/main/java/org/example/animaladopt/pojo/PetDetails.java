package org.example.animaladopt.pojo;

import java.util.List;

public class PetDetails {
    private Pet pet;
    private List<PetImage> images;
    private List<VaccinationRecord> vaccinationRecords;

    public PetDetails() {}
    public Pet getPet() { return pet; }
    public void setPet(Pet pet) { this.pet = pet; }
    public List<PetImage> getImages() { return images; }
    public void setImages(List<PetImage> images) { this.images = images; }
    public List<VaccinationRecord> getVaccinationRecords() { return vaccinationRecords; }
    public void setVaccinationRecords(List<VaccinationRecord> vaccinationRecords) { this.vaccinationRecords = vaccinationRecords; }
}

