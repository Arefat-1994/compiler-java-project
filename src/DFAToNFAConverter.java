import java.util.Set;
import java.util.Map;
import java.util.HashSet;
import java.util.HashMap;

public class DFAToNFAConverter {
    
    public NFA convert(DFA dfa) {
        Set<String> nfaStates = new HashSet<>(dfa.getStates());
        Set<String> nfaAlphabet = new HashSet<>(dfa.getAlphabet());
        String nfaStartState = dfa.getStartState();
        Set<String> nfaFinalStates = new HashSet<>(dfa.getFinalStates());
        
        Map<String, Map<String, Set<String>>> nfaTransitions = new HashMap<>();
        
        for (Map.Entry<String, Map<String, String>> entry : dfa.getTransitions().entrySet()) {
            String fromState = entry.getKey();
            Map<String, String> dfaTransMap = entry.getValue();
            
            Map<String, Set<String>> nfaTransMap = new HashMap<>();
            for (Map.Entry<String, String> trans : dfaTransMap.entrySet()) {
                String symbol = trans.getKey();
                String toState = trans.getValue();
                
                nfaTransMap.putIfAbsent(symbol, new HashSet<>());
                nfaTransMap.get(symbol).add(toState);
            }
            
            nfaTransitions.put(fromState, nfaTransMap);
        }
        
        return new NFA(nfaStates, nfaAlphabet, nfaTransitions, nfaStartState, nfaFinalStates);
    }
}
