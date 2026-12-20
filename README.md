# RescueGrid

**Emergency response and disaster management simulator**

Two incidents need help. Only one response team is available. What happens to the second incident while the team handles the first?

RescueGrid uses emergency response as a case study in object-oriented programming. The challenge is to keep track of incidents, teams, and their assignments as a simulated disaster unfolds.

Developed by **Group 51** for **CSD2004 · Object-Oriented Programming** at **Shiv Nadar University**.

[Example scenario](#example-scenario) · [Local setup](#local-setup) · [Design goals](#design-goals) · [Test cases](#test-cases) · [Team](#team)

> [!NOTE]
> RescueGrid is an academic simulation. Use it for learning and experimentation only.

## Example scenario

Consider two simulated incidents, A and B, and one response team. This example illustrates the coordination problem using fictional events.

| Event | Incident A | Incident B | Team |
| --- | --- | --- | --- |
| A is reported | Waiting | — | Available |
| The team takes A | In progress | — | Assigned to A |
| B is reported | In progress | Waiting | Assigned to A |
| A is resolved | Resolved | Waiting | Available |
| The team takes B | Resolved | In progress | Assigned to B |

The key check comes when B arrives. Recording a new incident should preserve the existing assignment. The team can take B once it finishes A.

## Local setup

The course brief specifies Java and JavaFX. Use the versions configured in your checkout.

1. Download the repository from **Code → Download ZIP** and extract it, or clone it using the HTTPS URL under **Code**.
2. Open the project folder in a Java IDE and select a JDK as the project SDK.
3. Check the project files to choose the setup path below.

| If the project contains | Setup |
| --- | --- |
| `pom.xml` | Import as Maven and reload dependencies. If the JavaFX Maven plugin is configured, run `mvn javafx:run` from the folder containing the POM. |
| `build.gradle` or `build.gradle.kts` | Import as Gradle and sync dependencies. If the project defines a `run` task and includes the wrapper, use `./gradlew run` on macOS/Linux or `.\\gradlew.bat run` in Windows PowerShell. |
| Java sources without a build file | Mark the source folder as a source root. Add the JavaFX SDK's `lib` folder as a library and configure the JavaFX modules required by the application. |

For an IDE launch, search the Java sources for `extends Application` or `public static void main` and run the application entry point. Keep any resource directories on the classpath.

### Troubleshooting

- **JavaFX packages cannot be found** — Check the project's dependencies and make sure the IDE has finished importing them.
- **JavaFX runtime components are missing** — For a manual SDK setup, check that the launch configuration points to the JavaFX SDK's `lib` directory. A project using JavaFX controls and FXML, for example, needs both `javafx.controls` and `javafx.fxml`.
- **Unsupported class file version** — Compare the JDK used to compile the project with the runtime selected in the IDE.

## Design goals

The CSD2004 brief calls for the following concepts. The examples show how each applies to the dispatch problem.

| Concept | Application to the simulation |
| --- | --- |
| Classes, objects and constructors | Give each incident an identity and an initial state. |
| Encapsulation and method design | Keep the availability check and assignment together so a caller cannot accidentally double-book a team. |
| Abstraction, interfaces and polymorphism | Define a common response operation while allowing different types of units to handle it differently. |
| Inheritance | Share the state and behavior common to related response units. |
| Arrays or `ArrayList` | Track multiple incidents and teams without losing their individual identities. |
| Exception handling | Reject an invalid assignment while preserving the last valid state. |
| JavaFX and event handling | Translate a user action into a change in simulation state and refresh the display. |
| Multithreading | Allow simulation work to continue while the interface remains responsive. |

## Test cases

Use the example scenario as a starting point for these manual checks. The expected outcomes are design targets.

| Case | Expected outcome |
| --- | --- |
| Assign the same team to A and B while A is active | The original assignment remains intact. |
| Resolve A while B is waiting | A is closed and B remains open. |
| Submit the same completion event twice | The second event leaves the team and incident states unchanged. |
| Assign the newly available team to B | B becomes active and A stays resolved. |

## Team

**Group 51** · Shiv Nadar University

- [Aryan Prasad](https://github.com/AryanExE-x)
- Abhinav Sharma
- Arpit Tiwari
- Sanjay Sivakumar
