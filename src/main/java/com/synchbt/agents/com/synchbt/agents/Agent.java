package com.synchbt.agents;

import com.synchbt.messages.*;
import com.synchbt.model.Assignment;
import com.synchbt.model.ConsTable;
import com.synchbt.communication.Mailer;
import java.util.*;

public class Agent implements Runnable {
    private final int agentId;
    private final int domainSize;
    private final int totalAgents;
    private final Mailer mailer;
    private final Map<Integer, ConsTable> constraints;
    
    // Required data structures from the assignment
    private int[] currentDomain;      // Remaining values during search
    private int[] originalDomain;     // Original domain values
    private Integer currentValue = null; // Current assignment (null if unassigned)
    private List<Assignment> agentView;  // Copy of assignments from CPA
    private int localCCs = 0;         // Local constraint checks
    private int localAssignments = 0; // Local assignments
    private List<Assignment>[] explanations; // For each value, assignments that ruled it out
    
    private volatile boolean terminated = false;
    
    public Agent(int agentId, Mailer mailer, Map<Integer, ConsTable> constraints, 
                 int totalAgents, int domainSize) {
        this.agentId = agentId;
        this.mailer = mailer;
        this.constraints = constraints;
        this.totalAgents = totalAgents;
        this.domainSize = domainSize;
        
        // Initialize domains
        this.originalDomain = new int[domainSize];
        for (int i = 0; i < domainSize; i++) {
            originalDomain[i] = i;
        }
        resetCurrentDomain();
        
        // Initialize agent view
        this.agentView = new ArrayList<>();
        
        // Initialize explanations
        this.explanations = new List[domainSize];
        for (int i = 0; i < domainSize; i++) {
            explanations[i] = new ArrayList<>();
        }
    }
    
    @Override
    public void run() {
        // Agent 1 starts the search
        if (agentId == 1) {
            startSearch();
        }
    }
        // Main message processing loop
        private Message waitForMessage() {
            while (!terminated) {
                Message msg = mailer.readOne(agentId);
                if (msg != null) return msg;
                
                synchronized (this) {
                    try { wait(10); }  // بدل Thread.sleep
                    catch (InterruptedException e) { break; }
                }
            }
            return null;
        }
    
    private void startSearch() {
        CPAMessage cpa = new CPAMessage();
        
        if (assignValue(cpa)) {
            // Send to next agent
            cpa.setNextAgentId(2);
            mailer.send(2, cpa);
        } else {
            // No value for first agent = no solution
            broadcastNoSolution();
        }
    }
    
    private void processMessage(Message message) {
        if (terminated) return;
        
        if (message instanceof CPAMessage) {
            processCPAMessage((CPAMessage) message);
        } else if (message instanceof SolutionMessage) {
            processSolutionMessage((SolutionMessage) message);
        } else if (message instanceof NoSolutionMessage) {
            terminated = true;
        }
    }
    
    private void processCPAMessage(CPAMessage cpa) {
        if (cpa.isBacktrack() && cpa.getNextAgentId() == agentId) {
            handleBacktrack(cpa);
        } else {
            handleForwardCPA(cpa);
        }
    }
    
    private void handleForwardCPA(CPAMessage cpa) {
        // Update agent view from CPA
        updateAgentView(cpa);
        
        // Try to assign a value
        if (assignValue(cpa)) {
            if (agentId == totalAgents) {
                // Last agent - found complete solution
                broadcastSolution(cpa);
            } else {
                // Send to next agent
                cpa.setNextAgentId(agentId + 1);
                mailer.send(agentId + 1, cpa);
            }
        } else {
            // No consistent value - backtrack
            handleNoValueFound(cpa);
        }
    }
    
    private void handleBacktrack(CPAMessage cpa) {
        // Remove my assignment from CPA
        cpa.removeLastAssignment();
        cpa.incrementBacktracks();
        currentValue = null;
        
        // Reset current domain and clear explanations for backtracked value
        resetCurrentDomain();
        
        // Try to assign a new value
        if (assignValue(cpa)) {
            // Found new value - continue forward
            cpa.setBacktrack(false);
            cpa.setNextAgentId(agentId + 1);
            mailer.send(agentId + 1, cpa);
        } else {
            // No more values - backtrack further
            handleNoValueFound(cpa);
        }
    }
    
