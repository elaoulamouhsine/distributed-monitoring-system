import React, { useState, useEffect } from 'react';
import './App.css';

// Import your retro components
import AgentTable from './components/AgentTable';
import AlertPanel from './components/AlertPanel';
import MetricChart from './components/MetricChart';

const App = () => {
    // 1. STATE MANAGEMENT
    const [agents, setAgents] = useState([]);
    const [alerts, setAlerts] = useState([]);
    const [selectedAgentId, setSelectedAgentId] = useState(null);
    const [lastSync, setLastSync] = useState(new Date());

    // 2. DATA FETCHING LOGIC
    const fetchData = async () => {
        try {
            // Fetch Agents list
            const agentsRes = await fetch('http://localhost:8080/api/agents');
            const agentsData = await agentsRes.json();
            
            // For each agent, try to fetch its latest metrics to fill the table
            const agentsWithMetrics = await Promise.all(agentsData.map(async (agent) => {
                const historyRes = await fetch(`http://localhost:8080/api/history?agentId=${agent.id}`);
                const historyData = await historyRes.json();
                const latest = historyData.length > 0 ? historyData[historyData.length - 1] : null;
                
                return {
                    ...agent,
                    idAgent: agent.id, // mapping backend 'id' to component 'idAgent'
                    triggerMetrics: latest ? {
                        cpuUsage: latest.cpuUsage,
                        memoryUsage: ((16000 - latest.freeMemory) / 16000) * 100, // example calc
                        diskUsage: ((100000 - latest.freeDisk) / 100000) * 100
                    } : null
                };
            }));
            
            setAgents(agentsWithMetrics);

            // Fetch Alerts
            const alertsRes = await fetch('http://localhost:8080/api/alerts');
            const alertsData = await alertsRes.json();
            // Map backend alert fields to component props if necessary
            const formattedAlerts = alertsData.map(a => ({
                ...a,
                alertId: a.timestamp + a.agentId, // unique key
                alertTimestamp: new Date(a.timestamp).getTime(),
                level: a.message.includes("CRITICAL") ? "CRITICAL" : "WARNING"
            }));
            setAlerts(formattedAlerts);
            
            setLastSync(new Date());
        } catch (err) {
            console.error("COMMUNICATION_ERROR: LINK TO JAVA SERVER SEVERED");
        }
    };

    // 3. POLLING INTERVAL (2 seconds)
    useEffect(() => {
        fetchData();
        const interval = setInterval(fetchData, 2000);
        return () => clearInterval(interval);
    }, []);

    return (
        <div className="desktop">
            {/* --- TOP HEADER BAR --- */}
            <div className="window" style={{ marginBottom: '20px' }}>
                <div className="window-header">LYNCHPIN_CENTRAL_COMMAND | V 1.0.4</div>
                <div className="window-content" style={{ display: 'flex', justifyContent: 'space-between', padding: '10px' }}>
                    <span>SYSTEM_STATUS: [ NOMINAL ]</span>
                    <span>LAST_SYNC: {lastSync.toLocaleTimeString()}</span>
                    <span>USER: ADMIN_MAC</span>
                </div>
            </div>

            {/* --- MAIN LAYOUT GRID --- */}
            <div style={layoutGrid}>
                
                {/* LEFT COLUMN: Table & Alerts */}
                <div style={leftCol}>
                    <section style={{ marginBottom: '20px' }}>
                        <AgentTable 
                            agents={agents} 
                            onSelect={(id) => setSelectedAgentId(id)} 
                        />
                    </section>

                    <section>
                        <AlertPanel alerts={alerts} />
                    </section>
                </div>

                {/* RIGHT COLUMN: Detail Chart */}
                <div style={rightCol}>
                    {selectedAgentId ? (
                        <MetricChart agentId={selectedAgentId} />
                    ) : (
                        <div className="window">
                            <div className="window-header">TELEMETRY_VIEWER</div>
                            <div className="window-content" style={{ textAlign: 'center', padding: '50px 20px', color: '#808080' }}>
                                [ SELECT AN AGENT FROM THE INVENTORY ]<br/>
                                [ TO INITIALIZE REAL-TIME STREAM ]
                            </div>
                        </div>
                    )}
                </div>

            </div>
        </div>
    );
};

// --- STYLES ---
const layoutGrid = {
    display: 'grid',
    gridTemplateColumns: '1fr 1fr',
    gap: '20px',
    alignItems: 'start'
};

const leftCol = {
    display: 'flex',
    flexDirection: 'column'
};

const rightCol = {
    position: 'sticky',
    top: '20px'
};

export default App;