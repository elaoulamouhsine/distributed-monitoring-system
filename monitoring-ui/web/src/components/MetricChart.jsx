// src/components/MetricChart.jsx
import React, { useState, useEffect } from 'react';
import { 
    LineChart, Line, XAxis, YAxis, Tooltip,
    Legend, CartesianGrid, ResponsiveContainer 
} from 'recharts';
import { fetchHistory } from '../services/api';

export default function MetricChart({ agentId }) {
    const [data, setData] = useState([]);

    useEffect(() => {
        if (!agentId) return;

        // Move loadData INSIDE the useEffect to avoid dependency issues
        async function loadData() {
            try {
                const history = await fetchHistory(agentId);
                const recent = history.slice(-50).map(m => {
                    
                    // Calculate RAM %
                    let ramPct = 0;
                    if (m.totalMemory > 0 && m.totalMemory >= m.freeMemory) {
                        ramPct = ((m.totalMemory - m.freeMemory) / m.totalMemory) * 100;
                    }

                    // Calculate Disk %
                    let diskPct = 0;
                    if (m.totalDisk > 0 && m.totalDisk >= m.freeDisk) {
                        diskPct = ((m.totalDisk - m.freeDisk) / m.totalDisk) * 100;
                    }
                    const rawCpu = parseFloat(m.cpuUsage) || 0;
                    return {
                        time: new Date(m.timestamp).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'}),
                        cpu: parseFloat((rawCpu * 100).toFixed(1)),
                        memory: parseFloat(ramPct.toFixed(1)),
                        disk: parseFloat(diskPct.toFixed(1)),
                    };
                });
                setData(recent);
            } catch (err) {
                console.error('ERROR_LOADING_HISTORY:', err);
            }
        }

        // Initial load
        loadData();
        
        // Polling interval
        const interval = setInterval(loadData, 5000);
        
        // Cleanup interval on unmount or agentId change
        return () => clearInterval(interval);
    }, [agentId]); // Depend on agentId so it resets if you switch agents

    return (
        <div className="window">
            <div className="window-header">ANALYSIS_VIEW: AGENT_{agentId}</div>
            <div className="window-content" style={{ backgroundColor: '#fff', padding: '15px' }}>
                <h3 style={chartTitle}>CORE_METRICS_TELEMETRY</h3>
                <ResponsiveContainer width='100%' height={250}>
                    <LineChart data={data}>
                        {/* High contrast grid: solid black or grey lines */}
                        <CartesianGrid stroke="#000" strokeDasharray="1 4" vertical={false} />
                        
                        <XAxis 
                            dataKey='time' 
                            tick={{ fontSize: 10, fontFamily: 'monospace', fill: '#000' }} 
                            axisLine={{ stroke: '#000' }}
                        />
                        <YAxis 
                            domain={[0, 100]} 
                            unit='%' 
                            tick={{ fontSize: 10, fontFamily: 'monospace', fill: '#000' }}
                            axisLine={{ stroke: '#000' }}
                        />
                        
                        <Tooltip contentStyle={tooltipStyle} cursor={{ stroke: '#000', strokeWidth: 1 }} />
                        <Legend wrapperStyle={{ paddingTop: '10px', fontSize: '10px', fontWeight: 'bold' }} />
                        
                        {/* Using sharp steps instead of monotone curves for that retro feel */}
                        <Line 
                            type='stepAfter' 
                            dataKey='cpu'
                            stroke='#444'       /* Slightly lighter than pure black */
                            strokeWidth={3}     /* Thicker line */
                            name='CPU_UTIL' 
                            dot={false} 
                        />
                        <Line type='stepAfter' dataKey='memory'
                              stroke='#808080' strokeWidth={2} strokeDasharray="5 5" name='MEM_UTIL' dot={false} />
                        <Line type='stepAfter' dataKey='disk'
                              stroke='#000' strokeWidth={1} strokeDasharray="2 2" name='DSK_UTIL' dot={false} />
                    </LineChart>
                </ResponsiveContainer>
            </div>
        </div>
    );
}

const chartTitle = {
    color: '#000',
    fontSize: '14px',
    fontWeight: 'bold',
    borderBottom: '2px solid #000',
    paddingBottom: '5px',
    marginBottom: '15px',
    fontFamily: '"Geneva", "Chicago", monospace'
};

const tooltipStyle = {
    backgroundColor: '#fff',
    border: '2px solid #000',
    borderRadius: '0px',
    fontFamily: 'monospace',
    fontSize: '11px',
    color: '#000'
};