# RescueGrid — Emergency Response Simulator

A Java 21 + JavaFX desktop OOP project. It simulates emergency incidents, dispatches response units, tracks response progress, and records an event log. All data is simulated locally; it does not contact emergency services.

## Requirements
- JDK 21
- Apache Maven 3.9+
- IntelliJ IDEA / VS Code (optional)

## Run
From the project root:
```bash
mvn clean javafx:run
```
The first run downloads JavaFX and Maven dependencies. In IntelliJ, open the folder as a Maven project, wait for dependency import, then run `mvn javafx:run` in the Maven tool window or terminal.

## Included functionality
- Dashboard KPIs and live incident/unit tables
- Generate fire, medical, road accident, and flood incidents
- Manual dispatch with compatibility and availability validation
- Dispatch automatically selects the closest compatible available unit (using simulated zone distance)
- Simulated response progress and incident resolution
- Background incident generator (toggle in the toolbar)
- Event log and analytics chart
- Input validation and custom checked exceptions

## OOP mapping
- Abstract classes: `Incident`, `EmergencyUnit`
- Inheritance: `FireIncident`, `MedicalIncident`, `AccidentIncident`, `FloodIncident`; `Ambulance`, `FireTruck`, `RescueDrone`
- Interfaces: `Dispatchable`, `Trackable`
- Polymorphism: incident severity/description and unit capability/response methods
- Encapsulation: private model fields and controlled state methods
- Collections: `ArrayList` in `DispatchCenter`
- Exceptions: `InvalidIncidentException`, `UnitUnavailableException`, `IncompatibleUnitException`, `IncidentNotFoundException`
- Multithreading: `ScheduledExecutorService` runs simulation updates off the JavaFX Application Thread; UI updates are marshalled through `Platform.runLater`.
- JavaFX event handling: form actions, dispatch, resolve, simulation toggle, and table selection.

## Notes
- All incidents, locations, and response times are fictional simulation data.
- This is an educational simulator, not a real emergency dispatch system.
