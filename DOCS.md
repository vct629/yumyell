# Documentation — Ungrateful Barbers Appointment System

Intro
This is a desktop Java Swing appointment booking app for Ungrateful Barbers designed as a finals project. It supports booking, conflict checking, tip recording, and persistence to JSON.

Summary / Mechanics
1. Start the app: `java -jar UngratefulBarbers-all.jar`.
2. Fill NAME, select MONTH, DAY, YEAR (days update automatically), TIME, SERVICE, BARBER, optional NOTES and TIP.
3. Click BOOK NOW (or double-click an existing appointment to load it for editing).
4. Cancel an appointment by selecting it from the right list and clicking "Cancel Appointment".
5. Data is saved to `appointments.json`.

Scope & Limitations
- Single-machine local JSON persistence only; no multi-user sync.
- Working hours defined by timeSlots in AppointmentSystemGUI.
- No user authentication.
- No printing/export UI (CSV export can be added quickly).

List of Modules
- Model: Appointment, Service (enum), Barber (enum)
- Persistence: AppointmentManager (JSON/Gson)
- UI: AppointmentSystemGUI (Swing)
- Build: Gradle build script and helper scripts

Deliverables to print
- This DOCS.md, README.md, source files, UML diagram (UML.puml compiled to PNG), screenshots of app, and a short one-page intro + mechanics printed on bond paper.