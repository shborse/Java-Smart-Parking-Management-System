package com.parking.interfaces;
//interface
import com.parking.vehicle.Vehicle;

public interface Parkable {
    void parkVehicle(Vehicle v) throws Exception;
    void removeVehicle(String vehicleNumber) throws Exception;
}