package com.incidentintel.incident_platform.exception;


public class IncidentNotFoundException extends RuntimeException{
    public IncidentNotFoundException(String message){
        super(message);
    }
}
