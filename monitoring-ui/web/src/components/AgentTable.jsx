// src/components/AgentTable.jsx
import React from 'react';

// Retro style status indicator
function getStatusMark(state) {
    if (state === 'ONLINE')   return '[ OK ]';
    if (state === 'WARNING')  return '[ ! ]';
    if (state === 'CRITICAL') return '[ X ]';
    return '[ - ]'; // OFFLINE
}

export default function AgentTable({ agents, onSelect }) {
    if (!agents || agents.length === 0) {
        return <p style={{ color: '#000', padding: '10px', border: '1px solid #000' }}>
                 WAITING FOR SYSTEM CONNECTION...
               </p>;
    }

    return (
        <div className="window">
            <div className="window-header">CONNECTED AGENTS INVENTORY</div>
            <div className="window-content" style={{ padding: '0' }}>
                <table style={tableStyle}>
                    <thead>
                        <tr style={headerRow}>
                            <th style={th}>AGENT ID</th>
                            <th style={th}>STATUS</th>
                            <th style={th}>CPU %</th>
                            <th style={th}>RAM %</th>
                            <th style={th}>DISK %</th>
                            <th style={th}>COMMAND</th>
                        </tr>
                    </thead>
                    <tbody>
                        {agents.map((agent, i) => (
                            <tr key={agent.idAgent} style={rowStyle}>
                                <td style={td}>{agent.idAgent}</td>
                                <td style={td}>
                                    <span style={{ fontWeight: 'bold' }}>
                                        {getStatusMark(agent.state)} {agent.state}
                                    </span>
                                </td>
                                <td style={td}>{agent.triggerMetrics?.cpuUsage?.toFixed(1) ?? '0.0'}</td>
                                <td style={td}>{agent.triggerMetrics?.memoryUsage?.toFixed(1) ?? '0.0'}</td>
                                <td style={td}>{agent.triggerMetrics?.diskUsage?.toFixed(1) ?? '0.0'}</td>
                                <td style={td}>
                                    <button 
                                        onClick={() => onSelect(agent.idAgent)}
                                        style={retroButton}>
                                        VIEW_CHART
                                    </button>
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>
        </div>
    );
}

// Retro CSS objects
const tableStyle = {
    width: '100%',
    borderCollapse: 'collapse',
    backgroundColor: '#fff',
    fontFamily: '"Geneva", "Chicago", monospace',
    fontSize: '12px'
};

const headerRow = {
    background: '#000',
    color: '#fff'
};

const th = {
    padding: '6px',
    textAlign: 'left',
    border: '1px solid #000',
    fontWeight: 'bold',
    textTransform: 'uppercase'
};

const td = {
    padding: '6px',
    border: '1px solid #000',
    textAlign: 'left'
};

const rowStyle = {
    backgroundColor: '#fff'
};

const retroButton = {
    cursor: 'pointer',
    padding: '2px 8px',
    backgroundColor: '#fff',
    border: '1px solid #000',
    boxShadow: '1px 1px 0px #000',
    fontFamily: 'inherit',
    fontSize: '10px',
    fontWeight: 'bold',
    textTransform: 'uppercase'
};