package com.knowquest.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

/**
 * 答案模型类
 */
public class Answer {
    
    private String id;
    private String questionId;
    private String content;
    private User author;
    private LocalDateTime createdAt;
    private int votes;
    private boolean isAccepted;
    
    public Answer() {
        this.createdAt = LocalDateTime.now();
        this.votes = 0;
        this.isAccepted = false;
    }
    
    public Answer(String id, String questionId, String content, User author) {
        this();
        this.id = id;
        this.questionId = questionId;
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
    
    @JsonProperty("questionId")
    public String getQuestionId() {
        return questionId;
    }
    
    public void setQuestionId(String questionId) {
        this.questionId = questionId;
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
    
    @JsonProperty("votes")
    public int getVotes() {
        return votes;
    }
    
    public void setVotes(int votes) {
        this.votes = votes;
    }
    
    @JsonProperty("isAccepted")
    public boolean isAccepted() {
        return isAccepted;
    }
    
    public void setAccepted(boolean accepted) {
        isAccepted = accepted;
    }
    
    @Override
    public String toString() {
        return "Answer{" +
                "id='" + id + '\'' +
                ", questionId='" + questionId + '\'' +
                ", author=" + (author != null ? author.getUsername() : null) +
                ", votes=" + votes +
                ", isAccepted=" + isAccepted +
                '}';
    }
}
