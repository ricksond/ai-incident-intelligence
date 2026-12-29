package com.incidentintel.incident_platform.service;

import com.incidentintel.incident_platform.dto.CreateIncidentRequest;
import com.incidentintel.incident_platform.entity.Incident;
import com.incidentintel.incident_platform.enums.IncidentSeverity;
import com.incidentintel.incident_platform.enums.IncidentStatus;
import com.incidentintel.incident_platform.repository.IncidentRepository;
import com.incidentintel.incident_platform.exception.IncidentNotFoundException;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {
    @Mock
    private IncidentRepository incidentRepository;

    @InjectMocks
    private IncidentService incidentService;

    @Test
    void shouldCreateIncidentSuccessfully() {

        CreateIncidentRequest request = new CreateIncidentRequest();
        request.setTitle("Database outage");
        request.setDescription("Database connections failing rapidly");
        request.setServiceName("payment-service");
        request.setSeverity(IncidentSeverity.HIGH);

        when(incidentRepository.save(any(Incident.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Incident result = incidentService.createIncident(request);

        assertNotNull(result);
        assertEquals("Database outage", result.getTitle());
        assertEquals("payment-service", result.getServiceName());
        assertEquals(IncidentSeverity.HIGH, result.getSeverity());
        assertEquals(IncidentStatus.OPEN, result.getStatus());

        verify(incidentRepository, times(1)).save(any(Incident.class));

    }

    @Test
    void shouldReturnIncidentWhenIdExists() {

        UUID incidentId = UUID.randomUUID();

        Incident incident = new Incident();
        incident.setTitle("Database outage");
        incident.setDescription("Database connections failling rapidly");
        incident.setServiceName("payment-service");
        incident.setSeverity(IncidentSeverity.HIGH);

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(incident));

        Incident result = incidentService.getIncidentById(incidentId);

        assertNotNull(result);
        assertEquals("Database outage", result.getTitle());

        verify(incidentRepository, times(1)).findById(incidentId);
    }

    @Test
    void shouldThrowExceptionWhenIncidentDoesNotExist() {
        UUID incidentId = UUID.randomUUID();

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.empty());

        assertThrows(IncidentNotFoundException.class, () -> incidentService.getIncidentById(incidentId));

        verify(incidentRepository, times(1)).findById(incidentId);
    }

    @Test
    void shouldTransitionIncidentStatusSuccessfully() {
        UUID incidentId = UUID.randomUUID();

        Incident incident = new Incident();
        incident.setTitle("Database Outage");
        incident.setDescription("Database connection failing rapidly");
        incident.setServiceName("payment-service");
        incident.setSeverity(IncidentSeverity.HIGH);

        when(incidentRepository.findById(incidentId)).thenReturn(Optional.of(incident));

        when(incidentRepository.save(any(Incident.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Incident result = incidentService.transitionIncidentStatus(incidentId, IncidentStatus.INVESTIGATING);

        assertEquals(IncidentStatus.INVESTIGATING, result.getStatus());

        verify(incidentRepository).save(incident);
    }

    @Test
    void shouldRejectInvalidTransitionThroughService() {

        UUID incidentId = UUID.randomUUID();

        Incident incident = new Incident();
        incident.setTitle("Database outage");
        incident.setServiceName("payment-service");
        incident.setSeverity(IncidentSeverity.HIGH);

        when(incidentRepository.findById(incidentId))
                .thenReturn(Optional.of(incident));

        assertThrows(
                IllegalStateException.class,
                () -> incidentService.transitionIncidentStatus(
                        incidentId,
                        IncidentStatus.CLOSED));

        verify(incidentRepository, never()).save(any(Incident.class));
    }

    @Test
    void shouldReopenIncidentSuccessfully() {

        UUID incidentId = UUID.randomUUID();

        Incident incident = new Incident();
        incident.setTitle("Database outage");
        incident.setServiceName("payment-service");
        incident.setSeverity(IncidentSeverity.HIGH);

        incident.statusTranstionTo(IncidentStatus.INVESTIGATING);
        incident.statusTranstionTo(IncidentStatus.MITIGATING);
        incident.statusTranstionTo(IncidentStatus.RESOLVED);

        when(incidentRepository.findById(incidentId))
                .thenReturn(Optional.of(incident));

        when(incidentRepository.save(any(Incident.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Incident result = incidentService.reopenIncident(incidentId);

        assertEquals(IncidentStatus.INVESTIGATING, result.getStatus());
        assertNull(result.getResolvedAt());

        verify(incidentRepository).save(incident);
    }
}
