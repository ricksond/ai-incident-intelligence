package com.incidentintel.incident_platform.dto;

import java.time.Instant;

public class ApiErrorResponse {

      private int status;
      private String error;
      private String message;
      private String path;
      private Instant timestamp;

    public ApiErrorResponse(
        int status,
        String error,
        String message,
        String path,
        Instant timestamp
    ){
        this.status=status;
        this.error=error;
        this.message=message;
        this.path=path;
        this.timestamp=timestamp;
    }

    public int getStatus(){
        return status;
    }

    public String getError(){
        return error;
    }

    public String getMessage(){
        return message;
    }

    public String getPath(){
        return path;
    }

    public Instant getTimestamp(){
        return timestamp;
    }
}
