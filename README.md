# MedRoute – Smart Hospital Navigation and Emergency Route Planning System

MedRoute is a Java-based hospital navigation system developed as part of the Programming Data Structures and Algorithms coursework at the National Institute of Business Management (NIBM).

The system models a hospital environment as a weighted graph and uses Dijkstra's shortest path algorithm to find efficient routes between hospital locations. It also supports wheelchair-accessible routing, emergency facility selection, and dynamic rerouting when hospital corridors are blocked.

---

## 🎯 Project Overview

Navigating a large hospital can be difficult for patients and visitors, especially when they are unfamiliar with the hospital layout, have accessibility requirements, or need to reach an emergency facility quickly.

MedRoute provides a simple digital solution that allows users to:

- Select their current hospital location
- Select a destination
- Find the shortest available route
- Receive step-by-step directions
- Find wheelchair-accessible routes
- Automatically identify the nearest reachable emergency facility
- Recalculate routes when corridors are blocked

The project demonstrates how Data Structures and Algorithms can be applied to solve a practical real-world problem.

---

## 🧠 Data Structure and Algorithm

### Selected Data Structure

**Weighted Graph**

The hospital is represented as a weighted undirected graph.

- **Vertices** → Hospital locations
- **Edges** → Corridors/connections between locations
- **Edge weights** → Distance between locations

The graph is represented using an **Adjacency List**.

Conceptually:

```text
Hospital Location
       ↓
List of Connected Edges
       ↓
Destination + Distance + Accessibility + Blocked Status
