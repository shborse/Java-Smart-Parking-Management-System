package com.parking.vehicle;

public class Car extends Vehicle {

    public Car(String vehicleNumber, String ownerName) {
        super(vehicleNumber, ownerName);
    }

    @Override
    public int calculateFee(int hours) {
        return hours * 50;
    }
}