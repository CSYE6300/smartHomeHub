# SmartHomeHub

Smart Home Automation System, CSYE 6300 Group 9, Northeastern University.

A Spring Boot REST API with a React dashboard for managing smart devices (lights, thermostats, locks), users, device groups, scenes, motion sensors, automation rules, extra device features and role-based device commands. The backend uses nine design patterns: Singleton, Factory, State, Observer, Command, Composite, Facade, Strategy and Decorator.

---

## Design Patterns

| Pattern | Where | What it does |
|---------|-------|--------------|
| Singleton | `SmartHomeHub`, `DatabaseManager` | One central hub for every device, user, sensor and group, and one database connection |
| Factory | `DeviceFactory`, `UserFactory` | Creates the right device (light, thermostat, lock) or user (admin, guest) from a type name |
| State | `DeviceState`, `AbstractDeviceState` and 8 state classes | A device's current state decides which actions are allowed; invalid actions are refused without an error |
| Observer | `MotionSensor`, `DeviceObserver`, `LightAutomationObserver`, `SecurityAutomationObserver`, `AutomationEngine` | A motion sensor notifies its observers: lights turn on, locks raise the alarm, or the automation engine runs the active rule |
| Command | `Command`, `TurnOnCommand`, `TurnOffCommand`, `LockCommand`, `UnlockCommand`, `SceneCommand`, `CommandInvoker` | Device actions as commands with undo and redo; a whole scene is one command; only ADMIN users may run them; every command is saved to the database |
| Composite | `DeviceComponent`, `DeviceGroup`, `DeviceLeaf` | Groups hold devices or other groups (rooms inside floors); one call switches, locks or unlocks everything inside |
| Facade | `SmartHomeFacade` | One call runs a whole scene: leave home, arrive home, night mode, movie mode; one undo reverts it |
| Strategy | `AutomationRule`, `MotionLightRule`, `SecurityLockdownRule`, `EnergySavingRule`, `AutomationEngine` | Automation rules that can be swapped while the app runs |
| Decorator | `DeviceDecorator`, `EnergyMonitorDecorator`, `BrightnessDecorator`, `VoiceControlDecorator` | Adds energy monitoring, brightness control or voice control to a device without changing its class; groups and sensors use the decorated device |

---

## Prerequisites

- Java 17 or newer
- Maven 3.x
- Node.js 20.19+ or 22.12+ (with npm), for the dashboard
- Optional: a `.env` file with the team database credentials (see Setup)

---

## Setup (optional database)

The app runs without a database. Everything is then kept in memory, and the History tab shows "DB not connected".

To save devices, users and command history to the shared Supabase database, create `.env` in the project root (do not commit this file):

```
DB_URL=jdbc:postgresql://<host>:5432/postgres?sslmode=require
DB_USER=postgres
DB_PASSWORD=<ask team lead>
```

The database tables are created automatically on startup; no manual SQL is required.

---

## Build and Run

1. Start the backend from the project root:

   ```bash
   mvn spring-boot:run
   ```

   The API runs on `http://localhost:8080`.

2. Start the dashboard in a second terminal:

   ```bash
   cd frontend
   npm install
   npm run dev
   ```

   Open `http://localhost:5173`. The dashboard forwards every `/api` request to the backend on port 8080, so start the backend first.

---

## Run Tests

```bash
mvn test
```

There is one JUnit test class per pattern (`SingletonTest`, `FactoryTest`, `StateTest`, `ObserverTest`, `CommandTest`, `CompositeTest`, `FacadeTest`, `StrategyTest`, `DecoratorTest`), a `ControllerTest` for input checks, and `SmartHomeApplicationTest`, which starts the whole Spring context so startup errors fail the build. Tests run from `target/`, so they never read `.env` and never write to the database.

GitHub Actions runs `mvn compile` and `mvn test` on every push to `main` and on every pull request into `main`.

---

## Dashboard

