# Automata Theory Project - Implementation Summary

## Features Implemented

### 1. Graph Visualization with Subset Construction Theory
- **File**: `AutomataVisualizer.java`
- **Features**:
  - Circular layout for up to 8 states (optimal visibility)
  - Grid layout for more than 8 states (unlimited state support)
  - Color-coded states:
    - Green: Start state
    - Light blue: Final states
    - Light green: Start and final state combined
    - Red: Dead state (∅)
    - White: Normal states
  - Double circles for final states
  - Automatic arrow positioning and label placement
  - Multiple distinct transitions now drawn as separate curved arcs (multi-arrow), with per-label arrows and clear direction indicators
  - Curved arcs for back-to-back (opposite direction) transitions and stacked self-loops when multiple self transitions exist
  - Configurable backward (reverse) edge color via `Options.backwardColor` (alias `reverseColor` kept for compatibility)
  - Self-loop detection and proper rendering

### 2. Dead State Handling
- **File**: `NFAToDFAConverter.java`
- **Features**:
  - Automatic dead state (∅) creation when needed
  - Dead state transitions to itself for all symbols
  - Missing transitions filled with dead state references
  - Proper visualization of dead states in graphs  - Visualization now uses explicit label `dead` for dead-state nodes for clarity
### 3. Unlimited State Support
- **File**: `AutomataVisualizer.java`
- **Features**:
  - Dynamic layout calculation based on state count
  - Circular arrangement for small automata (≤8 states)
  - Grid arrangement for large automata (>8 states)
  - Scalable positioning algorithm
  - Proper spacing and collision avoidance

### 4. Manual NFA Input with Auto-Generation
- **File**: `Main.java` - `ManualInputDialog` class
- **Features**:
  - User-friendly form for state, alphabet, and transition input
  - Format: `from,symbol,to1|to2` for multiple targets
  - Epsilon (ε) transition support
  - Real-time preview of NFA graph (uses current visual options)
  - Backward edge color picker embedded in the manual input dialog for quick preview/configuration
  - Comprehensive validation:
    - All states must be defined
    - Start state must exist in states set
    - Final states must exist in states set
    - Symbols must be in alphabet or epsilon
  - Automatic graph generation and display
  - Error messages for invalid inputs

### 5. Manual DFA Input with Minimization
- **File**: `Main.java` - `ManualInputDialog` class
- **Features**:
  - User-friendly form for DFA specification
  - Format: `from,symbol,to` (deterministic)
  - Epsilon transition rejection with warning
  - Validation for:
    - Deterministic transitions (no duplicates)
    - No epsilon transitions
    - All states and symbols properly defined
  - Automatic minimization capability
  - Direct conversion to NFA possible
  - Graph visualization with proper layout

### 6. DFA to NFA Conversion
- **File**: `DFAToNFAConverter.java`
- **Features**:
  - Converts DFA to equivalent NFA
  - Preserves all transitions
  - Maintains state and alphabet structure
  - Bidirectional conversion support

### 7. Epsilon Transition Validation
- **File**: `Main.java` - `ManualInputDialog` class
- **Features**:
  - DFA input rejects epsilon transitions
  - Clear error message: "DFA cannot contain epsilon transitions"
  - NFA accepts epsilon transitions with ε symbol
  - Validation during input parsing
  - User-friendly warnings

### 8. Enhanced DFA Minimization (Hopcroft's Algorithm)
- **File**: `DFAMinimizer.java`
- **Features**:
  - Implements Hopcroft's algorithm
  - Step-by-step minimization tracking
  - Unreachable state removal
  - Partition refinement algorithm
  - Minimization steps display:
    - Initial state count
    - Reachable states count
    - Partition iterations
    - Final state count
  - Comparison metrics:
    - Original vs minimized state count
    - States removed
  - State renaming for clarity (Q0, Q1, etc.)

## Usage Instructions

### Creating an NFA Manually
1. Click "Manual NFA Input" button
2. Enter states (comma-separated): `q0,q1,q2`
3. Enter alphabet: `a,b`
4. Enter start state: `q0`
5. Enter final states: `q2`
6. Enter transitions (one per line):
   - Format: `from,symbol,to` or `from,symbol,to1,to2` for multiple targets
   - Example: `q0,a,q1` or `q0,ε,q1,q2`
