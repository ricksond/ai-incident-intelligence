package com.incidentintel.incident_platform.dto;

import com.incidentintel.incident_platform.enums.IncidentStatus;

import jakarta.validation.constraints.NotNull;


public class UpdateIncidentStatus {

    @NotNull
    private IncidentStatus status;

    public UpdateIncidentStatus(){      
    }

    public IncidentStatus getStatus(){
        return status;
    }

    public void setStatus(IncidentStatus status){
        this.status = status;
    }
}