| Tab | Pattern | What you can do |
|-----|---------|-----------------|
| Devices | Factory, State | Add lights, thermostats and locks, and change their state. States refresh every 2 seconds |
| Groups | Composite | Create a group, add devices or other groups, switch, lock or unlock everything inside |
| Scenes | Facade | Run leaveHome, arriveHome, nightMode or movieMode as a user, and undo the whole scene |
| History | Command | See the commands saved to the database (needs `.env`) |
| Users | Factory, Command | Add ADMIN and GUEST users, run a command as a user, undo and redo |
| Decorators | Decorator | Add energy monitoring, brightness control or voice control to a device, and type voice phrases |
| Sensors | Observer | Add motion sensors, subscribe lights, locks or the automation engine, simulate motion |
| Automation | Strategy | Pick an automation rule and run it |

---

## API Endpoints

All endpoints are served by the backend on `http://localhost:8080`.

### Devices (Factory, State)
| Method | Endpoint | Body |
|--------|----------|------|
| GET | `/api/devices` | (none) |
| POST | `/api/devices` | `{"type":"LIGHT\|THERMOSTAT\|LOCK","id":"...","name":"..."}`. A used id is refused |
| GET | `/api/devices/{id}` | (none) |
| PUT | `/api/devices/{id}/{action}` | (none). Actions: `turnOn`, `turnOff` (lights); `lock`, `unlock`, `triggerAlarm`, `clearAlarm` (locks); `heat`, `cool`, `idle` (thermostats) |

### Users (Factory)
| Method | Endpoint | Body |
|--------|----------|------|
| GET | `/api/users` | (none) |
| POST | `/api/users` | `{"name":"...","role":"ADMIN\|GUEST"}` |
| GET | `/api/users/{id}` | (none) |

### Commands (Command, ADMIN only)
| Method | Endpoint | Body |
|--------|----------|------|
| POST | `/api/commands/execute` | `{"userId":"...","deviceId":"...","action":"turnOn\|turnOff\|lock\|unlock"}` |
| POST | `/api/commands/undo` | `{"userId":"..."}` |
| POST | `/api/commands/redo` | `{"userId":"..."}`. Running a new command clears redo |
| GET | `/api/commands/db-history?userId=...&limit=50` | (none). Saved history from the database; both parameters are optional |

### Sensors (Observer)
| Method | Endpoint | Body |
|--------|----------|------|
| GET | `/api/sensors` | (none) |
| POST | `/api/sensors` | `{"id":"...","location":"..."}`. A used id is refused |
| POST | `/api/sensors/{id}/subscribe` | `{"type":"LIGHT\|SECURITY","deviceId":"..."}`, or `{"type":"AUTOMATION"}` so motion runs the active rule |
| POST | `/api/sensors/{id}/trigger` | (none) |

### Groups (Composite)
| Method | Endpoint | Body |
|--------|----------|------|
| GET | `/api/groups` | (none) |
| POST | `/api/groups` | `{"id":"...","name":"..."}` |
| GET | `/api/groups/{id}` | (none) |
| POST | `/api/groups/{id}/add` | `{"deviceId":"..."}` or `{"groupId":"..."}`. A group cannot go inside itself, and a child cannot be added twice |
| PUT | `/api/groups/{id}/turnOn` | (none) |
| PUT | `/api/groups/{id}/turnOff` | (none) |
| PUT | `/api/groups/{id}/lock` | (none) |
| PUT | `/api/groups/{id}/unlock` | (none) |

### Scenes (Facade)
| Method | Endpoint | Body |
|--------|----------|------|
| GET | `/api/scenes` | (none) |
| POST | `/api/scenes/{scene}` | `{"userId":"..."}` (ADMIN only). Scenes: `leaveHome`, `arriveHome`, `nightMode`, `movieMode`. Undo with `/api/commands/undo` |

### Automation (Strategy)
| Method | Endpoint | Body |
|--------|----------|------|
| GET | `/api/automation/rules` | (none) |
| GET | `/api/automation/active` | (none) |
| POST | `/api/automation/rules/{name}/activate` | (none). Rules: `motionLight`, `securityLockdown`, `energySaving` |
| POST | `/api/automation/run` | (none). Runs the active rule |

