package com.knowquest.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

/**
 * 投票模型类
 */
public class Vote {
    
    private String id;
    private String targetType; // question, answer
    private String targetId;
    private String userId;
    private int value; // 1 or -1
    private LocalDateTime createdAt;
    
    public Vote() {
        this.createdAt = LocalDateTime.now();
    }
    
    public Vote(String id, String targetType, String targetId, String userId, int value) {
        this();
        this.id = id;
        this.targetType = targetType;
        this.targetId = targetId;
        this.userId = userId;
        this.value = value;
    }
    
    @JsonProperty("id")
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    @JsonProperty("targetType")
    public String getTargetType() {
        return targetType;
    }
    
    public void setTargetType(String targetType) {
        this.targetType = targetType;
    }
    
    @JsonProperty("targetId")
    public String getTargetId() {
        return targetId;
    }
    
    public void setTargetId(String targetId) {
        this.targetId = targetId;
    }
    
    @JsonProperty("userId")
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    @JsonProperty("value")
    public int getValue() {
        return value;
    }
    
    public void setValue(int value) {
        this.value = value;
    }
    
    @JsonProperty("createdAt")
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
