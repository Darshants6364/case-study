package com.airlinems.model;

public class Flight {
    private Integer flightId;
    private String  flightName;
    private String  carrierId;
    private String  origin;
    private String  destination;
    private Double  price;
    private Integer economySeats;
    private Integer businessSeats;
    private Integer executiveSeats;

    public Integer getFlightId() { return flightId; }
    public void setFlightId(Integer flightId) { this.flightId = flightId; }

    public String getFlightName() { return flightName; }
    public void setFlightName(String flightName) { this.flightName = flightName; }

    public String getCarrierId() { return carrierId; }
    public void setCarrierId(String carrierId) { this.carrierId = carrierId; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public Integer getEconomySeats() { return economySeats; }
    public void setEconomySeats(Integer economySeats) { this.economySeats = economySeats; }

    public Integer getBusinessSeats() { return businessSeats; }
    public void setBusinessSeats(Integer businessSeats) { this.businessSeats = businessSeats; }

    public Integer getExecutiveSeats() { return executiveSeats; }
    public void setExecutiveSeats(Integer executiveSeats) { this.executiveSeats = executiveSeats; }
}
