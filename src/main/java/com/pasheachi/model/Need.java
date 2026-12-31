package com.pasheachi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "needs")
public class Need {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String ward;

    @Column(nullable = false, length = 140)
    private String itemName;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(nullable = false)
    private int quantityNeeded;

    @Column(nullable = false)
    private int quantityPledged;

    @Column(nullable = false)
    private int quantityDelivered;

    @Column(nullable = false, length = 40)
    private String unit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Urgency urgency;

    @Column(nullable = false)
    private LocalDate deadline;

    @Column(length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NeedStatus status;

    @Column(nullable = false)
    private boolean duplicateWarning;

    @Column(length = 300)
    private String duplicateNotice;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    public Need() {
    }

    public int getRemainingQuantity() {
        return Math.max(0, quantityNeeded - quantityPledged);
    }

    public boolean isFullyPledged() {
        return quantityPledged >= quantityNeeded || status == NeedStatus.FULLY_PLEDGED;
    }

    public boolean isFullyDelivered() {
        return quantityDelivered >= quantityNeeded;
    }

    public int getPledgedPercent() {
        if (quantityNeeded <= 0) {
            return 0;
        }
        return Math.min(100, (int) Math.round((quantityPledged * 100.0) / quantityNeeded));
    }

    public int getDeliveredPercent() {
        if (quantityNeeded <= 0) {
            return 0;
        }
        return Math.min(100, (int) Math.round((quantityDelivered * 100.0) / quantityNeeded));
    }

    public int getPriorityTier() {
        if (quantityPledged < quantityNeeded) {
            return 0;
        }
        if (quantityDelivered < quantityNeeded) {
            return 1;
        }
        return 2;
    }

    public int getUrgencyRank() {
        if (urgency == Urgency.CRITICAL) {
            return 0;
        }
        if (urgency == Urgency.HIGH) {
            return 1;
        }
        return 2;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getWard() {
        return ward;
    }

    public void setWard(String ward) {
        this.ward = ward;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantityNeeded() {
        return quantityNeeded;
    }

    public void setQuantityNeeded(int quantityNeeded) {
        this.quantityNeeded = quantityNeeded;
    }

    public int getQuantityPledged() {
        return quantityPledged;
    }

    public void setQuantityPledged(int quantityPledged) {
        this.quantityPledged = quantityPledged;
    }

    public int getQuantityDelivered() {
        return quantityDelivered;
    }

    public void setQuantityDelivered(int quantityDelivered) {
        this.quantityDelivered = quantityDelivered;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Urgency getUrgency() {
        return urgency;
    }

    public void setUrgency(Urgency urgency) {
        this.urgency = urgency;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public NeedStatus getStatus() {
        return status;
    }

    public void setStatus(NeedStatus status) {
        this.status = status;
    }

    public boolean isDuplicateWarning() {
        return duplicateWarning;
    }

    public void setDuplicateWarning(boolean duplicateWarning) {
        this.duplicateWarning = duplicateWarning;
    }

    public String getDuplicateNotice() {
        return duplicateNotice;
    }

    public void setDuplicateNotice(String duplicateNotice) {
        this.duplicateNotice = duplicateNotice;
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
}
