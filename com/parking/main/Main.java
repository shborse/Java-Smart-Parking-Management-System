package com.parking.main;

import java.util.Scanner;
import com.parking.vehicle.*;
import com.parking.management.*;
import com.parking.exceptions.*;

public class Main {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        ParkingLot<Vehicle> lot = new ParkingLot<>(5);

        while (true) {
            System.out.println("\n===== SMART PARKING SYSTEM =====");
            System.out.println("1. Park Vehicle");
            System.out.println("2. Remove Vehicle");
            System.out.println("3. Show Available Slots");
            System.out.println("4. Show All Parked Vehicles");
            System.out.println("5. Search Vehicle");
            System.out.println("6. Exit");

            System.out.print("Enter choice: ");
            int choice;

            try {
                choice = sc.nextInt();
                sc.nextLine();
            } catch (Exception e) {
                System.out.println("Invalid input!");
                sc.nextLine();
                continue;
            }

            try {
                switch (choice) {

                    case 1:
                        Vehicle v = null;

                        while (true) {
                            System.out.print("Enter type (Car/Bike/Truck): ");
                            String type = sc.nextLine().trim();

                            if (!(type.equalsIgnoreCase("Car") ||
                                    type.equalsIgnoreCase("Bike") ||
                                    type.equalsIgnoreCase("Truck"))) {
                                System.out.println("Invalid type! Try again.");
                                continue;
                            }

                            String num;
                            while (true) {
                                System.out.print("Enter vehicle number: ");
                                num = sc.nextLine().trim();
                                if (num.isEmpty()) {
                                    System.out.println("Cannot be empty!");
                                } else break;
                            }

                            String name;
                            while (true) {
                                System.out.print("Enter owner name: ");
                                name = sc.nextLine().trim();
                                if (name.isEmpty()) {
                                    System.out.println("Cannot be empty!");
                                } else break;
                            }

                            if (type.equalsIgnoreCase("Car")) 
                                v = new Car(num, name);
                            else if (type.equalsIgnoreCase("Bike"))
                                v = new Bike(num, name);
                            else 
                                v = new Truck(num, name);

                            break;
                        }

                        lot.parkVehicle(v);
                        break;

                    case 2:
                        System.out.print("Enter vehicle number: ");
                        String removeNum = sc.nextLine().trim();

                        if (removeNum.isEmpty()) {
                            System.out.println("Cannot be empty!");
                            break;
                        }

                        lot.removeVehicle(removeNum);
                        break;

                    case 3:
                        lot.showAvailableSlots();
                        break;

                    case 4:
                        lot.displayAllVehicles();
                        break;

                    case 5:
                        System.out.print("Enter vehicle number to search: ");
                        String searchNum = sc.nextLine().trim();

                        if (searchNum.isEmpty()) {
                            System.out.println("Cannot be empty!");
                            break;
                        }

                        lot.searchVehicle(searchNum);
                        break;

                    case 6:
                        System.out.println("Thank you!");
                        sc.close();
                        return;

                    default:
                        System.out.println("Invalid choice!");
                }

            } catch (ParkingFullException | VehicleNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}