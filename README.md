# GuardiansOTG: Distributed Monitoring System

A high-performance, lightweight, and fault-tolerant distributed monitoring solution built on a decoupled Client-Server model. The system continuously tracks system-level hardware telemetry across multiple network nodes and visualizes consolidated infrastructure health in real time via a modern, high-contrast web dashboard.

### Preview of our User Interface 

![user Interface](docs/UI.png) 

### Project Overview & Architecture

Rather than choosing a monolithic design, this system implements a  **Modular Architecture** partitioned into three distinct sub-projects managed via Maven. This ensures clean separation of concerns, high fault tolerance, and independent scalability of modules.


### 1. Monitoring Agent 
A lightweight, standalone Java application deployed on target host machines. Acting as a data producer to minimize performance overhead, its single responsibility is to capture and transmit system telemetry.
* **Metrics Tracked:** CPU load, RAM usage, and available disk space.
* **Hybrid Networking Strategy:** 
    * **UDP:** Used for continuous telemetry streams (refreshed at regular intervals). Prioritizes speed and low network congestion over absolute delivery guarantees.
  * **TCP:** Strictly reserved for critical threshold violations (alerts). A connection-oriented socket ensures critical hardware failures are delivered with zero packet loss.

### 2. Central Coordinator Server 
A highly concurrent, multi-threaded hub running a thread-safe data manager acting as the application's Single Source of Truth.
* **Concurrency & Safety:** Uses atomic transactions and synchronized operations to handle simultaneous data streams from separate thread layers (`UDPServer`, `TCPHandler`, and `APIServer`).
* **Auto-Discovery Mechanism:** Implements a lazy registration pattern. If telemetry arrives from an unknown `idAgent`, the server dynamically registers it in memory, allowing for seamless scaling without manual profiling.
* **Zero-Dependency Parsing:** Avoids external JSON parsing libraries in the ingestion layer, utilizing native Regular Expressions and string splitting to maximize throughput.
* **Data Distribution:** Exposes a restful HTTP API to pipe structured internal data into clean JSON payloads for external consumers.

### 3. Web Console (`monitoring-ui`)
A robust Single-Page Application (SPA) built on React that acts as the infrastructure command center.
* **Components:** Separated into `App.jsx` (Global state orchestrator utilizing a 2-second polling mechanism), `AgentTable.jsx` (Inventory tracking state: `ONLINE`, `WARNING`, `CRITICAL`, `OFFLINE`), `AlertPanel.jsx` (Severity log), and `MetricChart.jsx` (Historical analytics viewer powered by `recharts`).
* **UX Philosophy:** Employs a retro-computing, terminal-inspired "brutalist" layout with a constrained width (`maxWidth: 1400px`) and high-contrast monospace typography. This minimizes visual fatigue and ensures administrators easily digest rapid visual status changes without excessive eye strain.


## How to Use
1. Launch the Central Server

```bash
cd monitoring-server
mvn clean compile
mvn exec:java -Dexec.mainClass="com.guardiansOTG.server.CentralServer"
```
2. Deploy Monitoring Agents
```bash
cd monitoring-agent
mvn clean compile

# Start Agent 1
java -cp "target/classes:lib/gson.jar" com.guardiansOTG.Agent 1 "MacBook-Alpha" &

# Start Agent 2
java -cp "target/classes:lib/gson.jar" com.guardiansOTG.Agent 2 "PC-Beta" &
```
3. Start the Web Dashboard
```bash
cd monitoring-ui/web
npm install
npm run dev
```

Open [http://localhost:5173](http://localhost:5173) in your browser.

