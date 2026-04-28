package com.knowquest.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

/**
 * 用户模型类
 */
public class User {
    
    private String id;
    private String username;
    private String email;
    private int reputation;
    private LocalDateTime createdAt;
    
    public User() {
        this.createdAt = LocalDateTime.now();
        this.reputation = 0;
    }
    
    public User(String id, String username, String email) {
        this();
        this.id = id;
        this.username = username;
        this.email = email;
    }
    
    @JsonProperty("id")
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    @JsonProperty("username")
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    @JsonProperty("email")
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    @JsonProperty("reputation")
    public int getReputation() {
        return reputation;
    }
    
    public void setReputation(int reputation) {
        this.reputation = reputation;
    }
    
    @JsonProperty("createdAt")
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public String toString() {
        return "User{" +
                "id='" + id + '\'' +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", reputation=" + reputation +
                ", createdAt=" + createdAt +
                '}';
    }
}
