package com.parking.vehicle;
//inheritance and method overriding
public class Bike extends Vehicle {

    public Bike(String vehicleNumber, String ownerName) {
        super(vehicleNumber, ownerName);
    }

    @Override
    public int calculateFee(int hours) {
        return hours * 20;
    }
}