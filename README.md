# SmartHomeHub

Smart Home Automation System — CSYE 6300 Group 9, Northeastern University.

REST API backend for managing smart devices (lights, thermostats, locks), users, motion sensors, and role-based device commands. Uses five design patterns: Singleton, Factory, State, Observer, Command.

---

## Prerequisites

- Java 17
- Maven 3.x
- A `.env` file in the project root (see Setup)

---

## Setup

Create `.env` in the project root with the shared database credentials (do not commit this file):

```
DB_URL=jdbc:postgresql://db.ywajoutowkjuguhxiaht.supabase.co:5432/postgres?sslmode=require
DB_USER=postgres
DB_PASSWORD=<ask team lead>
```

---

## Build and Run

```bash
mvn compile
mvn spring-boot:run
```

Server starts on `http://localhost:8080`.

Database schema is created automatically on startup — no manual SQL required.

---

## Run Tests

```bash
mvn test
```

---

## API Endpoints

### Devices
| Method | Endpoint | Body |
|--------|----------|------|
| GET | `/api/devices` | — |
| POST | `/api/devices` | `{"type":"LIGHT|THERMOSTAT|LOCK","id":"...","name":"..."}` |
| GET | `/api/devices/{id}` | — |
| PUT | `/api/devices/{id}/turnOn` | — |
| PUT | `/api/devices/{id}/turnOff` | — |
| PUT | `/api/devices/{id}/lock` | — |
| PUT | `/api/devices/{id}/unlock` | — |
| PUT | `/api/devices/{id}/heat` | — |
| PUT | `/api/devices/{id}/cool` | — |
| PUT | `/api/devices/{id}/idle` | — |
| PUT | `/api/devices/{id}/triggerAlarm` | — |
| PUT | `/api/devices/{id}/clearAlarm` | — |

### Users
| Method | Endpoint | Body |
|--------|----------|------|
| GET | `/api/users` | — |
| POST | `/api/users` | `{"name":"...","role":"ADMIN|GUEST"}` |
| GET | `/api/users/{id}` | — |

### Sensors (Observer Pattern)
| Method | Endpoint | Body |
|--------|----------|------|
| GET | `/api/sensors` | — |
| POST | `/api/sensors` | `{"id":"...","location":"..."}` |
| POST | `/api/sensors/{id}/subscribe` | `{"type":"LIGHT|SECURITY","deviceId":"..."}` |
| POST | `/api/sensors/{id}/trigger` | — |

### Commands (Command Pattern — ADMIN only)
| Method | Endpoint | Body |
|--------|----------|------|
| POST | `/api/commands/execute` | `{"userId":"...","deviceId":"...","action":"turnOn|turnOff|lock|unlock"}` |
| POST | `/api/commands/undo` | `{"userId":"..."}` |
| GET | `/api/commands/history` | — |

---

## Project Structure

```
src/main/java/edu/neu/csye6300/
├── SmartHomeApplication.java       # Spring Boot entry point
├── controller/
│   ├── DeviceController.java
│   ├── UserController.java
│   ├── ObserverController.java
│   └── CommandController.java
├── hub/
│   └── SmartHomeHub.java           # Singleton — central registry
├── db/
│   └── DatabaseManager.java        # Singleton — Supabase JDBC connection
├── device/
│   ├── SmartDevice.java            # Interface
│   ├── SmartLight.java
│   ├── Thermostat.java
│   └── SmartLock.java
├── factory/
│   ├── DeviceFactory.java
│   └── UserFactory.java
├── state/
│   ├── DeviceState.java            # Interface
│   ├── AbstractDeviceState.java
│   ├── OffState.java / OnState.java
│   ├── IdleState.java / HeatingState.java / CoolingState.java
│   └── LockedState.java / UnlockedState.java / AlarmState.java
├── observer/
│   ├── DeviceObserver.java         # Interface
│   ├── MotionSensor.java
│   ├── LightAutomationObserver.java
│   └── SecurityAutomationObserver.java
├── command/
│   ├── Command.java                # Interface
│   ├── TurnOnCommand.java / TurnOffCommand.java
│   ├── LockCommand.java / UnlockCommand.java
│   └── CommandInvoker.java
└── user/
    └── User.java
```

---

## Team

| Member | Part |
|--------|------|
| Siddharth Yogesh Nashikkar | Part 1: User Registration, project setup, CI/CD |
| Aryaa Prashant Hanamar | Part 2: Device State Control |
| Vikas Meneni | Part 3: Motion Sensor / Observer |
| Sai Shravan Neelamsetty | Part 4: Role-Based Commands |
