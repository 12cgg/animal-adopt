package org.example.animaladopt.pojo;

import java.time.LocalDate;

public class VaccinationRecord {
    private Long id;
    private Long petId;
    private String vaccineName;
    private LocalDate dateAdministered;
    private String notes;

    public VaccinationRecord() {}
    public VaccinationRecord(Long id, Long petId, String vaccineName, LocalDate dateAdministered, String notes) { this.id = id; this.petId = petId; this.vaccineName = vaccineName; this.dateAdministered = dateAdministered; this.notes = notes; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPetId() { return petId; }
    public void setPetId(Long petId) { this.petId = petId; }
    public String getVaccineName() { return vaccineName; }
    public void setVaccineName(String vaccineName) { this.vaccineName = vaccineName; }
    public LocalDate getDateAdministered() { return dateAdministered; }
    public void setDateAdministered(LocalDate dateAdministered) { this.dateAdministered = dateAdministered; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    @Override public String toString() { return "VaccinationRecord{"+"id="+id+",vaccine='"+vaccineName+"'}"; }
}