7. Click "Preview" to see the graph
8. Click "Create NFA" to finalize

### Creating a DFA Manually
1. Click "Manual DFA Input" button
2. Follow same format as NFA but:
   - Each transition must be deterministic: `from,symbol,to`
   - No epsilon transitions allowed
   - No duplicate transitions from same state with same symbol
3. System will reject epsilon transitions with error message
4. Click "Create DFA" to finalize

### Converting NFA to DFA
1. Create or load an NFA
2. Click "NFA → DFA" button
3. System uses subset construction theory
4. Dead state automatically added if needed
5. DFA displayed with graph visualization

### Minimizing DFA
1. Have a DFA available
2. Click "Minimize DFA" button
3. Hopcroft's algorithm applied
4. Minimization steps displayed
5. Comparison metrics shown
6. Minimized DFA visualized

### Converting DFA to NFA
1. Have a DFA available
2. Click "DFA to NFA" from Convert menu
3. Equivalent NFA created
4. Graph displayed

## File Structure

```
src/
├── DFA.java                    - DFA class definition
├── NFA.java                    - NFA class definition
├── DFAMinimizer.java           - Hopcroft's algorithm implementation
├── DFAToNFAConverter.java      - DFA to NFA conversion
├── NFAToDFAConverter.java      - NFA to DFA conversion (subset construction)
├── AutomataVisualizer.java     - Graph visualization with dynamic layout
├── Main.java                   - Main UI with enhanced dialogs
├── TestResult.java             - Test result wrapper
├── TransitionEdge.java         - Edge representation
└── RegexToNFA.java             - Regex to NFA conversion
```

## Algorithm Details

### Subset Construction (NFA to DFA)
- Epsilon closure computation
- State set to string mapping
- Iterative state exploration
- Dead state insertion

### Hopcroft's Algorithm (DFA Minimization)
1. Remove unreachable states
2. Initial partition (finals vs non-finals)
3. Iterative partition refinement
4. State signature comparison
5. New DFA construction from partition

### Graph Layout Algorithm
- **Small automata (≤8 states)**: Circular arrangement
  - Evenly distributed around center
  - Radius based on canvas size
  - Optimal for visibility
  
- **Large automata (>8 states)**: Grid arrangement
  - Calculated grid dimensions
  - Even spacing
  - Scalable to unlimited states

## Validation Rules

### NFA Input Validation
- ✓ All states must be non-empty
- ✓ Alphabet must be non-empty
- ✓ Start state must exist in states
- ✓ All final states must exist in states
- ✓ Transition symbols must be in alphabet or ε
- ✓ Transition states must exist in states

### DFA Input Validation
- ✓ All states must be non-empty
- ✓ Alphabet must be non-empty
- ✓ Start state must exist in states
- ✓ All final states must exist in states
- ✓ Transition symbols must be in alphabet
- ✗ NO epsilon transitions allowed
- ✓ No duplicate transitions from same state+symbol
- ✓ Transition states must exist in states

## Color Coding in Visualization

| Color | Meaning |
|-------|---------|
| Green | Start state |
| Light Blue | Final state |
| Light Green | Start and final state |
| Red | Dead state (∅) |
| White | Normal state |
| Double Circle | Final state indicator |

## Error Handling

- Comprehensive validation with descriptive error messages
- Epsilon transition rejection in DFA with specific warning
- State/symbol existence validation
- Duplicate transition detection
- User-friendly error dialogs

## Performance Characteristics

- **NFA to DFA**: O(2^n) states in worst case (exponential)
- **DFA Minimization**: O(n log n) with Hopcroft's algorithm
- **Visualization**: O(n) for layout calculation
- **State Count**: Unlimited (tested with 100+ states)

## Future Enhancements

- JSON import/export
- Regular expression to NFA conversion
- Advanced graph layout algorithms (force-directed)
- Transition table export
- Batch testing
- Performance metrics
