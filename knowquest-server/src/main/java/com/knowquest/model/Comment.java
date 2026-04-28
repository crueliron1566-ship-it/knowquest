package com.knowquest.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

/**
 * 评论模型类
 */
public class Comment {
    
    private String id;
    private String targetType; // question, answer
    private String targetId;
    private String content;
    private User author;
    private LocalDateTime createdAt;
    
    public Comment() {
        this.createdAt = LocalDateTime.now();
    }
    
    public Comment(String id, String targetType, String targetId, String content, User author) {
        this();
        this.id = id;
        this.targetType = targetType;
        this.targetId = targetId;
        this.content = content;
        this.author = author;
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
    
    @JsonProperty("content")
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    @JsonProperty("author")
    public User getAuthor() {
        return author;
    }
    
    public void setAuthor(User author) {
        this.author = author;
    }
    
    @JsonProperty("createdAt")
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
