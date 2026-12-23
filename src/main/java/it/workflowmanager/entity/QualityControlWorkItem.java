package it.workflowmanager.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "quality_control_work_items")
public class QualityControlWorkItem extends WorkItem {

    private String inspectionResult;
    private String inspectorName;
    private String notes;

    public QualityControlWorkItem() {
        super();
    }

    public QualityControlWorkItem(
            String description,
            String treatmentType,
            String status,
            LocalDate startDate,
            LocalDate completionDate,
            BigDecimal cost,
            String inspectionResult,
            String inspectorName,
            String notes) {

        super(description, treatmentType, status,
                startDate, completionDate, cost);

        this.inspectionResult = inspectionResult;
        this.inspectorName = inspectorName;
        this.notes = notes;
    }

    public String getInspectionResult() {
        return inspectionResult;
    }

    public void setInspectionResult(String inspectionResult) {
        this.inspectionResult = inspectionResult;
    }

    public String getInspectorName() {
        return inspectorName;
    }

    public void setInspectorName(String inspectorName) {
        this.inspectorName = inspectorName;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}