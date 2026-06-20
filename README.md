# Automata Theory Project - NFA/DFA Converter and Minimizer

A comprehensive Java-based tool for working with Non-Deterministic Finite Automata (NFA) and Deterministic Finite Automata (DFA), featuring conversion, minimization, and visualization capabilities.

## Features

### Core Functionality
1. **NFA to DFA Conversion** - Using subset construction theory
2. **DFA Minimization** - Using Hopcroft's algorithm
3. **DFA to NFA Conversion** - Bidirectional conversion
4. **String Testing** - Test strings against automata
5. **Graph Visualization** - Dynamic layout for unlimited states
6. **Manual Input** - Create NFA/DFA with comprehensive validation

### Advanced Features
- **Dead State Handling** - Automatic dead state (∅) creation and visualization
- **Epsilon Transition Support** - Full ε-transition support in NFA
- **Epsilon Rejection in DFA** - Validates and rejects epsilon in DFA input
- **Unlimited State Support** - Circular layout for small automata, grid layout for large ones
- **Minimization Steps** - Detailed Hopcroft's algorithm step tracking
- **Multiple Test Strings** - Batch testing capability
- **Test History** - Track all test results with timestamps

## Installation & Setup

### Requirements
- Java 8 or higher
- No external dependencies (uses only Java Swing)

### Compilation
```bash
cd src
javac *.java
```

### Running
```bash
java Main
```

## User Guide

### Creating an NFA Manually

1. Click **"Manual NFA Input"** button
2. Fill in the form:
   - **States**: Comma-separated list (e.g., `q0,q1,q2`)
   - **Alphabet**: Comma-separated symbols (e.g., `a,b`)
   - **Start State**: Single state name (e.g., `q0`)
   - **Final States**: Comma-separated list (e.g., `q1,q2`)
   - **Transitions**: One per line, format: `from,symbol,to` or `from,symbol,to1,to2` for multiple targets
     - Example: `q0,a,q1`
     - Example: `q0,ε,q1,q2` (for epsilon transitions)
3. Click **"Preview"** to see the graph before finalizing
4. Click **"Create NFA"** to finalize

### Creating a DFA Manually

1. Click **"Manual DFA Input"** button
2. Fill in the form (same as NFA but with restrictions):
   - **States**: Comma-separated list
   - **Alphabet**: Comma-separated symbols
   - **Start State**: Single state
   - **Final States**: Comma-separated list
   - **Transitions**: Format: `from,symbol,to` (deterministic only)
     - Example: `q0,a,q1`
     - ⚠️ **No epsilon transitions allowed** - System will reject with error
     - ⚠️ **No duplicate transitions** - Each (state, symbol) pair must be unique
3. Click **"Preview"** to verify
4. Click **"Create DFA"** to finalize

### Converting NFA to DFA

1. Create or load an NFA
2. Click **"NFA → DFA"** button (or menu: Convert → NFA to DFA)
3. System automatically:
   - Applies subset construction theory
   - Computes epsilon closures
   - Adds dead state if needed
   - Generates DFA visualization
4. View results in the **DFA** tab

### Minimizing DFA

1. Have a DFA available (created or converted)
2. Click **"Minimize DFA"** button (or menu: Convert → Minimize DFA)
3. System displays:
   - Minimization steps using Hopcroft's algorithm
   - Original vs minimized state count
   - Number of states removed
   - Minimized DFA graph
4. View results in the **Minimized DFA** tab

### Converting DFA to NFA

1. Have a DFA available
2. Click menu: **Convert → DFA to NFA**
3. Equivalent NFA is created and displayed in **NFA** tab

### Testing Strings

#### Single String Test
1. Select automaton tab (NFA, DFA, or Minimized DFA)
2. Enter test string in **"Test String"** field
3. Click **"Test"** button
4. View result (ACCEPTED/REJECTED) with execution path

#### Multiple Strings Test
1. Click **"Test Multiple"** button
2. Enter strings (one per line) in input area
3. Click **"Test All"** button
4. View results with summary statistics

#### Generate Test Cases
1. Click **"Generate Tests"** button
2. System generates test cases including:
   - Empty string
   - Single symbols
   - Symbol pairs
   - Random longer strings
3. View generated test cases

## Input Format Reference

### NFA Transitions
```
from,symbol,to
from,symbol,to1,to2,to3  (multiple targets)
q0,a,q1
q1,ε,q2,q3              (epsilon transition)
```

### DFA Transitions
```
from,symbol,to
q0,a,q1
q1,b,q2
```

## Graph Visualization

### Layout Strategy
- **≤8 states**: Circular arrangement (optimal visibility)
- **>8 states**: Grid arrangement (scalable to unlimited states)

### Color Coding
- 🟢 **Green**: Start state
- 🔵 **Light Blue**: Final state
- 🟢🔵 **Light Green**: Start and final state
- 🔴 **Red**: Dead state (∅)
- ⚪ **White**: Normal state
- ⭕ **Double Circle**: Final state indicator

