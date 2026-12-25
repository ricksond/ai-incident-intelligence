package com.incidentintel.incident_platform.dto;

import com.incidentintel.incident_platform.enums.IncidentSeverity;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;


public class CreateIncidentRequest {

    @NotBlank
    @Size(max=200)
    private String title;

    private String description;

    @NotBlank
    @Size(max = 100)
    private String serviceName;

    @NotNull
    private IncidentSeverity severity;

    public CreateIncidentRequest(){
    }

    public String getTitle(){
        return title;
    }

    public void setTitle(String title){
        this.title=title;
    }

    public String getDescription(){
        return description;
    }

    public void setDescription(String description){
        this.description=description;
    }

    public String getServiceName(){
        return serviceName;
    }

    public void setServiceName(String serviceName){
        this.serviceName=serviceName;
    }

    public IncidentSeverity getSeverity(){
        return severity;
    }

    public void setSeverity(IncidentSeverity severity){
        this.severity=severity;
    }

}
