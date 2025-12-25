package org.example.animaladopt.pojo;

public class AdoptionEnvPhoto {
    private Long id;
    private Long requestId;
    private String url;
    private String description;

    public AdoptionEnvPhoto() {}
    public AdoptionEnvPhoto(Long id, Long requestId, String url, String description) { this.id = id; this.requestId = requestId; this.url = url; this.description = description; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    @Override public String toString() { return "AdoptionEnvPhoto{"+"id="+id+",url='"+url+"'}"; }
}