### Decorators (Decorator)
| Method | Endpoint | Body |
|--------|----------|------|
| POST | `/api/decorators/energy/{deviceId}` | (none). Adds energy monitoring |
| GET | `/api/decorators/energy/{deviceId}` | (none). Energy used so far |
| DELETE | `/api/decorators/energy/{deviceId}` | (none). Resets the energy counter |
| POST | `/api/decorators/brightness/{deviceId}` | (none). Adds brightness control (lights only) |
| GET | `/api/decorators/brightness/{deviceId}` | (none) |
| PUT | `/api/decorators/brightness/{deviceId}` | `{"level":40}` (0 to 100; 0 turns the light off and keeps the last level) |
| POST | `/api/decorators/voice/{deviceId}` | (none). Adds voice control |
| GET | `/api/decorators/voice/{deviceId}` | (none) |
| POST | `/api/decorators/voice/{deviceId}/command` | `{"phrase":"turn on the light"}`. Understands turn on/off, lock, unlock, alarm, clear alarm, heat, cool, idle |

---

## Project Structure

```
smartHomeHub/
├── pom.xml
├── src/main/java/edu/neu/csye6300/
│   ├── SmartHomeApplication.java       # Spring Boot entry point
│   ├── Driver.java                     # Console demo
│   ├── controller/                     # REST controllers
│   │   ├── DeviceController.java
│   │   ├── UserController.java
│   │   ├── CommandController.java
│   │   ├── CommandHistoryController.java
│   │   ├── ObserverController.java
│   │   ├── GroupController.java
│   │   ├── SceneController.java
│   │   ├── AutomationController.java
│   │   └── DecoratorController.java
│   ├── config/
│   │   └── WebConfig.java              # CORS settings for the dashboard
│   ├── hub/
│   │   └── SmartHomeHub.java           # Singleton, central registry
│   ├── db/
│   │   └── DatabaseManager.java        # Singleton, Supabase JDBC connection
│   ├── device/                         # SmartDevice interface, SmartLight, Thermostat, SmartLock
│   ├── factory/                        # DeviceFactory, UserFactory
│   ├── state/                          # DeviceState, AbstractDeviceState and 8 state classes
│   ├── observer/                       # DeviceObserver, MotionSensor, LightAutomationObserver, SecurityAutomationObserver
│   ├── command/                        # Command, TurnOn/TurnOff/Lock/UnlockCommand, SceneCommand, CommandInvoker
│   ├── composite/                      # DeviceComponent, DeviceGroup, DeviceLeaf
│   ├── facade/                         # SmartHomeFacade
│   ├── strategy/                       # AutomationRule, MotionLightRule, SecurityLockdownRule, EnergySavingRule, AutomationEngine
│   ├── decorator/                      # DeviceDecorator, EnergyMonitorDecorator, BrightnessDecorator, VoiceControlDecorator
│   └── user/                           # User, UserRole
├── src/test/java/edu/neu/csye6300/     # JUnit tests, one class per pattern
└── frontend/                           # React + Vite dashboard
    ├── vite.config.js                  # Forwards /api requests to the backend
    └── src/
        ├── App.jsx                     # Tab bar
        ├── api.js                      # Every call to the backend
        └── components/                 # Devices, Groups, Scenes, History, Users, Decorators, Sensors, Automation
```

---

## Team

| Member | Milestone 1 | Milestone 2 |
|--------|-------------|-------------|
| Siddharth Yogesh Nashikkar | Project setup, CI/CD, User Registration (Singleton, Factory) | Device Groups (Composite), dashboard shell and API client, Devices and Groups tabs |
| Aryaa Prashant Hanamar | Spring Boot setup, Device State Control (State) | Scenes (Facade), command history saved to the database, Scenes and History tabs |
| Vikas Meneni | Motion Sensors (Observer) | Automation Rules (Strategy), Sensors and Automation tabs |
| Sai Shravan Neelamsetty | Role-Based Commands (Command) | Device Decorators (Decorator), Users and Decorators tabs |
