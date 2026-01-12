package com.synchbt.csp;

import com.synchbt.model.VarTuple;
import com.synchbt.model.ConsTable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class CSP {
    private Map<VarTuple, ConsTable> constraintTables;
    private int domainSize;
    private int numberOfAgents;
    
    public CSP(Map<VarTuple, ConsTable> constraintTables, int domainSize, int numberOfAgents) {
        this.constraintTables = constraintTables;
        this.domainSize = domainSize;
        this.numberOfAgents = numberOfAgents;
    }
    
    public Map<Integer, ConsTable> getConstraintsForAgent(int agentId) {
        Map<Integer, ConsTable> agentConstraints = new HashMap<>();
        
        for (Map.Entry<VarTuple, ConsTable> entry : constraintTables.entrySet()) {
            VarTuple tuple = entry.getKey();
            if (tuple.getI() == agentId) {
                agentConstraints.put(tuple.getJ(), entry.getValue());
            } else if (tuple.getJ() == agentId) {
                agentConstraints.put(tuple.getI(), entry.getValue());
            }
        }
        
        return agentConstraints;
    }
    
    public Set<Integer> getNeighbors(int agentId) {
        Set<Integer> neighbors = new HashSet<>();
        
        for (VarTuple tuple : constraintTables.keySet()) {
            if (tuple.getI() == agentId) {
                neighbors.add(tuple.getJ());
            } else if (tuple.getJ() == agentId) {
                neighbors.add(tuple.getI());
            }
        }
        
        return neighbors;
    }
    
    public int getDomainSize() { return domainSize; }
    public int getNumberOfAgents() { return numberOfAgents; }
    
    public void print() {
        System.out.println("CSP with " + numberOfAgents + " agents, domain size " + domainSize);
        System.out.println("Number of constraints: " + constraintTables.size());
        
        for (Map.Entry<VarTuple, ConsTable> entry : constraintTables.entrySet()) {
            VarTuple tuple = entry.getKey();
            System.out.println("Constraint between Agent " + tuple.getI() + " and Agent " + tuple.getJ());
        }
    }
}