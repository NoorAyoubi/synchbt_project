package com.synchbt.messages;

import com.synchbt.model.Assignment;
import java.util.ArrayList;
import java.util.List;

public class CPAMessage implements Message {
    private List<Assignment> assignments;
    private boolean isBacktrack;
    private int nextAgentId;
    
    // Performance counters
    private int constraintChecks;
    private int assignmentsCount;
    private int backtracksCount;
    
    public CPAMessage() {
        this.assignments = new ArrayList<>();
        this.isBacktrack = false;
        this.constraintChecks = 0;
        this.assignmentsCount = 0;
        this.backtracksCount = 0;
    }
    
    // Getters and setters
    public List<Assignment> getAssignments() { return assignments; }
    public void setAssignments(List<Assignment> assignments) { this.assignments = assignments; }
    
    public boolean isBacktrack() { return isBacktrack; }
    public void setBacktrack(boolean backtrack) { isBacktrack = backtrack; }
    
    public int getNextAgentId() { return nextAgentId; }
    public void setNextAgentId(int nextAgentId) { this.nextAgentId = nextAgentId; }
    
    // Performance counters methods
    public int getConstraintChecks() { return constraintChecks; }
    public int getAssignmentsCount() { return assignmentsCount; }
    public int getBacktracksCount() { return backtracksCount; }
    
    public void incrementConstraintChecks(int count) { constraintChecks += count; }
    public void incrementAssignments() { assignmentsCount++; }
    public void incrementBacktracks() { backtracksCount++; }
    
    public void addAssignment(Assignment assignment) {
        assignments.add(assignment);
    }
    
    public void removeLastAssignment() {
        if (!assignments.isEmpty()) {
            assignments.remove(assignments.size() - 1);
        }
    }
    
    public Assignment getLastAssignment() {
        if (assignments.isEmpty()) return null;
        return assignments.get(assignments.size() - 1);
    }
    
    public boolean containsAssignmentForAgent(int agentId) {
        for (Assignment a : assignments) {
            if (a.getAgentId() == agentId) return true;
        }
        return false;
    }
}