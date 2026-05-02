package com.guardiansOTG.network;

import com.guardiansOTG.manager.AgentsManager;
import com.guardiansOTG.manager.AlertInfo;
import com.guardiansOTG.SystemMetrics;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Socket;
import java.time.Instant;

public class TCPHandler implements Runnable {

    private Socket clientSocket;
    private AgentsManager manager;

    public TCPHandler(Socket socket, AgentsManager manager) {
        this.clientSocket = socket;
        this.manager = manager;
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))) {            
            String message = in.readLine();
            if (message != null && message.startsWith("ALERTE CRITIQUE : ")) {
                String jsonPart = message.substring("ALERTE CRITIQUE : ".length()).trim();                
                processAlertData(jsonPart);
            }

        } catch (Exception e) {
            System.err.println("[TCP Handler] Error with data format : " + e.getMessage());
        } finally {
            try {
                if (clientSocket != null && !clientSocket.isClosed()) {
                    clientSocket.close();
                }
            } catch (Exception e) {
                System.err.println("[TCP Handler] Error during socket closing : " + e.getMessage());
            }
        }
    }

    private void processAlertData(String dataStr) {
        try {
            String cleanData = dataStr.replaceAll("[{}\"\\s]", "");
            String[] pairs = cleanData.split(",");
            SystemMetrics metrics = new SystemMetrics();
            int idAgent = -1;
            for (String pair : pairs) {
                int separator = pair.indexOf(':');
                if (separator == -1) continue;

                String key = pair.substring(0, separator);
                String value = pair.substring(separator + 1);

                switch (key) {
                    case "idAgent":
                        idAgent = Integer.parseInt(value);
                        metrics.setIdAgent(idAgent);
                        break;
                    case "cpuUsage":
                        metrics.setCpuUsage(Double.parseDouble(value.replace(",", ".")));
                        break;
                    case "freeMemory":
                        metrics.setFreeMemory(Long.parseLong(value));
                        break;
                    case "freeDisk":
                        metrics.setFreeDisk(Long.parseLong(value));
                        break;
                    case "timestamp":
                        metrics.setTimestamp(Instant.parse(value));
                        break;
                }
            }

            if (this.manager != null && idAgent != -1) {
                System.out.println("[ALERT] Received from agent : " + idAgent);
                
                String message = "Problem in either RAM or disk space usage";
                if (metrics.getCpuUsage() > 0.90) {
                    message = "High CPU usage (" + (metrics.getCpuUsage() * 100) + "%)";
                }
                AlertInfo newAlert = new AlertInfo(idAgent, metrics, message);                
                this.manager.addAlert(idAgent, newAlert);
            }

        } catch (Exception e) {
            System.err.println("[TCP Handler] Incorrect data format " + dataStr);
        }
    }
}