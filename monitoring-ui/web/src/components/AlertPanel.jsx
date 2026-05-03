// src/components/AlertPanel.jsx
import React from 'react';

export default function AlertPanel({ alerts }) {
    if (!alerts || alerts.length === 0) {
        return (
            <div style={emptyState}>
                [ STATUS: NOMINAL ] - NO ACTIVE ALERTS DETECTED
            </div>
        );
    }

    // Sort by timestamp (most recent first)
    const sorted = [...alerts].sort((a, b) => b.alertTimestamp - a.alertTimestamp);

    return (
        <div className="window">
            <div className="window-header">SYSTEM_ALERTS_LOG</div>
            <div className="window-content" style={{ backgroundColor: '#e0e0e0', padding: '10px' }}>
                {sorted.map(alert => (
                    <div key={alert.alertId} style={{
                        ...alertBox,
                        borderWidth: alert.level === 'CRITICAL' ? '3px' : '1px',
                    }}>
                        <div style={alertHeader}>
                            <span style={levelIndicator}>
                                {alert.level === 'CRITICAL' ? '!!! CRITICAL !!!' : '[ WARNING ]'}
                            </span>
                            <span style={agentTag}>SOURCE_ID: {alert.agentId}</span>
                        </div>
                        
                        <p style={messageText}>{alert.message.toUpperCase()}</p>
                        
                        <div style={timestampStyle}>
                            LOG_TIME: {new Date(alert.alertTimestamp).toLocaleString().toUpperCase()}
                        </div>
                    </div>
                ))}
            </div>
        </div>
    );
}

// Retro CSS Objects
const emptyState = {
    padding: '15px',
    border: '1px solid #000',
    backgroundColor: '#fff',
    color: '#000',
    fontWeight: 'bold',
    fontFamily: '"Geneva", "Chicago", monospace',
    textAlign: 'center'
};

const alertBox = {
    backgroundColor: '#fff',
    border: '1px solid #000',
    padding: '10px',
    marginBottom: '10px',
    boxShadow: '2px 2px 0px #000',
};

const alertHeader = {
    display: 'flex',
    justifyContent: 'space-between',
    borderBottom: '1px solid #000',
    paddingBottom: '4px',
    marginBottom: '6px'
};

const levelIndicator = {
    fontWeight: '900',
    fontSize: '12px',
    textTransform: 'uppercase'
};

const agentTag = {
    fontSize: '10px',
    backgroundColor: '#000',
    color: '#fff',
    padding: '0 4px'
};

const messageText = {
    margin: '8px 0',
    fontSize: '13px',
    lineHeight: '1.4',
    fontFamily: 'inherit'
};

const timestampStyle = {
    fontSize: '9px',
    color: '#000',
    textAlign: 'right',
    borderTop: '1px dotted #000',
    paddingTop: '4px'
};