package com.incidentintel.incident_platform.service;

import org.springframework.stereotype.Service;
import com.incidentintel.incident_platform.entity.Incident;
import com.incidentintel.incident_platform.enums.IncidentStatus;
import com.incidentintel.incident_platform.exception.IncidentNotFoundException;
import com.incidentintel.incident_platform.repository.IncidentRepository;

import jakarta.transaction.Transactional;

import com.incidentintel.incident_platform.dto.CreateIncidentRequest;

import java.util.List;
import java.util.UUID;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;

    public IncidentService(IncidentRepository incidentRepository){
        this.incidentRepository=incidentRepository;
    }

    // get list of incidents
    public List<Incident> getAllIncidents(){
        return incidentRepository.findAll();
    }

    public Incident getIncidentById(UUID id){
        return incidentRepository.findById(id).orElseThrow(() -> new IncidentNotFoundException("Incident Not Found With ID: " +id));
    }

    // change existing incidentStatus
    @Transactional
    public Incident transitionIncidentStatus(UUID id, IncidentStatus newStatus){
        Incident incident = getIncidentById(id);

        incident.statusTranstionTo(newStatus);

        return incidentRepository.save(incident);
    }

    // reopen an incident
    @Transactional
    public Incident reopenIncident(UUID id){
        Incident incident = getIncidentById(id);

        incident.reOpen();

        return incidentRepository.save(incident);
    }
    @Transactional
    public Incident createIncident(CreateIncidentRequest request){
        Incident incident=new Incident();

        incident.setTitle(request.getTitle());
        incident.setDescription(request.getDescription());
        incident.setServiceName(request.getServiceName());
        incident.setSeverity(request.getSeverity());

        return incidentRepository.save(incident);
    }
}
