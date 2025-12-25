package org.example.animaladopt.pojo;

public class PetImage {
    private Long id;
    private Long petId;
    private String url;
    private String caption;
    private Boolean isPrimary;

    public PetImage() {}
    public PetImage(Long id, Long petId, String url, String caption, Boolean isPrimary) { this.id = id; this.petId = petId; this.url = url; this.caption = caption; this.isPrimary = isPrimary; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPetId() { return petId; }
    public void setPetId(Long petId) { this.petId = petId; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getCaption() { return caption; }
    public void setCaption(String caption) { this.caption = caption; }
    public Boolean getIsPrimary() { return isPrimary; }
    public void setIsPrimary(Boolean isPrimary) { this.isPrimary = isPrimary; }
    @Override public String toString() { return "PetImage{"+"id="+id+",url='"+url+"'}"; }
}

