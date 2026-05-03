import React, { useState, useEffect } from 'react';
import './App.css';

// Import your retro components
import AgentTable from './components/AgentTable';
import AlertPanel from './components/AlertPanel';
import MetricChart from './components/MetricChart';

const App = () => {
    const [agents, setAgents] = useState([]);
    const [alerts, setAlerts] = useState([]);
    const [selectedAgentId, setSelectedAgentId] = useState(null);
    const [lastSync, setLastSync] = useState(new Date());

    const fetchData = async () => {
        try {
            const agentsRes = await fetch('http://localhost:8080/api/agents');
            const agentsData = await agentsRes.json();
            
            const agentsWithMetrics = await Promise.all(agentsData.map(async (agent) => {
                const historyRes = await fetch(`http://localhost:8080/api/history?agentId=${agent.id}`);
                const historyData = await historyRes.json();
                const latest = historyData.length > 0 ? historyData[historyData.length - 1] : null;
                
                // Safely calculate metrics using the new API fields
                let memPct = 0, diskPct = 0, cpuPct = 0;
                
                if (latest) {
                    const totalMem = latest.totalMemory || 1;
                    const totalDsk = latest.totalDisk || 1;
                    
                    memPct = Math.max(0, ((totalMem - latest.freeMemory) / totalMem) * 100);
                    diskPct = Math.max(0, ((totalDsk - latest.freeDisk) / totalDsk) * 100);
                    cpuPct = latest.cpuUsage * 100;
                }
                
                return {
                    ...agent,
                    idAgent: agent.id,
                    triggerMetrics: latest ? {
                        cpuUsage: cpuPct,
                        memoryUsage: memPct, 
                        diskUsage: diskPct
                    } : null
                };
            }));
            
            setAgents(agentsWithMetrics);

            const alertsRes = await fetch('http://localhost:8080/api/alerts');
            const alertsData = await alertsRes.json();
            
            const formattedAlerts = alertsData.map(a => ({
                ...a,
                alertId: a.timestamp + a.agentId, 
                alertTimestamp: new Date(a.timestamp).getTime(),
                level: a.message.includes("CRITICAL") ? "CRITICAL" : "WARNING"
            }));
            setAlerts(formattedAlerts);
            
            setLastSync(new Date());
        } catch (err) {
            console.error("COMMUNICATION_ERROR: LINK TO JAVA SERVER SEVERED");
        }
    };

    useEffect(() => {
        fetchData();
        const interval = setInterval(fetchData, 2000);
        return () => clearInterval(interval);
    }, []);

    return (
        <div className="desktop" style={mainContainer}>
            {/* --- TOP HEADER BAR --- */}
            <div className="window" style={{ marginBottom: '20px' }}>
                <div className="window-header">GUARDIANSOTG_CENTRAL_COMMAND | V 1.0.4</div>
                <div className="window-content" style={{ display: 'flex', justifyContent: 'space-between', padding: '10px' }}>
                    <span>SYSTEM_STATUS: [ NOMINAL ]</span>
                    <span>LAST_SYNC: {lastSync.toLocaleTimeString()}</span>
                    <span>USER: REX</span>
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

// Added wrapper to squeeze the content and create empty side margins
const mainContainer = {
    maxWidth: '1400px', 
    margin: '0 auto',   
    padding: '40px 5vw' 
};

const layoutGrid = {
    display: 'grid',
    gridTemplateColumns: '1fr 1fr',
    gap: '30px',
    alignItems: 'start'
};

const leftCol = {
    display: 'flex',
    flexDirection: 'column'
};

const rightCol = {
    position: 'sticky',
    top: '40px'
};

export default App;