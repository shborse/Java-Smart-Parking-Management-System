package com.parking.vehicle;

public class Truck extends Vehicle {

    public Truck(String vehicleNumber, String ownerName) {
        super(vehicleNumber, ownerName);
    }

    @Override
    public int calculateFee(int hours) {
        return hours * 100;
    }
}