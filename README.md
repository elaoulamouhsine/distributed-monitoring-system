# Distributed Monitoring System

### Architecture

- Monitoring Agent (Java): Lightweight process that collects CPU, Memory, and Disk telemetry.

- Central Server (Java): Multi-threaded coordinator handling UDP/TCP streams and serving a REST API on port 8080.

- Web Console (React): A high-contrast dashboard for real-time visualization.

### How to Use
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