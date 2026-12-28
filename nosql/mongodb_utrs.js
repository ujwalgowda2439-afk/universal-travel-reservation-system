// ============================================================================
// Universal Travel Reservation System (UTRS)
// File: nosql/mongodb_utrs.js
// Purpose: MongoDB / NoSQL Demonstration Script (Document Model, CRUD,
//          Aggregation Pipeline, and Indexing)
// Run with: mongosh < nosql/mongodb_utrs.js
// ============================================================================

use("utrs_nosql");

// Drop existing collections for a clean run
db.passengers.drop();
db.reservations.drop();

// 1. Insert Passenger Documents (Schema-flexible JSON documents)
db.passengers.insertMany([
    {
        passenger_id: 1,
        full_name: "Aarav Sharma",
        email: "aarav.sharma@example.com",
        phone: "9876543210",
        id_proof: { type: "AADHAAR", number: "AAD-1122-3344" },
        preferences: { default_class: "BUSINESS", food: "VEG" },
        loyalty_tier: "GOLD"
    },
    {
        passenger_id: 2,
        full_name: "Priya Nair",
        email: "priya.nair@example.com",
        phone: "9876543211",
        id_proof: { type: "PASSPORT", number: "P8845123" },
        preferences: { default_class: "ECONOMY", food: "NON_VEG" },
        loyalty_tier: "SILVER"
    }
]);

// 2. Insert Embedded Reservation Documents (Denormalized for fast read)
db.reservations.insertMany([
    {
        booking_reference: "UTRS-2027-0001",
        passenger: { passenger_id: 1, full_name: "Aarav Sharma", email: "aarav.sharma@example.com" },
        trip: { trip_code: "SJ-BLR-DEL-01", origin: "Bengaluru", destination: "New Delhi", departure: ISODate("2027-01-15T06:30:00Z") },
        transport: { transport_code: "FL-101", transport_type: "FLIGHT", operator: "SkyJet Airways" },
        seat: { seat_number: "1A", travel_class: "BUSINESS", seat_type: "WINDOW" },
        food_preference: "VEG",
        total_fare: 9900.00,
        booking_status: "CONFIRMED",
        booked_at: new Date()
    },
    {
        booking_reference: "UTRS-2027-0002",
        passenger: { passenger_id: 2, full_name: "Priya Nair", email: "priya.nair@example.com" },
        trip: { trip_code: "SJ-BLR-DEL-01", origin: "Bengaluru", destination: "New Delhi", departure: ISODate("2027-01-15T06:30:00Z") },
        transport: { transport_code: "FL-101", transport_type: "FLIGHT", operator: "SkyJet Airways" },
        seat: { seat_number: "3A", travel_class: "ECONOMY", seat_type: "WINDOW" },
        food_preference: "NON_VEG",
        total_fare: 4725.00,
        booking_status: "CONFIRMED",
        booked_at: new Date()
    }
]);

// 3. Create Indexes for Query Optimization
db.reservations.createIndex({ booking_reference: 1 }, { unique: true });
db.reservations.createIndex({ "passenger.email": 1 });
db.reservations.createIndex({ "trip.origin": 1, "trip.destination": 1 });

// 4. Read & Update Operations
print("--- Confirmed Reservations for Bengaluru -> New Delhi ---");
printjson(db.reservations.find({ "trip.origin": "Bengaluru", booking_status: "CONFIRMED" }).toArray());

db.reservations.updateOne(
    { booking_reference: "UTRS-2027-0002" },
    { $set: { food_preference: "VEGAN" } }
);

// 5. Aggregation Pipeline: Revenue by Transport Type & Travel Class
print("--- Aggregation: Revenue by Transport Type & Travel Class ---");
printjson(
    db.reservations.aggregate([
        { $match: { booking_status: "CONFIRMED" } },
        {
            $group: {
                _id: { type: "$transport.transport_type", class: "$seat.travel_class" },
                bookings: { $sum: 1 },
                total_revenue: { $sum: "$total_fare" },
                avg_fare: { $avg: "$total_fare" }
            }
        },
        { $sort: { total_revenue: -1 } }
    ]).toArray()
);
