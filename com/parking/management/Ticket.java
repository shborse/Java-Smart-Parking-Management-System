package com.parking.management;

import com.parking.vehicle.Vehicle;

public class Ticket {
    private Vehicle vehicle;
    private int hours;

    public Ticket(Vehicle vehicle, int hours) {
        this.vehicle = vehicle;
        this.hours = hours;
    }

    public int generateFee() {
        return vehicle.calculateFee(hours);
    }
}