    private boolean assignValue(CPAMessage cpa) {
        for (int i = 0; i < currentDomain.length; i++) {
            int value = currentDomain[i];
            if (value == -1) continue; // Value removed
            
            cpa.incrementAssignments();
            localAssignments++;
            
            // Check constraints with all previous assignments
            boolean consistent = true;
            int constraintChecks = 0;
            
            for (Assignment otherAssignment : agentView) {
                constraintChecks++;
                localCCs++;
                
                ConsTable constraintTable = constraints.get(otherAssignment.getAgentId());
                if (constraintTable != null) {
                    if (!constraintTable.check(value, otherAssignment.getValue())) {
                        consistent = false;
                        // Record explanation for this conflict
                        explanations[value].add(otherAssignment);
                        break;
                    }
                }
            }
            
            cpa.incrementConstraintChecks(constraintChecks);
            
            if (consistent) {
                // Found consistent value
                currentValue = value;
                currentDomain[i] = -1; // Mark as used
                cpa.addAssignment(new Assignment(agentId, value));
                return true;
            }
        }
        
        return false;
    }
    
    private void handleNoValueFound(CPAMessage cpa) {
        cpa.incrementBacktracks();
        
        if (agentId == 1) {
            // First agent has no values - no solution exists
            broadcastNoSolution();
        } else {
            // Send backtrack to previous agent
            cpa.setBacktrack(true);
            cpa.setNextAgentId(agentId - 1);
            mailer.send(agentId - 1, cpa);
        }
    }
    
    private void updateAgentView(CPAMessage cpa) {
        agentView.clear();
        for (Assignment a : cpa.getAssignments()) {
            agentView.add(new Assignment(a.getAgentId(), a.getValue()));
        }
    }
    
    private void resetCurrentDomain() {
        currentDomain = Arrays.copyOf(originalDomain, domainSize);
    }
    
    private void broadcastSolution(CPAMessage solutionCPA) {
        SolutionMessage solutionMsg = new SolutionMessage(new ArrayList<>(solutionCPA.getAssignments()));
        
        // Send solution to all other agents
        for (int i = 1; i <= totalAgents; i++) {
            if (i != agentId) {
                mailer.send(i, solutionMsg);
            }
        }
        
        // Print results (only Agent 1)
        if (agentId == 1) {
            printResults(solutionCPA);
        }
        
        terminated = true;
    }
    
    private void broadcastNoSolution() {
        NoSolutionMessage noSolutionMsg = new NoSolutionMessage();
        
        // Send no-solution to all other agents
        for (int i = 1; i <= totalAgents; i++) {
            if (i != agentId) {
                mailer.send(i, noSolutionMsg);
            }
        }
        
        if (agentId == 1) {
            System.out.println("NO SOLUTION FOUND");
        }
        
        terminated = true;
    }
    
    private void processSolutionMessage(SolutionMessage solutionMsg) {
        if (!terminated && agentId == 1) {
            System.out.println("\nSolution received:");
            for (Assignment a : solutionMsg.getSolution()) {
                System.out.println("Agent " + a.getAgentId() + " = " + a.getValue());
            }
        }
        terminated = true;
    }
    
    private void printResults(CPAMessage cpa) {
        System.out.println("\n=== SYNCHBT SEARCH RESULTS ===");
        System.out.println(cpa.getAssignmentsCount() + " assignments");
        System.out.println(cpa.getBacktracksCount() + " backtracks");
        System.out.println(cpa.getConstraintChecks() + " constraint checks");
        
        if (!cpa.getAssignments().isEmpty()) {
            System.out.println("\nSolution found:");
            for (Assignment a : cpa.getAssignments()) {
                System.out.println("Agent " + a.getAgentId() + " = " + a.getValue());
            }
            
            // Verify solution
            if (verifySolution(cpa.getAssignments())) {
                System.out.println("✓ Solution verified");
            } else {
                System.out.println("✗ Solution verification failed");
            }
        }
    }
    
    private boolean verifySolution(List<Assignment> solution) {
        // Check all agents have assignments
        if (solution.size() != totalAgents) {
            System.out.println("ERROR: Not all agents have assignments");
            return false;
        }
        
        // Check all values are within domain
        for (Assignment a : solution) {
            if (a.getValue() < 0 || a.getValue() >= domainSize) {
                System.out.println("ERROR: Agent " + a.getAgentId() + 
                                 " has invalid value: " + a.getValue());
                return false;
            }
        }
        
        // Check all constraints
        for (Assignment a1 : solution) {
            for (Assignment a2 : solution) {
                if (a1.getAgentId() < a2.getAgentId()) {
                    ConsTable table = constraints.get(a2.getAgentId());
                    if (table != null) {
                        if (!table.check(a1.getValue(), a2.getValue())) {
                            System.out.println("ERROR: Constraint violation between Agents " +
                                             a1.getAgentId() + " and " + a2.getAgentId());
                            return false;
                        }
                    }
                }
            }
        }
        
        return true;
    }
    
    // Getters for testing
    public int getLocalCCs() { return localCCs; }
    public int getLocalAssignments() { return localAssignments; }
    public Integer getCurrentValue() { return currentValue; }
}