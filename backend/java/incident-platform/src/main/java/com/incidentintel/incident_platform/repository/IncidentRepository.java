package com.incidentintel.incident_platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.incidentintel.incident_platform.entity.Incident;
import java.util.UUID;

public interface IncidentRepository extends JpaRepository<Incident,UUID>{

}
