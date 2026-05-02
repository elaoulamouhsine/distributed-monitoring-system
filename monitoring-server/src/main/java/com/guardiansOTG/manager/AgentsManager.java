package com.guardiansOTG.manager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.guardiansOTG.SystemMetrics;
import com.guardiansOTG.Agent;

public class AgentsManager {

    private Map<Integer, Agent> agents;
    private Map<Integer, List<AlertInfo>> alerts;
    private Map<Integer, MetricsHistory> history;

    public AgentsManager() {
        this.agents = new HashMap<>();
        this.alerts = new HashMap<>();
        this.history = new HashMap<>();
    }

    public synchronized void registerAgent(Agent agent) {
        int id = agent.getIdAgent();
        agent.setState("REGISTERED");
        this.agents.put(id, agent);
        this.alerts.putIfAbsent(id, new ArrayList<>());
        this.history.putIfAbsent(id, new MetricsHistory());
        System.out.println("[AgentsManager] Agent registered : " + agent.getNameAgent());
    }

    public synchronized void unregisterAgent(int idAgent) {
        if (this.agents.containsKey(idAgent)) {
            this.agents.remove(idAgent);
            System.out.println("[AgentsManager] Agent unregistered : " + idAgent);
        }
    }

    public synchronized Agent getAgent(int idAgent) {
        return this.agents.get(idAgent);
    }

    public synchronized List<Agent> getAllAgents() {
        return new ArrayList<>(this.agents.values());
    }

    public synchronized void updateMetrics(int idAgent, SystemMetrics metric) {
        if (!this.agents.containsKey(idAgent)) {
            Agent newAgent = new Agent(idAgent, "Agent " + idAgent);            
            registerAgent(newAgent);
            }
        this.history.get(idAgent).addMetric(metric);
        long ramMo = metric.getFreeMemory() / (1024 * 1024);
        long diskMo = metric.getFreeDisk() / (1024 * 1024);
        double cpuUsage = metric.getCpuUsage() * 100; 

        System.out.println(String.format("📊 [Agent %d] Received metrics : CPU: %.2f%% | RAM Libre: %d Mo | Disque Libre: %d Mo", 
                           idAgent, cpuUsage, ramMo, diskMo));
    }

    public synchronized MetricsHistory getAgentMetricsHistory(int idAgent) {
        return this.history.get(idAgent);
    }

    public synchronized void addAlert(int idAgent, AlertInfo alertInfo) {
        if (!this.agents.containsKey(idAgent)) {
            Agent newAgent = new Agent(idAgent, "Agent " + idAgent);            
            registerAgent(newAgent);
            }
        this.alerts.get(idAgent).add(alertInfo);
    }

    public synchronized List<AlertInfo> getAgentAlerts(int idAgent) {
        return this.alerts.getOrDefault(idAgent, new ArrayList<>());
    }
}