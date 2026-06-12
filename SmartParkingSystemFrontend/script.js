const BASE_URL = "http://localhost:9090";

// Function to display messages in the console panel
function displayMessage(message) {
    const output = document.getElementById("output");
    output.innerHTML += `<p>${message}</p>`;
    output.scrollTop = output.scrollHeight;
}

// Park Vehicle
async function parkVehicle() {
    const type = document.getElementById("vehicleType").value;
    const number = document.getElementById("vehicleNumber").value.trim();
    const owner = document.getElementById("ownerName").value.trim();

    if (!number || !owner) {
        displayMessage("Error: Please fill all fields.");
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/park`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                type: type,
                vehicleNumber: number,
                ownerName: owner
            })
        });

        const message = await response.text();
        displayMessage(message);

        document.getElementById("vehicleNumber").value = "";
        document.getElementById("ownerName").value = "";

    } catch (error) {
        displayMessage("Error connecting to server.");
    }
}

// Remove Vehicle
async function removeVehicle() {
    const number = document
        .getElementById("operationVehicleNumber")
        .value
        .trim();

    if (!number) {
        displayMessage("Error: Enter a vehicle number.");
        return;
    }

    try {
        const response = await fetch(
            `${BASE_URL}/remove?number=${encodeURIComponent(number)}`,
            { method: "DELETE" }
        );

        const message = await response.text();
        displayMessage(message);

    } catch (error) {
        displayMessage("Error connecting to server.");
    }
}

// Show Available Slots (Unchanged Logic, Now Server-Based)
async function showAvailableSlots() {
    try {
        const response = await fetch(`${BASE_URL}/available`);
        const data = await response.text();
        displayMessage(`Available Slots: ${data}`);
    } catch (error) {
        displayMessage("Error fetching available slots.");
    }
}

// Display All Parked Vehicles
async function displayVehicles() {
    try {
        const response = await fetch(`${BASE_URL}/vehicles`);
        const vehicles = await response.json();

        if (vehicles.length === 0) {
            displayMessage("No vehicles parked.");
            return;
        }

        displayMessage("Parked Vehicles:");
        vehicles.forEach(v => {
            displayMessage(
                `Slot ${v.slot}: ${v.type} - ${v.number} (Owner: ${v.owner})`
            );
        });
    } catch (error) {
        displayMessage("Error fetching vehicles.");
    }
}

// Corrected Search Vehicle Feature
async function searchVehicle() {
    const number = document
        .getElementById("operationVehicleNumber")
        .value
        .trim();

    if (!number) {
        displayMessage("Error: Please enter a vehicle number to search.");
        return;
    }

    try {
        const response = await fetch(`${BASE_URL}/vehicles`);
        const vehicles = await response.json();

        const vehicle = vehicles.find(
            v => v.number.toLowerCase() === number.toLowerCase()
        );

        if (vehicle) {
            displayMessage(
                `Vehicle Found at Slot ${vehicle.slot} | Type: ${vehicle.type} | Number: ${vehicle.number} | Owner: ${vehicle.owner}`
            );
        } else {
            displayMessage(`Vehicle with number ${number} not found.`);
        }
    } catch (error) {
        displayMessage("Error searching for vehicle.");
    }
}

// Parking Fee Calculator
function calculateFee() {
    const type = document.getElementById("feeVehicleType").value;

    // Backend uses a fixed duration of 2 hours
    const hours = 2;

    const rates = {
        Car: 50,
        Bike: 20,
        Truck: 100
    };

    const fee = rates[type] * hours;

    document.getElementById("feeOutput").textContent =
        `Parking Fee: ₹${fee} (Calculated for ${hours} hours)`;

    displayMessage(
        `Parking fee for ${type} for ${hours} hour(s): ₹${fee}`
    );
}