package com.pasheachi.form;

import com.pasheachi.model.Urgency;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class NeedForm {

    @NotBlank(message = "Ward is required")
    @Size(max = 60, message = "Ward must be at most 60 characters")
    private String ward;

    @NotBlank(message = "Item name is required")
    @Size(max = 140, message = "Item name must be at most 140 characters")
    private String itemName;

    @NotBlank(message = "Category is required")
    @Size(max = 80, message = "Category must be at most 80 characters")
    private String category;

    @NotNull(message = "Quantity needed is required")
    @Min(value = 1, message = "Quantity needed must be at least 1")
    private Integer quantityNeeded;

    @NotBlank(message = "Unit is required")
    @Size(max = 40, message = "Unit must be at most 40 characters")
    private String unit = "units";

    @NotNull(message = "Urgency is required")
    private Urgency urgency = Urgency.HIGH;

    @NotNull(message = "Deadline is required")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate deadline;

    @Size(max = 500, message = "Description must be at most 500 characters")
    private String description;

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

    public Integer getQuantityNeeded() {
        return quantityNeeded;
    }

    public void setQuantityNeeded(Integer quantityNeeded) {
        this.quantityNeeded = quantityNeeded;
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
}
