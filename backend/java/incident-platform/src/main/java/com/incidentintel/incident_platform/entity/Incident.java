package com.incidentintel.incident_platform.entity;

import com.incidentintel.incident_platform.enums.IncidentSeverity;
import com.incidentintel.incident_platform.enums.IncidentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import org.hibernate.annotations.UuidGenerator;


import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name="incidents")
public class Incident {

    @Id 
    @UuidGenerator
    private UUID id;

    @Column(nullable = false,length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 100)
    private String serviceName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 20)
    private IncidentSeverity severity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length=20)
    private IncidentStatus status = IncidentStatus.OPEN;

    @Column(nullable = false,insertable = false,updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    private Instant resolvedAt;

    @PrePersist
    protected void onCreate(){
        if(updatedAt == null){
            updatedAt=Instant.now();
        }
    }

    @PreUpdate
    protected void onUpdate(){
        updatedAt=Instant.now();
    }

    public Incident(){} // lets Hibernate access the entity

    // getters and setters
    public UUID getId(){
        return id;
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

    public IncidentStatus getStatus(){
        return status;
    }

    public void statusTranstionTo(IncidentStatus newStatus){
        boolean isValidTransition = switch(this.status){
            case OPEN -> newStatus == IncidentStatus.INVESTIGATING;
            case INVESTIGATING -> newStatus == IncidentStatus.MITIGATING;
            case MITIGATING -> newStatus == IncidentStatus.RESOLVED;
            case RESOLVED -> newStatus == IncidentStatus.CLOSED;
            case CLOSED -> false;
        };

        if(!isValidTransition){
            throw new IllegalStateException(
                "Invalid Incident Status Transition from" + this.status + "to" + this.status
            );
        }
        this.status=newStatus;

        if ( newStatus == IncidentStatus.RESOLVED){
            this.resolvedAt=Instant.now();
        }
    }

    // reopening incidents function
    public void reOpen(){
        if ( this.status != IncidentStatus.RESOLVED && this.status != IncidentStatus.CLOSED){
            throw new IllegalStateException(
                "Only Resolved or closed States can be reopened"
            );
        }

        this.status= IncidentStatus.INVESTIGATING;
        this.resolvedAt=null;
    }


    public Instant getCreatedAt(){
        return createdAt;
    }

    public Instant getUpdatedAt(){
        return updatedAt;
    }

    public Instant getResolvedAt(){
        return resolvedAt;
    }

    public void setResolvedAt(Instant resolvedAt){
        this.resolvedAt=resolvedAt;
    }
}
