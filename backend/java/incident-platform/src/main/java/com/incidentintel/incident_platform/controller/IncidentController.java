package com.incidentintel.incident_platform.controller;

import com.incidentintel.incident_platform.service.IncidentService;
import com.incidentintel.incident_platform.dto.CreateIncidentRequest;
import com.incidentintel.incident_platform.dto.UpdateIncidentStatus;
import com.incidentintel.incident_platform.entity.Incident;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController
@RequestMapping("api/incidents")
public class IncidentController {
    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService){
        this.incidentService=incidentService;
    }

    @GetMapping
    public List<Incident> getAllIncidents(){
        return incidentService.getAllIncidents();
    }

    @GetMapping("/{id}")
    public Incident getIncidentByID(@PathVariable UUID id){
        return incidentService.getIncidentById(id);
    }
    
    @PostMapping
    public ResponseEntity<Incident> createIncident(@Valid @RequestBody CreateIncidentRequest request){
        Incident createIncident = incidentService.createIncident(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(createIncident);
    }

    // update a status
    @PatchMapping("/{id}/status")
    public ResponseEntity<Incident> updateIncidentStatus(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateIncidentStatus request
    ){

        Incident updatedIncident = incidentService.transitionIncidentStatus(id, request.getStatus());

        return ResponseEntity.ok(updatedIncident);
    }

    // Post mapping to reopen an incident
    @PostMapping("/{id}/reopen")
    public ResponseEntity<Incident> reOpenIncident( @PathVariable UUID id){
        Incident reOpenIncident= incidentService.reopenIncident(id);

        return ResponseEntity.ok(reOpenIncident);
    }
    
}
