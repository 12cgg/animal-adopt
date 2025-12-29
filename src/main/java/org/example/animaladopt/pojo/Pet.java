package org.example.animaladopt.pojo;

import java.util.List;

public class Pet {
    private Long id;
    private String name;
    private Gender gender;
    private String breed;
    private Integer age;
    private String healthStatus;
    private String personalityDescription;
    private String adoptionRequirements;
    private Integer adoptedStatus; // 0: Available, 1: Adopted, 2: Pending

    // Non-DB fields for UI convenience
    private String imageUrl;
    private PetType type;
    private Seller seller;

    private List<PetImage> images;

    public List<PetImage> getImages() { return images; }
    public void setImages(List<PetImage> images) { this.images = images; }
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }
    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }
    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }
    public String getHealthStatus() { return healthStatus; }
    public void setHealthStatus(String healthStatus) { this.healthStatus = healthStatus; }
    public String getPersonalityDescription() { return personalityDescription; }
    public void setPersonalityDescription(String personalityDescription) { this.personalityDescription = personalityDescription; }
    public String getAdoptionRequirements() { return adoptionRequirements; }
    public void setAdoptionRequirements(String adoptionRequirements) { this.adoptionRequirements = adoptionRequirements; }
    public Integer getAdoptedStatus() { return adoptedStatus; }
    public void setAdoptedStatus(Integer adoptedStatus) { this.adoptedStatus = adoptedStatus; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public PetType getType() { return type; }
    public void setType(PetType type) { this.type = type; }
    public Seller getSeller() { return seller; }
    public void setSeller(Seller seller) { this.seller = seller; }
}
