#!/bin/bash
echo "Running SynchBT..."
cd "$(dirname "$0")/.."

# Default parameters
N=${1:-8}
D=${2:-5}
P1=${3:-0.5}
P2=${4:-0.3}

echo "Parameters: n=$N, d=$D, p1=$P1, p2=$P2"

# Run the program
java -cp "build/classes:lib/*" com.synchbt.Main $N $D $P1 $P2