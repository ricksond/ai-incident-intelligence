
package com.incidentintel.incident_platform.controller;

import com.incidentintel.incident_platform.entity.Incident;
import com.incidentintel.incident_platform.enums.IncidentSeverity;
import com.incidentintel.incident_platform.enums.IncidentStatus;
import com.incidentintel.incident_platform.exception.GlobalExceptionHandler;
import com.incidentintel.incident_platform.exception.IncidentNotFoundException;
import com.incidentintel.incident_platform.service.IncidentService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(IncidentController.class)
@Import(GlobalExceptionHandler.class)
class IncidentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IncidentService incidentService;

    @Test
    void shouldCreateIncidentAndReturn201() throws Exception {

        Incident incident = new Incident();
        incident.setTitle("Database outage");
        incident.setServiceName("payment-service");
        incident.setSeverity(IncidentSeverity.HIGH);
        incident.setStatus(IncidentStatus.OPEN);

        when(incidentService.createIncident(any()))
                .thenReturn(incident);

        mockMvc.perform(post("/api/incidents")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "title": "Database outage",
                        "description": "Database connections failing",
                        "serviceName": "payment-service",
                        "severity": "HIGH"
                    }
                    """))
                .andExpect(status().isCreated());
    }

    @Test
    void shouldReturn404WhenIncidentDoesNotExist() throws Exception {

        UUID incidentId = UUID.randomUUID();

        when(incidentService.getIncidentById(incidentId))
                .thenThrow(new IncidentNotFoundException(
                        "Incident not found with ID: " + incidentId
                ));

        mockMvc.perform(get("/api/incidents/" + incidentId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void shouldReturn400WhenRequiredFieldsAreMissing() throws Exception {

        mockMvc.perform(post("/api/incidents")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "description": "Database connections failing"
                    }
                    """))
                .andExpect(status().isBadRequest());
    }
}

