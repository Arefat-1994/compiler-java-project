import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import java.util.Map;
import java.util.HashMap;
import java.util.Queue;
import java.util.LinkedList;

public class DFAMinimizer {
    private List<String> minimizationSteps = new ArrayList<>();
    
    public DFA minimize(DFA dfa) {
        minimizationSteps.clear();
        minimizationSteps.add("Starting DFA minimization using Hopcroft's algorithm");
        minimizationSteps.add("Original DFA - States: " + dfa.getStates().size() + ", Alphabet: " + dfa.getAlphabet());
        
        // Step 1: Remove unreachable states
        Set<String> reachable = findReachableStates(dfa);
        minimizationSteps.add("Reachable states: " + reachable.size() + " / " + dfa.getStates().size());
        
        // Filter states
        Set<String> states = new HashSet<>();
        Set<String> finalStates = new HashSet<>();
        Map<String, Map<String, String>> transitions = new HashMap<>();
        
        for (String state : dfa.getStates()) {
            if (reachable.contains(state)) {
                states.add(state);
                if (dfa.getFinalStates().contains(state)) finalStates.add(state);
                if (dfa.getTransitions().containsKey(state)) {
                    transitions.put(state, new HashMap<>(dfa.getTransitions().get(state)));
                }
            }
        }
        
        // Step 2: Initial partition - finals and non-finals
        List<Set<String>> partition = new ArrayList<>();
        Set<String> nonFinals = new HashSet<>(states);
        nonFinals.removeAll(finalStates);
        
        if (!finalStates.isEmpty()) partition.add(new HashSet<>(finalStates));
        if (!nonFinals.isEmpty()) partition.add(new HashSet<>(nonFinals));
        
        minimizationSteps.add("Initial partition: " + partition.size() + " groups (Final vs Non-Final)");
        
        // Step 3: Refine partition
        int iteration = 0;
        boolean changed;
        do {
            changed = false;
            List<Set<String>> newPartition = new ArrayList<>();
            
            for (Set<String> group : partition) {
                if (group.size() <= 1) {
                    newPartition.add(group);
                    continue;
                }
                
                Map<String, Set<String>> signatures = new HashMap<>();
                for (String state : group) {
                    StringBuilder signature = new StringBuilder();
                    for (String symbol : dfa.getAlphabet()) {
                        String target = transitions.getOrDefault(state, new HashMap<>()).get(symbol);
                        int groupIndex = -1;
                        for (int i = 0; i < partition.size(); i++) {
                            if (partition.get(i).contains(target)) {
                                groupIndex = i;
                                break;
                            }
                        }
                        signature.append(symbol).append(":").append(groupIndex).append("|");
                    }
                    String sig = signature.toString();
                    signatures.putIfAbsent(sig, new HashSet<>());
                    signatures.get(sig).add(state);
                }
                
                newPartition.addAll(signatures.values());
                if (signatures.size() > 1) changed = true;
            }
            
            partition = newPartition;
            iteration++;
            minimizationSteps.add("Iteration " + iteration + ": " + partition.size() + " groups");
        } while (changed);
        
        // Step 4: Construct Minimized DFA
        Map<String, String> stateMapping = new HashMap<>();
        Set<String> newStates = new HashSet<>();
        Set<String> newFinalStates = new HashSet<>();
        Map<String, Map<String, String>> newTransitions = new HashMap<>();
        String newStartState = "";
        
        for (int i = 0; i < partition.size(); i++) {
            String newStateName = "Q" + i;
            newStates.add(newStateName);
            for (String oldState : partition.get(i)) {
                stateMapping.put(oldState, newStateName);
                if (oldState.equals(dfa.getStartState())) newStartState = newStateName;
                if (dfa.getFinalStates().contains(oldState)) newFinalStates.add(newStateName);
            }
        }
        
        for (Set<String> group : partition) {
            String representative = group.iterator().next();
            String mappedSource = stateMapping.get(representative);
            newTransitions.put(mappedSource, new HashMap<>());
            
            Map<String, String> oldTrans = transitions.get(representative);
            if (oldTrans != null) {
                for (Map.Entry<String, String> entry : oldTrans.entrySet()) {
                    newTransitions.get(mappedSource).put(entry.getKey(), stateMapping.get(entry.getValue()));
                }
            }
        }
        
        minimizationSteps.add("Minimization complete. Reduced to " + newStates.size() + " states.");
        return new DFA(newStates, dfa.getAlphabet(), newTransitions, newStartState, newFinalStates);
    }
    
    private Set<String> findReachableStates(DFA dfa) {
        Set<String> reachable = new HashSet<>();
        Queue<String> queue = new LinkedList<>();
        reachable.add(dfa.getStartState());
        queue.add(dfa.getStartState());
        
        while (!queue.isEmpty()) {
            String current = queue.poll();
            Map<String, String> trans = dfa.getTransitions().get(current);
            if (trans != null) {
                for (String target : trans.values()) {
                    if (reachable.add(target)) queue.add(target);
                }
            }
        }
        return reachable;
    }
    
    public List<String> getMinimizationSteps() {
        return new ArrayList<>(minimizationSteps);
    }
}