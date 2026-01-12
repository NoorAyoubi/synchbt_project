package com.synchbt;

import com.synchbt.agents.Agent;
import com.synchbt.csp.CSP;
import com.synchbt.csp.Generator;
import com.synchbt.communication.Mailer;
import com.synchbt.model.ConsTable;
import java.io.InputStream;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        // Read default settings from config.properties file
        Properties config = new Properties();
        int defaultN = 8;
        int defaultD = 5;
        double defaultP1 = 0.5;
        double defaultP2 = 0.3;
        
        try (InputStream input = Main.class.getResourceAsStream("/config.properties")) {
            if (input != null) {
                config.load(input);
                
                // Use default settings from file
                defaultN = Integer.parseInt(config.getProperty("default.n", "8"));
                defaultD = Integer.parseInt(config.getProperty("default.d", "5"));
                defaultP1 = Double.parseDouble(config.getProperty("default.p1", "0.5"));
                defaultP2 = Double.parseDouble(config.getProperty("default.p2", "0.3"));
                
                System.out.println("Loaded default settings from config.properties");
            } else {
                System.out.println("config.properties not found. Using hardcoded defaults.");
            }
        } catch (Exception e) {
            System.err.println("Error loading config.properties: " + e.getMessage());
            System.out.println("Using hardcoded default values.");
        }
        
        // Parse parameters: args override config defaults
        int n, d;
        double p1, p2;
        
        // Start with defaults from config
        n = defaultN;
        d = defaultD;
        p1 = defaultP1;
        p2 = defaultP2;
        
        // Override with command line arguments if provided
        if (args.length >= 1) n = Integer.parseInt(args[0]);
        if (args.length >= 2) d = Integer.parseInt(args[1]);
        if (args.length >= 3) p1 = Double.parseDouble(args[2]);
        if (args.length >= 4) p2 = Double.parseDouble(args[3]);
        
        // Validate parameter count
        if (args.length > 0 && args.length != 4) {
            System.out.println("Usage: java com.synchbt.Main [<n> <d> <p1> <p2>]");
            System.out.println("  n:  number of agents (default: " + defaultN + ")");
            System.out.println("  d:  domain size (default: " + defaultD + ")");
            System.out.println("  p1: probability of constraint between agents (0-1) (default: " + defaultP1 + ")");
            System.out.println("  p2: probability of forbidden value pair (0-1) (default: " + defaultP2 + ")");
            System.out.println("\nExamples:");
            System.out.println("  java com.synchbt.Main              (use defaults from config)");
            System.out.println("  java com.synchbt.Main 8 5 0.5 0.3  (use specified values)");
            return;
        }
        
        System.out.println("=== SYNCHBT Distributed CSP Solver ===");
        System.out.println("Parameters: n=" + n + ", d=" + d + ", p1=" + p1 + ", p2=" + p2);
        
        // Generate random CSP
        Generator generator = new Generator(n, d, p1, p2);
        CSP csp = generator.generateRandomCSP();
        csp.print();
        
        // Initialize mailer
        Mailer mailer = new Mailer();
        for (int i = 1; i <= n; i++) {
            mailer.initializeMailbox(i);
        }
        
        // Create agents with verbose mode from config
        boolean verbose = Boolean.parseBoolean(config.getProperty("verbose", "false"));
        List<Thread> agentThreads = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            Map<Integer, ConsTable> agentConstraints = csp.getConstraintsForAgent(i);
            Agent agent = new Agent(i, mailer, agentConstraints, n, d);
            Thread thread = new Thread(agent);
            agentThreads.add(thread);
        }
        
        // Start search
        System.out.println("\nStarting SynchBT search...");
        long startTime = System.currentTimeMillis();
        
        for (Thread thread : agentThreads) {
            thread.start();
        }
        
        // Wait for all threads with timeout from config
        int maxExecutionTime = Integer.parseInt(config.getProperty("max_execution_time", "60000"));
        boolean timeoutOccurred = false;
        
        for (Thread thread : agentThreads) {
            try {
                thread.join(maxExecutionTime);
                if (thread.isAlive()) {
                    thread.interrupt();
                    timeoutOccurred = true;
                    System.err.println("Warning: Thread timeout exceeded (" + maxExecutionTime + "ms)");
                }
            } catch (InterruptedException e) {
                System.err.println("Thread interrupted: " + e.getMessage());
            }
        }
        
        long endTime = System.currentTimeMillis();
        System.out.println("\nTotal execution time: " + (endTime - startTime) + " ms");
        if (timeoutOccurred) {
            System.out.println("Note: Execution terminated due to timeout");
        }
    }
}