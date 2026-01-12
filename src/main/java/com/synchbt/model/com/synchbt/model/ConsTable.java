package com.synchbt.model;

public class ConsTable {
    private boolean[][] table;
    
    public ConsTable(int domainSize, double p2) {
        table = new boolean[domainSize][domainSize];
        
        for (int i = 0; i < domainSize; i++) {
            for (int j = 0; j < domainSize; j++) {
                table[i][j] = true;
                if (Math.random() < p2) {
                    table[i][j] = false;
                }
            }
        }
    }
    
    public boolean check(int value1, int value2) {
        return table[value1][value2];
    }
    
    public void print(int domainSize) {
        for (int i = 0; i < domainSize; i++) {
            for (int j = 0; j < domainSize; j++) {
                System.out.print(table[i][j] + " ");
            }
            System.out.println();
        }
    }
}