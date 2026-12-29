package com.incidentintel.incident_platform.entity;

import com.incidentintel.incident_platform.enums.IncidentSeverity;
import com.incidentintel.incident_platform.enums.IncidentStatus;

import org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
class IncidentTest {

    private Incident createIncident(){
        Incident incident= new Incident();

        incident.setTitle("Database Outage");
        incident.setDescription("Database connections failing repadily");
        incident.setServiceName("payment-service");
        incident.setSeverity(IncidentSeverity.HIGH);

        return incident;
    }

    @Test
    public void incidentShouldStartOpenStatus(){
        Incident incident= createIncident();

        assertEquals(IncidentStatus.OPEN, incident.getStatus());
    }

    // Should allow valid state transitions
    @Test
    public void shouldAllowValidStateTransition(){
        Incident incident = createIncident();

        incident.statusTranstionTo(IncidentStatus.INVESTIGATING);

        assertEquals(IncidentStatus.INVESTIGATING, incident.getStatus());
    }

    //should reject invalid state transitions
    public void shouldRejectInvalidStateTransitions(){
        Incident incident = createIncident();

        assertThrows(IllegalStateException.class, ()-> incident.statusTranstionTo(IncidentStatus.CLOSED));

        assertEquals(IncidentStatus.OPEN, incident.getStatus());
    }

    // should set resolved at when Incident is resolved
    @Test
    public void setResolvedAtWhenIncidentResolved(){
        Incident incident = createIncident();

        incident.statusTranstionTo(IncidentStatus.INVESTIGATING);
        incident.statusTranstionTo(IncidentStatus.MITIGATING);
        incident.statusTranstionTo(IncidentStatus.RESOLVED);

        assertEquals(IncidentStatus.RESOLVED, incident.getStatus());
        assertNotNull(incident.getResolvedAt());
    }

    // should reopen resolved incident
    @Test
    public void shouldReopenResolvedIncident(){
        Incident incident = createIncident();

        incident.statusTranstionTo(IncidentStatus.INVESTIGATING);
        incident.statusTranstionTo(IncidentStatus.MITIGATING);
        incident.statusTranstionTo(IncidentStatus.RESOLVED);

        incident.reOpen();

        assertEquals(IncidentStatus.INVESTIGATING, incident.getStatus());
        assertNull(incident.getResolvedAt());
    }

    // should reject reopening an open incident
    @Test
    public void shouldRejectReopeningOpenIncident(){
        Incident incident = createIncident();

        assertThrows(IllegalStateException.class, incident::reOpen);

        assertEquals(IncidentStatus.OPEN, incident.getStatus());
    }
}
