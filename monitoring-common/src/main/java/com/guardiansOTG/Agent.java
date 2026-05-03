package com.guardiansOTG;

import java.net.InetAddress;

public class Agent {
    
    private int idAgent;
    private String nameAgent;
    private InetAddress ipAgent; 
    
    private String state;

    public Agent(int id, String name) {
        this.idAgent = id;
        this.nameAgent = name;
        this.state = "NON_REGISTERED";
    }

    public int getIdAgent() { return idAgent; }
    public String getNameAgent() { return nameAgent; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public InetAddress getIpAgent() { return ipAgent; }
    public void setIpAgent(InetAddress ipAgent) { this.ipAgent = ipAgent; }
}
