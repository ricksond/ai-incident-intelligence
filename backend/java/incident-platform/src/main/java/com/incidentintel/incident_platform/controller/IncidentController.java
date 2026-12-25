package com.incidentintel.incident_platform.controller;

import com.incidentintel.incident_platform.service.IncidentService;
import com.incidentintel.incident_platform.dto.CreateIncidentRequest;
import com.incidentintel.incident_platform.entity.Incident;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;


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
}
