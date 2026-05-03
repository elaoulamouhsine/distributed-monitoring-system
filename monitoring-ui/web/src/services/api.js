const BASE_URL = '/api';
export async function fetchAgents() {
    const res = await fetch(`${BASE_URL}/agents`);
    if (!res.ok) throw new Error('Erreur serveur agents');
    return res.json();
}

// Récupère la liste des alertes
export async function fetchAlerts() {
    const res = await fetch(`${BASE_URL}/alerts`);
    if (!res.ok) throw new Error('Erreur serveur alerts');
    return res.json();
}

// Récupère l'historique d'un agent
export async function fetchHistory(agentId) {
    const res = await fetch(`${BASE_URL}/history?agentId=${agentId}`);
    if (!res.ok) throw new Error('Erreur serveur history');
    return res.json();
}
