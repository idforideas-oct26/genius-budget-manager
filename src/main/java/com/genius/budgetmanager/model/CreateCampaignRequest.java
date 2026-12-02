package com.genius.budgetmanager.model;

import jakarta.validation.constraints.Positive;
import io.swagger.v3.oas.annotations.media.Schema;

public class CreateCampaignRequest {

    @Schema(description = "Nombre de la campaña", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
    private String name;

    @Schema(description = "Cliente de la campaña", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
    private String client;

    @Schema(description = "Tipo de campaña", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)
    private String type;

    @Positive
    @Schema(description = "Presupuesto. Si se informa, debe ser positivo", example = "50000", requiredMode = Schema.RequiredMode.NOT_REQUIRED, nullable = true)

    private Double budget;

    private String currency;
    private String startDate;
    private String endDate;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getClient() {
        return client;
    }

    public void setClient(String client) {
        this.client = client;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Double getBudget() {
        return budget;
    }

    public void setBudget(Double budget) {
        this.budget = budget;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }
}