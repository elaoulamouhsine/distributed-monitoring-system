// src/components/MetricChart.jsx
import React, { useState, useEffect } from 'react';
import { LineChart, Line, XAxis, YAxis, Tooltip,
         Legend, CartesianGrid, ResponsiveContainer } from 'recharts';
import { fetchHistory } from '../services/api';

export default function MetricChart({ agentId }) {
    const [data, setData] = useState([]);

    useEffect(() => {
        if (!agentId) return;
        loadData();
        const interval = setInterval(loadData, 5000);
        return () => clearInterval(interval);
    }, [agentId]);

    async function loadData() {
        try {
            const history = await fetchHistory(agentId);
            const recent = history.slice(-50).map(m => ({
                time: new Date(m.timestamp).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'}),
                cpu: parseFloat(m.cpuUsage.toFixed(1)),
                // Assuming your metrics object has these values or logic
                memory: m.freeMemory ? parseFloat(((16000 - m.freeMemory) / 16000 * 100).toFixed(1)) : 0,
                disk: m.freeDisk ? parseFloat(((100000 - m.freeDisk) / 100000 * 100).toFixed(1)) : 0,
            }));
            setData(recent);
        } catch (err) {
            console.error('ERROR_LOADING_HISTORY:', err);
        }
    }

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
                        <Line type='stepAfter' dataKey='cpu'
                              stroke='#000' strokeWidth={2} name='CPU_UTIL' dot={false} />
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