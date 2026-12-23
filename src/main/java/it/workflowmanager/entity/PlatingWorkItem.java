package it.workflowmanager.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;


@Entity
@Table(name = "plating_work_items")
public class PlatingWorkItem extends WorkItem {

    private String metalType;

    private BigDecimal thickness;

    public PlatingWorkItem() {
        super();
    }

    public PlatingWorkItem(String description, String treatmentType,
            String status, LocalDate startDate,
            LocalDate completionDate, BigDecimal cost,
            String metalType, BigDecimal thickness) {

        super(description, treatmentType, status,
                startDate, completionDate, cost);

        this.metalType = metalType;
        this.thickness = thickness;
    }

    public String getMetalType() {
        return metalType;
    }

    public void setMetalType(String metalType) {
        this.metalType = metalType;
    }

    public BigDecimal getThickness() {
        return thickness;
    }

    public void setThickness(BigDecimal thickness) {
        this.thickness = thickness;
    }
}