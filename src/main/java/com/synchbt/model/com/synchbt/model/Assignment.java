package com.synchbt.model;

public class Assignment {
    private int agentId;
    private int value;
    
    public Assignment(int agentId, int value) {
        this.agentId = agentId;
        this.value = value;
    }
    
    public int getAgentId() { return agentId; }
    public int getValue() { return value; }
    
    @Override
    public String toString() {
        return "<Agent " + agentId + " = " + value + ">";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Assignment that = (Assignment) obj;
        return agentId == that.agentId && value == that.value;
    }
    
    @Override
    public int hashCode() {
        return 31 * agentId + value;
    }
}