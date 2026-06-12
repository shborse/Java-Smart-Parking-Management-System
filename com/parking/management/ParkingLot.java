package com.parking.management;

import java.util.*;
import com.parking.vehicle.Vehicle;
import com.parking.interfaces.Parkable;
import com.parking.exceptions.*;
//implements interface, exception handling, generics
public class ParkingLot<T extends Vehicle> implements Parkable {
    private List<ParkingSlot> slots;
    public ParkingLot(int size) {
        slots = new ArrayList<>();
        for (int i = 1; i <= size; i++) {
            slots.add(new ParkingSlot(i));
        }
    }
    @Override
    public void parkVehicle(Vehicle v) throws ParkingFullException {
        for (ParkingSlot slot : slots) {
            if (!slot.isOccupied()) {
                slot.park(v);
                System.out.println("\nVehicle Parked Successfully!");
                System.out.println("Slot: " + slot.getSlotNumber());
                System.out.println("Type: " + v.getClass().getSimpleName());
                System.out.println("Vehicle: " + v.getVehicleNumber());
                System.out.println("Owner: " + v.getOwnerName());
                return;
            }
        }
        throw new ParkingFullException("Parking is Full!");
    }
    @Override
    public void removeVehicle(String vehicleNumber) throws VehicleNotFoundException {
        for (ParkingSlot slot : slots) {
            if (slot.isOccupied() &&
                slot.getVehicle().getVehicleNumber().equalsIgnoreCase(vehicleNumber)) {
                Vehicle v = slot.getVehicle();
                int hours = 2;
                Ticket t = new Ticket(v, hours);
                System.out.println("\nVehicle Found!");
                System.out.println("Type: " + v.getClass().getSimpleName());
                System.out.println("Number: " + v.getVehicleNumber());
                System.out.println("Owner: " + v.getOwnerName());
                System.out.println("Parking Fee: Rs. " + t.generateFee());
                slot.remove();
                System.out.println("Vehicle Removed. Slot Freed.");
                return;
            }
        }
        throw new VehicleNotFoundException("Vehicle Not Found!");
    }
    public void showAvailableSlots() {
        int free = 0;
        System.out.print("Free Slot Numbers: ");
        //iterator
        for (ParkingSlot slot : slots) {
            if (!slot.isOccupied()) {
                System.out.print(slot.getSlotNumber() + " ");
                free++;
            }
        }
        System.out.println();
        if (free == 0) {
            System.out.println("Parking Full!");
        } else {
            System.out.println("Available Slots: " + free);
        }
    }
    // Display all vehicles
    public void displayAllVehicles() {
        boolean found = false;
        System.out.println("\nParked Vehicles:");
        for (ParkingSlot slot : slots) {
            if (slot.isOccupied()) {
                Vehicle v = slot.getVehicle();

                System.out.println(
                    "Slot " + slot.getSlotNumber() +
                    " -> " + v.getClass().getSimpleName() + " | " +
                    v.getVehicleNumber() +
                    " | Owner: " + v.getOwnerName()
                );
                found = true;
            }
        }
        if (!found) {
            System.out.println("No vehicles parked.");
        }
    }
    // Search feature
    public void searchVehicle(String vehicleNumber) throws VehicleNotFoundException {
        for (ParkingSlot slot : slots) {
            if (slot.isOccupied() &&
                slot.getVehicle().getVehicleNumber().equalsIgnoreCase(vehicleNumber)) {
                Vehicle v = slot.getVehicle();
                System.out.println("\nVehicle Found!");
                System.out.println("Slot: " + slot.getSlotNumber());
                System.out.println("Type: " + v.getClass().getSimpleName());
                System.out.println("Number: " + v.getVehicleNumber());
                System.out.println("Owner: " + v.getOwnerName());

                return;
            }
        }
        throw new VehicleNotFoundException("Vehicle not found!");
    }
    public List<ParkingSlot> getSlots() {
        return slots;
    }
}