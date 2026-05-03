package com.guardiansOTG.server;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.guardiansOTG.Agent;
import com.guardiansOTG.SystemMetrics;
import com.guardiansOTG.manager.AgentsManager;
import com.guardiansOTG.manager.AlertInfo;
import com.guardiansOTG.manager.MetricsHistory;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

public class APIServer {

    private int port;
    private AgentsManager manager;
    private HttpServer httpServer;

    public APIServer(int port, AgentsManager manager) {
        this.port = port;
        this.manager = manager;
    }

    public void start() throws IOException {
        httpServer = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        
        // CORS handler wrapper
        httpServer.createContext("/api/agents", exchange -> {
        addCorsHeaders(exchange);
        
        // Gérer le Pre-flight (OPTIONS)
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            // Envoyer 204 (No Content) ou 200 (OK) pour valider le CORS
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }

        // Gérer la requête réelle
        if ("GET".equals(exchange.getRequestMethod())) {
            handleGetAgents(exchange);
        } else {
            exchange.sendResponseHeaders(405, 0);
            exchange.close();
        }
    });

        httpServer.createContext("/api/alerts", exchange -> {
            addCorsHeaders(exchange);
            
            // Gestion du Pre-flight CORS
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }

            if ("GET".equals(exchange.getRequestMethod())) {
                handleGetAlerts(exchange);
            } else {
                exchange.sendResponseHeaders(405, 0);
                exchange.close();
            }
        });

        httpServer.createContext("/api/history", exchange -> {
            addCorsHeaders(exchange);
            
            // Gestion du Pre-flight CORS
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }

            if ("GET".equals(exchange.getRequestMethod())) {
                handleGetHistory(exchange);
            } else {
                exchange.sendResponseHeaders(405, 0);
                exchange.close();
            }
        });

        httpServer.setExecutor(null);
        httpServer.start();
        System.out.println("[API SERVER] HTTP REST server started on port " + port);
    }

    public void stop() {
        if (httpServer != null) {
            httpServer.stop(0);
            System.out.println("[API SERVER] HTTP server stopped");
        }
    }

    private void addCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
        exchange.getResponseHeaders().add("Content-Type", "application/json");
    }

    private void handleGetAgents(HttpExchange exchange) throws IOException {
        List<Agent> agents = manager.getAllAgents();
        StringBuilder json = new StringBuilder("[");
        
        for (int i = 0; i < agents.size(); i++) {
            Agent agent = agents.get(i);
            json.append("{")
                .append("\"id\":").append(agent.getIdAgent()).append(",")
                .append("\"name\":\"").append(escapeJson(agent.getNameAgent())).append("\",")
                .append("\"state\":\"").append(agent.getState()).append("\"")
                .append("}");
            if (i < agents.size() - 1) json.append(",");
        }
        json.append("]");

        byte[] response = json.toString().getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, response.length);
        OutputStream os = exchange.getResponseBody();
        os.write(response);
        os.close();
    }

    private void handleGetAlerts(HttpExchange exchange) throws IOException {
        List<Agent> agents = manager.getAllAgents();
        StringBuilder json = new StringBuilder("[");
        
        boolean first = true;
        for (Agent agent : agents) {
            List<AlertInfo> alerts = manager.getAgentAlerts(agent.getIdAgent());
            for (AlertInfo alert : alerts) {
                if (!first) json.append(",");
                first = false;
                json.append("{")
                    .append("\"agentId\":").append(alert.getIdAgent()).append(",")
                    .append("\"message\":\"").append(escapeJson(alert.getMessage())).append("\",")
                    .append("\"timestamp\":\"").append(alert.getAlertTimestamp()).append("\"")
                    .append("}");
            }
        }
        json.append("]");

        byte[] response = json.toString().getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, response.length);
        OutputStream os = exchange.getResponseBody();
        os.write(response);
        os.close();
    }

    private void handleGetHistory(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getQuery();
        int agentId = -1;
        
        if (query != null) {
            String[] params = query.split("&");
            for (String param : params) {
                if (param.startsWith("agentId=")) {
                    try {
                        agentId = Integer.parseInt(param.substring(8));
                    } catch (NumberFormatException e) {
                        // Invalid ID
                    }
                }
            }
        }

        StringBuilder json = new StringBuilder("[");
    
    if (agentId != -1) {
        MetricsHistory history = manager.getAgentMetricsHistory(agentId);
        if (history != null) {
            List<SystemMetrics> metrics = history.getFullHistory();
            for (int i = 0; i < metrics.size(); i++) {
                SystemMetrics metric = metrics.get(i);
                
                // IMPORTANT: Use Locale.US to prevent String.format from outputting commas (e.g., 0,31) 
                // which breaks JSON formatting.
                String cpuStr = String.format(java.util.Locale.US, "%.2f", metric.getCpuUsage());
                
                json.append("{")
                    .append("\"timestamp\":\"").append(metric.getTimestamp()).append("\",")
                    .append("\"cpuUsage\":").append(cpuStr).append(",")
                    .append("\"totalMemory\":").append(metric.getTotalMemory()).append(",")
                    .append("\"freeMemory\":").append(metric.getFreeMemory()).append(",")
                    .append("\"totalDisk\":").append(metric.getTotalDisk()).append(",")
                    .append("\"freeDisk\":").append(metric.getFreeDisk())
                    .append("}");
                    
                if (i < metrics.size() - 1) json.append(",");
            }
        }
    }
    json.append("]");

        byte[] response = json.toString().getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, response.length);
        OutputStream os = exchange.getResponseBody();
        os.write(response);
        os.close();
    }

    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
}
