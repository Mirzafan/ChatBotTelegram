package com.mycompany.chatbottelegram.entity;

import java.time.LocalDateTime;
import javax.persistence.*;
import java.util.List;

@Entity
@Table(name = "broadcasts")
public class Broadcast {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "message_type", nullable = false)
    private Message.MessageType messageType = Message.MessageType.TEXT;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BroadcastStatus status = BroadcastStatus.DRAFT;
    
    @Column(name = "scheduled_at")
    private LocalDateTime scheduledAt;
    
    @Column(name = "sent_at")
    private LocalDateTime sentAt;
    
    @Column(name = "total_recipients", nullable = false)
    private int totalRecipients = 0;
    
    @Column(name = "sent_count", nullable = false)
    private int sentCount = 0;
    
    @Column(name = "failed_count", nullable = false)
    private int failedCount = 0;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum BroadcastStatus {
        DRAFT, SCHEDULED, SENDING, COMPLETED, FAILED, CANCELLED
    }
    
    // Constructors
    public Broadcast() {
        this.createdAt = LocalDateTime.now();
    }
    
    public Broadcast(String title, String message, User createdBy) {
        this();
        this.title = title;
        this.message = message;
        this.createdBy = createdBy;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public Message.MessageType getMessageType() {
        return messageType;
    }
    
    public void setMessageType(Message.MessageType messageType) {
        this.messageType = messageType;
    }
    
    public BroadcastStatus getStatus() {
        return status;
    }
    
    public void setStatus(BroadcastStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }
    
    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }
    
    public LocalDateTime getSentAt() {
        return sentAt;
    }
    
    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }
    
    public int getTotalRecipients() {
        return totalRecipients;
    }
    
    public void setTotalRecipients(int totalRecipients) {
        this.totalRecipients = totalRecipients;
    }
    
    public int getSentCount() {
        return sentCount;
    }
    
    public void setSentCount(int sentCount) {
        this.sentCount = sentCount;
    }
    
    public void incrementSentCount() {
        this.sentCount++;
    }
    
    public int getFailedCount() {
        return failedCount;
    }
    
    public void setFailedCount(int failedCount) {
        this.failedCount = failedCount;
    }
    
    public void incrementFailedCount() {
        this.failedCount++;
    }
    
    public User getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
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