### Edge Labels
- Blue text showing transition symbols
- Automatic label positioning
- Self-loop detection and proper rendering

### Legend & Arrow Styles
- **Forward transitions**: solid black lines with black arrowheads (direction flows along the arrow)
- **Reverse / opposite-direction** (when both A→B and B→A exist): magenta dashed curved lines with magenta arrowheads to clearly indicate direction and curvature
- A legend explaining these styles is drawn on every generated graph (bottom-right) for easy reference

## Algorithms

### Subset Construction (NFA → DFA)
1. Compute epsilon closure of start state
2. For each symbol in alphabet:
   - Find all reachable states
   - Compute epsilon closure
   - Create new DFA state if needed
3. Add dead state for incomplete transitions
4. Mark final states

**Time Complexity**: O(2^n) states in worst case

### Hopcroft's Algorithm (DFA Minimization)
1. Remove unreachable states (BFS)
2. Initial partition: finals vs non-finals
3. Iteratively refine partitions:
   - Group states by transition signatures
   - Split groups with different signatures
4. Construct minimized DFA from final partition

**Time Complexity**: O(n log n)

## Validation Rules

### NFA Input
✓ All states must be defined  
✓ Alphabet must be non-empty  
✓ Start state must exist in states  
✓ Final states must exist in states  
✓ Symbols must be in alphabet or ε  
✓ Target states must exist in states  

### DFA Input
✓ All states must be defined  
✓ Alphabet must be non-empty  
✓ Start state must exist in states  
✓ Final states must exist in states  
✓ Symbols must be in alphabet  
✗ **NO epsilon transitions** (rejected with warning)  
✓ No duplicate (state, symbol) pairs  
✓ Target states must exist in states  

## Error Handling

The system provides clear error messages for:
- Missing required fields
- Invalid state references
- Epsilon transitions in DFA
- Duplicate transitions
- Invalid symbols
- Malformed input

## File Structure

```
src/
├── Main.java                   # Main UI and dialogs
├── DFA.java                    # DFA class
├── NFA.java                    # NFA class
├── DFAMinimizer.java           # Hopcroft's algorithm
├── DFAToNFAConverter.java      # DFA → NFA conversion
├── NFAToDFAConverter.java      # NFA → DFA conversion
├── AutomataVisualizer.java     # Graph visualization
├── RegexToNFA.java             # Regex → NFA conversion
├── TestResult.java             # Test result wrapper
├── TransitionEdge.java         # Edge representation
└── IMPLEMENTATION_SUMMARY.md   # Detailed implementation notes
```

## Examples

### Example 1: Simple NFA
```
States: q0,q1,q2
Alphabet: a,b
Start: q0
Final: q2
Transitions:
q0,a,q1
q1,b,q2
q0,b,q0
```

### Example 2: NFA with Epsilon
```
States: q0,q1,q2,q3
Alphabet: a,b
Start: q0
Final: q3
Transitions:
q0,a,q1
q0,ε,q2
q1,b,q3
q2,a,q3
```

### Example 3: DFA
```
States: q0,q1,q2,q3
Alphabet: a,b
Start: q0
Final: q3
Transitions:
q0,a,q1
q0,b,q2
q1,a,q3
q1,b,q2
q2,a,q1
q2,b,q3
q3,a,q3
q3,b,q3
```

## Tips & Tricks

1. **Preview Before Creating**: Always use the Preview button to verify your automaton looks correct
2. **Use Meaningful Names**: Use descriptive state names (q0, q1, etc.) for clarity
3. **Test Incrementally**: Test simple strings first, then complex ones
4. **Check Minimization**: After minimization, verify the DFA still accepts the same strings
5. **Use Dead State**: Dead state (∅) is automatically added - no need to manually create it

## Troubleshooting

### Issue: "DFA cannot contain epsilon transitions"
- **Solution**: Remove all ε symbols from transitions. Use "Manual NFA Input" for epsilon transitions.

### Issue: Graph not displaying
- **Solution**: Ensure all states and transitions are properly defined. Click Preview to validate.

### Issue: Minimization shows no reduction
- **Solution**: The DFA may already be minimal. This is correct behavior.

### Issue: Test string shows "No transition from state"
- **Solution**: The DFA is missing a transition. Add dead state transitions or complete the transition table.

## Performance

- **NFA to DFA**: Fast for small NFAs (≤10 states)
- **DFA Minimization**: Fast for automata up to 1000+ states
- **Visualization**: Smooth for automata up to 500+ states
- **State Limit**: Theoretically unlimited (tested with 100+ states)

## Future Enhancements

- [ ] JSON import/export
- [ ] Regular expression visualization
- [ ] Advanced graph layout (force-directed)
- [ ] Transition table export
- [ ] Performance profiling
- [ ] Batch file processing
- [ ] Custom state naming schemes

## License

Educational use - Computer Science Department

## Support

For issues or questions, refer to the Documentation menu in the application or check IMPLEMENTATION_SUMMARY.md for technical details.
