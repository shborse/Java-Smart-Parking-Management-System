package com.parking.main;

import com.parking.management.*;
import com.parking.vehicle.*;
import com.parking.exceptions.*;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

public class ParkingServer {

    private static final ParkingLot<Vehicle> lot = new ParkingLot<>(5);
    //frontend contents
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(9090), 0);

        server.createContext("/", ParkingServer::handleRoot);
        server.createContext("/style.css",
                exchange -> serveStaticFile(exchange,
                        "SmartParkingSystemFrontend/style.css", "text/css"));
        server.createContext("/script.js",
                exchange -> serveStaticFile(exchange,
                        "SmartParkingSystemFrontend/script.js", "application/javascript"));
        //backend api
        server.createContext("/park", ParkingServer::handlePark);
        server.createContext("/remove", ParkingServer::handleRemove);
        server.createContext("/available", ParkingServer::handleAvailable);
        server.createContext("/vehicles", ParkingServer::handleVehicles);

        server.setExecutor(null);
        server.start();

        System.out.println("🚀 Server started at http://localhost:9090/");
    }

    //frontend handler
    private static void handleRoot(HttpExchange exchange) throws IOException {
        if (handleOptions(exchange)) return;

        if (!"/".equals(exchange.getRequestURI().getPath())) {
            sendResponse(exchange, "404 Not Found", 404);
            return;
        }

        serveStaticFile(exchange,
                "SmartParkingSystemFrontend/index.html", "text/html");
    }

    //CORS support
    private static void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
    }

    private static boolean handleOptions(HttpExchange exchange) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            addCorsHeaders(exchange);
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return true;
        }
        return false;
    }

    private static void sendResponse(HttpExchange exchange, String response, int status) throws IOException {
        addCorsHeaders(exchange);
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    //api handlers

    // POST /park
    private static void handlePark(HttpExchange exchange) throws IOException {
        if (handleOptions(exchange)) return;

        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, "Method Not Allowed", 405);
            return;
        }

        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> data = parseJson(body);

        try {
            String type = data.get("type");
            String number = data.get("vehicleNumber");
            String owner = data.get("ownerName");

            if (type == null || number == null || owner == null) {
                throw new IllegalArgumentException("Missing required fields");
            }

            Vehicle vehicle;
            switch (type.toLowerCase()) {
                case "car":
                    vehicle = new Car(number, owner);
                    break;
                case "bike":
                    vehicle = new Bike(number, owner);
                    break;
                case "truck":
                    vehicle = new Truck(number, owner);
                    break;
                default:
                    throw new InvalidVehicleTypeException("Invalid vehicle type");
            }

            lot.parkVehicle(vehicle);
            sendResponse(exchange, "Vehicle parked successfully!", 200);

        } catch (Exception e) {
            sendResponse(exchange, e.getMessage(), 400);
        }
    }

    // DELETE /remove?number=XYZ
    private static void handleRemove(HttpExchange exchange) throws IOException {
        if (handleOptions(exchange)) return;

        if (!"DELETE".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendResponse(exchange, "Method Not Allowed", 405);
            return;
        }

        String query = exchange.getRequestURI().getQuery();
        if (query == null || !query.contains("=")) {
            sendResponse(exchange, "Vehicle number missing", 400);
            return;
        }

        String number = query.split("=")[1];

        try {
            lot.removeVehicle(number);
            sendResponse(exchange, "Vehicle removed successfully!", 200);
        } catch (VehicleNotFoundException e) {
            sendResponse(exchange, e.getMessage(), 404);
        }
    }

    // GET /available
    private static void handleAvailable(HttpExchange exchange) throws IOException {
        if (handleOptions(exchange)) return;

        List<Integer> freeSlots = new ArrayList<>();
        for (ParkingSlot slot : lot.getSlots()) {
            if (!slot.isOccupied()) {
                freeSlots.add(slot.getSlotNumber());
            }
        }

        sendResponse(exchange, freeSlots.toString(), 200);
    }

    // GET /vehicles
    private static void handleVehicles(HttpExchange exchange) throws IOException {
        if (handleOptions(exchange)) return;

        StringBuilder json = new StringBuilder("[");
        boolean first = true;

        for (ParkingSlot slot : lot.getSlots()) {
            if (slot.isOccupied()) {
                Vehicle v = slot.getVehicle();
                if (!first) json.append(",");
                json.append("{")
                        .append("\"slot\":").append(slot.getSlotNumber()).append(",")
                        .append("\"type\":\"").append(v.getClass().getSimpleName()).append("\",")
                        .append("\"number\":\"").append(v.getVehicleNumber()).append("\",")
                        .append("\"owner\":\"").append(v.getOwnerName()).append("\"")
                        .append("}");
                first = false;
            }
        }

        json.append("]");
        sendResponse(exchange, json.toString(), 200);
    }

    //utilities
    private static Map<String, String> parseJson(String json) {
        Map<String, String> map = new HashMap<>();
        json = json.replaceAll("[{}\" ]", "");

        if (json.isEmpty()) return map;

        String[] pairs = json.split(",");
        for (String pair : pairs) {
            String[] keyValue = pair.split(":");
            if (keyValue.length == 2) {
                map.put(keyValue[0], keyValue[1]);
            }
        }
        return map;
    }

    private static void serveStaticFile(HttpExchange exchange, String filePath, String contentType)
            throws IOException {

        File file = new File(filePath);
        if (!file.exists()) {
            sendResponse(exchange, "File Not Found", 404);
            return;
        }

        addCorsHeaders(exchange);
        byte[] bytes = Files.readAllBytes(file.toPath());
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, bytes.length);

        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }
}