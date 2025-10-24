package com.mycompany.chatbottelegram.entity;

import java.time.LocalDateTime;
import javax.persistence.*;

@Entity
@Table(name = "keywords")
public class Keyword {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String keyword;
    
    @Column(columnDefinition = "TEXT", nullable = false)
    private String response;
    
    @Column(nullable = false)
    private boolean isActive = true;
    
    @Column(name = "is_regex", nullable = false)
    private boolean isRegex = false;
    
    @Column(name = "case_sensitive", nullable = false)
    private boolean caseSensitive = false;
    
    @Column(name = "priority", nullable = false)
    private int priority = 0;
    
    @Column(name = "usage_count", nullable = false)
    private int usageCount = 0;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Constructors
    public Keyword() {
        this.createdAt = LocalDateTime.now();
    }
    
    public Keyword(String keyword, String response) {
        this();
        this.keyword = keyword;
        this.response = response;
    }
    
    public Keyword(String keyword, String response, boolean isRegex, boolean caseSensitive) {
        this(keyword, response);
        this.isRegex = isRegex;
        this.caseSensitive = caseSensitive;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getKeyword() {
        return keyword;
    }
    
    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
    
    public String getResponse() {
        return response;
    }
    
    public void setResponse(String response) {
        this.response = response;
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public boolean isRegex() {
        return isRegex;
    }
    
    public void setRegex(boolean regex) {
        isRegex = regex;
    }
    
    public boolean isCaseSensitive() {
        return caseSensitive;
    }
    
    public void setCaseSensitive(boolean caseSensitive) {
        this.caseSensitive = caseSensitive;
    }
    
    public int getPriority() {
        return priority;
    }
    
    public void setPriority(int priority) {
        this.priority = priority;
    }
    
    public int getUsageCount() {
        return usageCount;
    }
    
    public void setUsageCount(int usageCount) {
        this.usageCount = usageCount;
    }
    
    public void incrementUsageCount() {
        this.usageCount++;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
} 