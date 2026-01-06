package org.example.animaladopt.pojo;

import java.time.LocalDateTime;

public class Seller {
    private Long id;
    private String name;
    private String contactInfo;
    private String location;
    private LocalDateTime createdAt;
    private String profilePic;
    private String loginName;
    private String password;

    public Seller() {
    }

    public Seller(Long id, String name, String contactInfo, String location, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.contactInfo = contactInfo;
        this.location = location;
        this.createdAt = createdAt;
    }
    
    public Seller(Long id, String name, String contactInfo, String location, LocalDateTime createdAt, String profilePic) {
        this.id = id;
        this.name = name;
        this.contactInfo = contactInfo;
        this.location = location;
        this.createdAt = createdAt;
        this.profilePic = profilePic;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getProfilePic() { return profilePic; }
    public void setProfilePic(String profilePic) { this.profilePic = profilePic; }
    public String getLoginName() { return loginName; }
    public void setLoginName(String loginName) { this.loginName = loginName; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    @Override
    public String toString() {
        return "Seller{" + "id=" + id + ", name='" + name + '\'' + '}';
    }
}