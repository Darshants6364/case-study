package com.airlinems.model;

import java.time.LocalDateTime;

public class FlightSchedule {
    private Integer flightScheduleId;  // PK, auto-increment
    private Integer flightId;          // FK -> Flight.FlightID
    private LocalDateTime dateOfTravel;
    private LocalDateTime arrivalDate; // NEW
    private Boolean cancelStatus;      // false = active, true = cancelled

    public Integer getFlightScheduleId() { return flightScheduleId; }
    public void setFlightScheduleId(Integer flightScheduleId) { this.flightScheduleId = flightScheduleId; }

    public Integer getFlightId() { return flightId; }
    public void setFlightId(Integer flightId) { this.flightId = flightId; }

    public LocalDateTime getDateOfTravel() { return dateOfTravel; }
    public void setDateOfTravel(LocalDateTime dateOfTravel) { this.dateOfTravel = dateOfTravel; }

    public LocalDateTime getArrivalDate() { return arrivalDate; }
    public void setArrivalDate(LocalDateTime arrivalDate) { this.arrivalDate = arrivalDate; }

    public Boolean getCancelStatus() { return cancelStatus; }
    public void setCancelStatus(Boolean cancelStatus) { this.cancelStatus = cancelStatus; }
}
