# Ungrateful Barbers — Appointment System

This project contains a Java Swing appointment booking system for your finals project.

What's included
- GUI using Swing (AppointmentSystemGUI.java)
- Model objects: Appointment.java, Service.java, Barber.java
- Manager with JSON persistence (appointments.json) using Gson (AppointmentManager.java)
- Gradle build (build.gradle) to produce a runnable JAR
- PlantUML diagram (UML.puml)
- Installer guidance: jpackage command, Launch4j XML example, Inno Setup script
- Build helper scripts: build.sh (Unix/macOS), build.bat (Windows)

Requirements
- Java 11+ recommended for jpackage; Java 8+ works to run the JAR.
- Gradle (or use the provided wrapper if you add one).

Build & run (Gradle)
1. Build:
   gradle clean build

2. Create runnable fat JAR (the included gradle config builds a runnable JAR named `UngratefulBarbers-all.jar`):
   gradle shadowJar

3. Run JAR:
   java -jar build/libs/UngratefulBarbers-all.jar

If you don't use Gradle: you can compile with javac and run, but dependency (Gson) must be on the classpath.

Packaging to native installer / exe

A) jpackage (recommended, Java 14+)
- Example (Windows):
  jpackage --name UngratefulBarbers --input build/libs --main-jar UngratefulBarbers-all.jar --main-class AppointmentSystemGUI --type exe --icon app.ico --vendor "YourName"

- Example (macOS pkg):
  jpackage --name UngratefulBarbers --input build/libs --main-jar UngratefulBarbers-all.jar --main-class AppointmentSystemGUI --type pkg --icon app.icns

B) Launch4j + Inno Setup (alternative)
1. Use Launch4j to wrap the jar into an exe (use launch4j-config.xml provided).
2. Use Inno Setup script (ungrateful_installer.iss) to create installer.

PlantUML
- To generate a class diagram:
  java -jar plantuml.jar UML.puml

Notes
- Data is saved to `appointments.json` in the working directory.
- If you want CSV instead, restore the earlier CSV functions or keep both.
- See DOCS.md for user manual and deliverables checklist.