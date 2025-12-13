package com.abhay.demo.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "rides")
public class Ride {

    @Id
    private String id;

    private String userId;
    private String driverId;
    private String pickupLocation;
    private String dropLocation;
    private String status; // REQUESTED / ACCEPTED / COMPLETED
    private Date createdAt;

    // NEW FIELDS for the second assignment
    private String passengerUsername;
    private String driverUsername;
    private Double fare;        // total fare for the ride
    private Double distanceKm;

    // getters & setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getDriverId() { return driverId; }
    public void setDriverId(String driverId) { this.driverId = driverId; }

    public String getPickupLocation() { return pickupLocation; }
    public void setPickupLocation(String pickupLocation) { this.pickupLocation = pickupLocation; }

    public String getDropLocation() { return dropLocation; }
    public void setDropLocation(String dropLocation) { this.dropLocation = dropLocation; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public String getPassengerUsername() {return passengerUsername;}

    public void setPassengerUsername(String passengerUsername) {this.passengerUsername = passengerUsername;}

    public String getDriverUsername() {return driverUsername;}
    public void setDriverUsername(String driverUsername) {this.driverUsername = driverUsername;}

    public Double getFare() {return fare;}

    public void setFare(Double fare) {this.fare = fare;}

    public Double getDistanceKm() {return distanceKm;}

    public void setDistanceKm(Double distanceKm) {this.distanceKm = distanceKm;}


}
