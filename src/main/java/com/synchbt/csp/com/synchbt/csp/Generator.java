package com.synchbt.csp;

import com.synchbt.model.VarTuple;
import com.synchbt.model.ConsTable;
import java.util.HashMap;
import java.util.Map;

public class Generator {
    private int numberOfAgents;
    private int domainSize;
    private double p1; // Probability of constraint between two agents
    private double p2; // Probability that a constraint pair is forbidden
    
    public Generator(int numberOfAgents, int domainSize, double p1, double p2) {
        this.numberOfAgents = numberOfAgents;
        this.domainSize = domainSize;
        this.p1 = p1;
        this.p2 = p2;
    }
    
    public CSP generateRandomCSP() {
        Map<VarTuple, ConsTable> constraintTables = new HashMap<>();
        
        // Create constraints based on p1
        for (int i = 1; i <= numberOfAgents; i++) {
            for (int j = i + 1; j <= numberOfAgents; j++) {
                if (Math.random() < p1) {
                    VarTuple tuple = new VarTuple(i, j);
                    ConsTable table = new ConsTable(domainSize, p2);
                    constraintTables.put(tuple, table);
                }
            }
        }
        
        return new CSP(constraintTables, domainSize, numberOfAgents);
    }
    
    // Generate a CSP with guaranteed solution (for testing)
    public CSP generateSolvableCSP() {
        Map<VarTuple, ConsTable> constraintTables = new HashMap<>();
        
        // Create constraints where all values are allowed (p2 = 0)
        for (int i = 1; i <= numberOfAgents; i++) {
            for (int j = i + 1; j <= numberOfAgents; j++) {
                if (Math.random() < p1) {
                    VarTuple tuple = new VarTuple(i, j);
                    ConsTable table = new ConsTable(domainSize, 0.0); // No forbidden pairs
                    constraintTables.put(tuple, table);
                }
            }
        }
        
        return new CSP(constraintTables, domainSize, numberOfAgents);
    }
}