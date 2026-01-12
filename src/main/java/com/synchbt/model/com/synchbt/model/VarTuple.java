package com.synchbt.model;

public class VarTuple {
    private int i;
    private int j;
    
    public VarTuple(int i, int j) {
        this.i = i;
        this.j = j;
    }
    
    public int getI() { return i; }
    public int getJ() { return j; }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        VarTuple varTuple = (VarTuple) obj;
        return (i == varTuple.i && j == varTuple.j) || 
               (i == varTuple.j && j == varTuple.i);
    }
    
    @Override
    public int hashCode() {
        return i * 31 + j;
    }
}