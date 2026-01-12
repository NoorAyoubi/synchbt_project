# SynchBT - Synchronous Backtracking for Distributed CSP

## Overview
Implementation of the Synchronous Backtracking (SynchBT) algorithm for solving Distributed Constraint Satisfaction Problems (DCSP). This project was developed as part of a multi-agent systems assignment.

## Requirements
- Java 11 or higher
- Gradle 7.0+ (optional)

## Project Structure

synchbt_project/

├── src/main/java/com/synchbt/ # Main source code

├── src/test/java/com/synchbt/ # Unit tests

├── src/main/resources/ # Configuration files

├── scripts/ # Build and run scripts

├── config/ # Experiment configurations

└── results/ # Output logs and results



## How to Run

### Using Gradle:
```bash
./gradlew run --args="8 5 0.5 0.3"

Using scripts:
# Compile
./scripts/compile.sh

# Run with default parameters
./scripts/run.sh

# Run with custom parameters
./scripts/run.sh 10 3 0.7 0.2

Direct Java execution:


java -cp "build/classes" com.synchbt.Main 8 5 0.5 0.3 

Parameters
n: Number of agents (positive integer)

d: Domain size for all agents (positive integer)

p1: Density of the problem network [0,1]

p2: Probability of forbidden value pairs [0,1]

Performance Metrics
The program outputs three performance measures:

Assignments: Total number of value assignments attempted

Backtracks: Total number of backtrack operations

Constraint Checks: Total number of constraint checks performed

Testing
Run all tests:

bash
./gradlew test
Or using the test script:

bash
./scripts/test.sh
License
Academic project - For educational purposes only.

text

---

## **4. תוצאה תפעולית צפויה **

```bash
$ ./scripts/run.sh 8 5 0.5 0.3

=== SYNCHBT Distributed CSP Solver ===
Parameters: n=8, d=5, p1=0.5, p2=0.3
CSP with 8 agents, domain size 5
Number of constraints: 14

Starting SynchBT search...

=== SYNCHBT SEARCH RESULTS ===
176 assignments
171 backtracks
1238 constraint checks

Solution found:
Agent 1 = 3
Agent 2 = 1
Agent 3 = 4
Agent 4 = 2
Agent 5 = 0
Agent 6 = 3
Agent 7 = 1
Agent 8 = 4
✓ Solution verified

Total execution time: 245 ms



