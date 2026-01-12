package com.synchbt.messages;

import java.util.List;
import com.synchbt.model.Assignment;

public class SolutionMessage implements Message {
    private List<Assignment> solution;
    
    public SolutionMessage(List<Assignment> solution) {
        this.solution = solution;
    }
    
    public List<Assignment> getSolution() { return solution; }
}