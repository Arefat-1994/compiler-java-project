import java.util.*;

public class NFAToDFAConverter {
    private List<String> subsetConstructionSteps = new ArrayList<>();
    // Map from DFA state name to the set of NFA states it represents
    private Map<String, Set<String>> stateToNfaSet = new HashMap<>();
    
    public DFA convert(NFA nfa) {
        subsetConstructionSteps.clear();
        stateToNfaSet.clear();
        subsetConstructionSteps.add("Starting NFA to DFA conversion (Subset Construction)");
        
        Set<String> alphabet = new HashSet<>(nfa.getAlphabet());
        alphabet.remove("ε");
        
        // Initial state: epsilon closure of NFA start state
        Set<String> startSet = nfa.epsilonClosure(Collections.singleton(nfa.getStartState()));
        subsetConstructionSteps.add("Initial DFA State (ε-closure of " + nfa.getStartState() + "): " + startSet);
        
        Map<Set<String>, String> stateMapping = new HashMap<>();
        Queue<Set<String>> queue = new LinkedList<>();
        
        Set<String> dfaStates = new HashSet<>();
        Set<String> dfaFinalStates = new HashSet<>();
        Map<String, Map<String, String>> dfaTransitions = new HashMap<>();
        
        String startName = setToString(startSet);
        stateMapping.put(startSet, startName);
        stateToNfaSet.put(startName, new HashSet<>(startSet));
        dfaStates.add(startName);
        queue.add(startSet);
        
        if (containsFinal(startSet, nfa.getFinalStates())) dfaFinalStates.add(startName);
        
        while (!queue.isEmpty()) {
            Set<String> currentSet = queue.poll();
            String currentName = stateMapping.get(currentSet);
            dfaTransitions.put(currentName, new HashMap<>());
            
            for (String symbol : alphabet) {
                Set<String> move = new HashSet<>();
                for (String s : currentSet) {
                    Set<String> targets = nfa.getTransitions().getOrDefault(s, new HashMap<>()).get(symbol);
                    if (targets != null) move.addAll(targets);
                }
                
                Set<String> nextSet = nfa.epsilonClosure(move);
                if (nextSet.isEmpty()) continue;
                
                String nextName;
                if (!stateMapping.containsKey(nextSet)) {
                    nextName = setToString(nextSet);
                    stateMapping.put(nextSet, nextName);
                    stateToNfaSet.put(nextName, new HashSet<>(nextSet));
                    dfaStates.add(nextName);
                    queue.add(nextSet);
                    if (containsFinal(nextSet, nfa.getFinalStates())) dfaFinalStates.add(nextName);
                    subsetConstructionSteps.add("New DFA State: " + nextName + " from " + nextSet);
                } else {
                    nextName = stateMapping.get(nextSet);
                }
                
                dfaTransitions.get(currentName).put(symbol, nextName);
                subsetConstructionSteps.add("Transition: " + currentName + " --" + symbol + "--> " + nextName);
            }
        }
        
        addDeadState(dfaStates, dfaTransitions, alphabet);
        subsetConstructionSteps.add("Conversion complete. Total states: " + dfaStates.size());
        return new DFA(dfaStates, alphabet, dfaTransitions, startName, dfaFinalStates);
    }
    
    public Map<String, Set<String>> getStateToNfaSet() {
        return new HashMap<>(stateToNfaSet);
    }
    
    public List<String> getSubsetConstructionSteps() {
        return new ArrayList<>(subsetConstructionSteps);
    }
    
    private String setToString(Set<String> set) {
        if (set.isEmpty()) return "∅";
        List<String> sorted = new ArrayList<>(set);
        Collections.sort(sorted);
        return "{" + String.join(",", sorted) + "}";
    }
    
    private boolean containsFinal(Set<String> set, Set<String> finals) {
        for (String s : set) if (finals.contains(s)) return true;
        return false;
    }
    
    private void addDeadState(Set<String> states, Map<String, Map<String, String>> trans, Set<String> alpha) {
        String dead = "∅";
        boolean needed = false;
        for (String s : states) {
            for (String sym : alpha) {
                if (!trans.get(s).containsKey(sym)) {
                    trans.get(s).put(sym, dead);
                    needed = true;
                }
            }
        }
        if (needed) {
            states.add(dead);
            trans.put(dead, new HashMap<>());
            for (String sym : alpha) trans.get(dead).put(sym, dead);
        }
    }
}