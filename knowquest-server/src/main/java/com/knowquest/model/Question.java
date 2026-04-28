package com.knowquest.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 问题模型类
 */
public class Question {
    
    private String id;
    private String title;
    private String content;
    private User author;
    private LocalDateTime createdAt;
    private List<Tag> tags;
    private String status; // open, closed, resolved
    private int answerCount;
    private int viewCount;
    
    public Question() {
        this.createdAt = LocalDateTime.now();
        this.status = "open";
        this.answerCount = 0;
        this.viewCount = 0;
    }
    
    public Question(String id, String title, String content, User author) {
        this();
        this.id = id;
        this.title = title;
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
    
    @JsonProperty("title")
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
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
    
    @JsonProperty("tags")
    public List<Tag> getTags() {
        return tags;
    }
    
    public void setTags(List<Tag> tags) {
        this.tags = tags;
    }
    
    @JsonProperty("status")
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    @JsonProperty("answerCount")
    public int getAnswerCount() {
        return answerCount;
    }
    
    public void setAnswerCount(int answerCount) {
        this.answerCount = answerCount;
    }
    
    @JsonProperty("viewCount")
    public int getViewCount() {
        return viewCount;
    }
    
    public void setViewCount(int viewCount) {
        this.viewCount = viewCount;
    }
    
    @Override
    public String toString() {
        return "Question{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", content='" + content + '\'' +
                ", author=" + (author != null ? author.getUsername() : null) +
                ", status='" + status + '\'' +
                '}';
    }
}
