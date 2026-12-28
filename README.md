# Universal Travel Reservation System (UTRS)

A complete college engineering **Database Management System (DBMS)** project built with **Java 21**, **JDBC**, **MySQL 8.0**, **MySQL Workbench**, and **MongoDB (NoSQL)**.

---

## Project Folder Structure

```text
UTRS/
├── pom.xml                                  # Maven configuration (Java 21 + MySQL Connector/J 8.4.0)
├── README.md                                # Setup, compilation, execution & testing guide
├── docs/
│   └── DATABASE_ARCHITECTURE.md             # Architecture, Mermaid ER Diagram, FDs & BCNF Normalization
├── nosql/
│   └── mongodb_utrs.js                      # MongoDB document model, CRUD, indexes & aggregation pipeline
├── sql/
│   ├── 01_schema.sql                        # DDL: Database, 5 core tables + audit table, FKs, checks, indexes
│   ├── 02_sample_data.sql                   # DML: Realistic sample data across Flight, Train, Bus & Ferry
│   ├── 03_views_procedures_triggers.sql     # Views, Triggers & Stored Procedures (with FOR UPDATE locking)
│   └── 04_dbms_concepts_demo.sql            # Joins, Subqueries, Aggregates, Transactions, Savepoints & EXPLAIN
└── src/
    └── main/
        ├── resources/
        │   └── db.properties                # JDBC URL, username, password
        └── java/com/utrs/
            ├── config/
            │   └── DBConnection.java        # Centralized JDBC connection manager
            ├── model/
            │   ├── Passenger.java
            │   ├── TransportSystem.java
            │   ├── Trip.java
            │   ├── Seat.java
            │   └── Booking.java
            ├── dao/
            │   ├── PassengerDAO.java        # Add, update, delete, search, list passengers
            │   ├── TransportDAO.java        # Manage transportation systems
            │   ├── TripDAO.java             # Schedule trips, view available trips
            │   ├── SeatDAO.java             # View available seats per trip & class
            │   └── BookingDAO.java          # Stored proc booking, cancel, search by passenger, transaction demo
            ├── service/
            │   └── UTRSService.java         # Business logic & validation layer
            └── ui/
                └── UTRSApplication.java     # Interactive console menu for all 7 modules
```

---

## Prerequisites

1. **Java Development Kit (JDK) 17 or 21** (`java -version`, `javac -version`)
2. **Maven 3.8+** (`mvn -version`)
3. **MySQL Server 8.0+** & **MySQL Workbench**

---

## Database Setup (MySQL / MySQL Workbench)

1. Open **MySQL Workbench** (or terminal `mysql` client) as an administrator (`root`).
2. Create an application user (or update `src/main/resources/db.properties` with your MySQL credentials):
   ```sql
   SET GLOBAL log_bin_trust_function_creators = 1;
   CREATE USER IF NOT EXISTS 'utrs_user'@'localhost' IDENTIFIED BY 'utrs_pass';
   GRANT ALL PRIVILEGES ON utrs_db.* TO 'utrs_user'@'localhost';
   FLUSH PRIVILEGES;
   ```
3. Run the SQL scripts in order:
   ```bash
   mysql -u utrs_user -putrs_pass < sql/01_schema.sql
   mysql -u utrs_user -putrs_pass < sql/02_sample_data.sql
   mysql -u utrs_user -putrs_pass < sql/03_views_procedures_triggers.sql
   mysql -u utrs_user -putrs_pass < sql/04_dbms_concepts_demo.sql
   ```
   *(In MySQL Workbench, open each `.sql` file via **File -> Open SQL Script** and click the lightning bolt **Execute** icon.)*

---

## Compile & Run the Java Application

From inside the `UTRS/` directory:

```bash
# Compile the project
mvn compile

# Run the interactive CLI application
mvn exec:java
```

---

## Core Modules Implemented

1. **Passenger Registration & Management** (`PassengerDAO`): Add, update, delete (respecting FK referential integrity), and search passengers by name, email, or phone.
2. **Transportation System Management** (`TransportDAO`): List, add, and update status of Flights, Trains, Buses, and Ferries.
3. **Trip Management & Scheduling** (`TripDAO`): Display available trips (`vw_available_trips`) and schedule new trips.
4. **Seat Availability & Selection** (`SeatDAO`): View available seats for any trip, showing seat number, travel class, seat category (`WINDOW`, `AISLE`, `BERTH_LOWER`, etc.), and dynamic fare.
5. **Travel Booking & Reservation** (`BookingDAO`): Create bookings via `sp_create_booking` (with `FOR UPDATE` row-level locking) and cancel bookings via `sp_cancel_booking`.
6. **Booking Search & Retrieval** (`BookingDAO`): Search bookings by passenger name/email/phone (`sp_search_bookings_by_passenger`) or booking reference.
7. **Travel Class & Food Preference Management**: Supports `ECONOMY`, `PREMIUM_ECONOMY`, `BUSINESS`, `FIRST_CLASS`, `SLEEPER` and `NONE`, `VEG`, `NON_VEG`, `VEGAN`, `JAIN`, `GLUTEN_FREE`, plus updating food preferences on existing bookings.
8. **Live JDBC Transaction & Savepoint Demo**: Demonstrates `setAutoCommit(false)`, `Savepoint`, `rollback(savepoint)`, and `commit()` directly from the Java CLI.
