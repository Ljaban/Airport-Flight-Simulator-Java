# ✈️ Airport Flight Simulator (Java)

## 📌 Overview
Airport Flight Simulator is a Java GUI application that visualizes airports on a world map and simulates active flights between them. The program loads airport and flight data, displays it on a map, and animates airplane movement using timers and custom rendering. The project demonstrates advanced OOP concepts, event-driven programming, GUI rendering, and multi-threading.

---

## 🎯 Project Goals
This project was developed as part of coursework to practice:
- Object-Oriented Design (inheritance, polymorphism, encapsulation)
- GUI programming in Java (AWT / Swing / Canvas)
- File parsing and data management (CSV)
- Multithreading and timers
- Animation and event handling

---

## ✅ Features
- Display airports on a scalable world map
- List and inspect airport details
- Visualize flights and simulate airplane movement
- Start/pause/resume simulation
- Map zooming
- Selection highlighting (blinking effect)
- Session timer and simulation timer
- Thread-based animation control

---

## 🧭 GUI Structure
| Component | Description |
|-----------|-------------|
| `MainWindow` | Main application UI |
| `MapWindow` | Shows airports on canvas |
| `SimulationWindow` | Simulates flights and airplane movement |
| `FlightsCanvas / AirportsCanvas` | Custom drawing logic |
| `SessionTimer & SimulationTimer` | Thread-based timing |

---

## 📌 Data Input (CSV)
The application reads data from CSV files to load:
- Airport information (ID, name, coordinates)
- Flight schedules (start, destination, time, etc.)

---

```markdown
![screenshot](screenshot.png)
