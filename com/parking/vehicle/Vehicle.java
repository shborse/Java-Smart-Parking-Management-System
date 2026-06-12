package com.parking.vehicle;

public class Vehicle {
    private String vehicleNumber;
    private String ownerName;

    public Vehicle(String vehicleNumber, String ownerName) {
        this.vehicleNumber = vehicleNumber;
        this.ownerName = ownerName;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void displayVehicle() {
        System.out.println(vehicleNumber + " - " + ownerName);
    }

    // Polymorphism
    public int calculateFee(int hours) {
        return hours * 10;
    }
}