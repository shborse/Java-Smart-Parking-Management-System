package com.parking.management;
//multithreading
public class SlotMonitor extends Thread {

    ParkingLot<?> lot;

    public SlotMonitor(ParkingLot<?> lot) {
        this.lot = lot;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < 3; i++) {  // runs only 3 times
                Thread.sleep(10000); // 10 seconds
                System.out.println("\n[Auto Slot Update]");
                lot.showAvailableSlots();
            }
        } catch (InterruptedException e) {
            System.out.println("Monitor stopped.");
        }
    }
}