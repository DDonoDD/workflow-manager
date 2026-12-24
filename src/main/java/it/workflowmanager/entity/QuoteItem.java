
package it.workflowmanager.entity;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.FetchType;

@Entity
@Table(name = "quote_items")
public class QuoteItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String description;
    private String metalSymbol;
    private BigDecimal quantityInGrams;
    private BigDecimal purityPercentage;
    private BigDecimal lossPercentage;
    private BigDecimal appliedPricePerGram;

    private BigDecimal materialSurchargePercentage = BigDecimal.ZERO;

    private Instant priceTimestamp;

    private BigDecimal materialCost = BigDecimal.ZERO;
    private BigDecimal laborCost = BigDecimal.ZERO;
    private BigDecimal energyCost = BigDecimal.ZERO;
    private BigDecimal additionalCosts = BigDecimal.ZERO;
    private BigDecimal totalCost = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quote_id")
    private Quote quote;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_id")
    private Material material;

    public QuoteItem() {
    }

    public Long getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getMetalSymbol() {
        return metalSymbol;
    }

    public void setMetalSymbol(String metalSymbol) {
        this.metalSymbol = metalSymbol;
    }

    public BigDecimal getQuantityInGrams() {
        return quantityInGrams;
    }

    public void setQuantityInGrams(BigDecimal quantityInGrams) {
        this.quantityInGrams = quantityInGrams;
    }

    public BigDecimal getPurityPercentage() {
        return purityPercentage;
    }

    public void setPurityPercentage(BigDecimal purityPercentage) {
        this.purityPercentage = purityPercentage;
    }

    public BigDecimal getLossPercentage() {
        return lossPercentage;
    }

    public void setLossPercentage(BigDecimal lossPercentage) {
        this.lossPercentage = lossPercentage;
    }

    public BigDecimal getAppliedPricePerGram() {
        return appliedPricePerGram;
    }

    public void setAppliedPricePerGram(BigDecimal appliedPricePerGram) {
        this.appliedPricePerGram = appliedPricePerGram;
    }

    public BigDecimal getMaterialSurchargePercentage() {
        return materialSurchargePercentage;
    }

    public void setMaterialSurchargePercentage(BigDecimal materialSurchargePercentage) {
        this.materialSurchargePercentage = materialSurchargePercentage;
    }

    public Instant getPriceTimestamp() {
        return priceTimestamp;
    }

    public void setPriceTimestamp(Instant priceTimestamp) {
        this.priceTimestamp = priceTimestamp;
    }

    public BigDecimal getMaterialCost() {
        return materialCost;
    }

    public void setMaterialCost(BigDecimal materialCost) {
        this.materialCost = materialCost;
    }

    public BigDecimal getLaborCost() {
        return laborCost;
    }

    public void setLaborCost(BigDecimal laborCost) {
        this.laborCost = laborCost;
    }

    public BigDecimal getEnergyCost() {
        return energyCost;
    }

    public void setEnergyCost(BigDecimal energyCost) {
        this.energyCost = energyCost;
    }

    public BigDecimal getAdditionalCosts() {
        return additionalCosts;
    }

    public void setAdditionalCosts(BigDecimal additionalCosts) {
        this.additionalCosts = additionalCosts;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public Quote getQuote() {
        return quote;
    }

    public void setQuote(Quote quote) {
        this.quote = quote;
    }

    public Material getMaterial() {
        return material;
    }

    public void setMaterial(Material material) {
        this.material = material;
    }
}
