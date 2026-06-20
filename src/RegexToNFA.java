import java.util.Stack;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Collections;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

public class RegexToNFA {
    private int stateCounter = 0;
    
    private static class NFAFragment {
        Set<String> states;
        Set<String> finals;
        Map<String, Map<String, Set<String>>> transitions;
        String start;

        NFAFragment(Set<String> states, Set<String> finals, Map<String, Map<String, Set<String>>> transitions, String start) {
            this.states = states;
            this.finals = finals;
            this.transitions = transitions;
            this.start = start;
        }
    }
    
    public NFA convert(String regex) throws Exception {
        stateCounter = 0;
        String postfix = toPostfix(addConcat(regex));
        Stack<NFAFragment> stack = new Stack<>();
        Set<String> alphabet = new HashSet<>();
        
        for (char c : postfix.toCharArray()) {
            if (c == '.') {
                // Concatenation
                NFAFragment nfa2 = stack.pop();
                NFAFragment nfa1 = stack.pop();
                stack.push(concatenate(nfa1, nfa2));
            } else if (c == '|') {
                // Union
                NFAFragment nfa2 = stack.pop();
                NFAFragment nfa1 = stack.pop();
                stack.push(union(nfa1, nfa2));
            } else if (c == '*') {
                // Kleene star
                NFAFragment nfa = stack.pop();
                stack.push(kleeneStar(nfa));
            } else {
                // Basic symbol
                stack.push(basicNFA(String.valueOf(c)));
                alphabet.add(String.valueOf(c));
            }
        }
        
        NFAFragment result = stack.pop();
        return new NFA(
            result.states,
            alphabet,
            result.transitions,
            result.start,
            result.finals
        );
    }
    
    private String addConcat(String regex) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < regex.length(); i++) {
            char c = regex.charAt(i);
            result.append(c);
            if (i + 1 < regex.length()) {
                char next = regex.charAt(i + 1);
                if (shouldAddConcat(c, next)) {
                    result.append('.');
                }
            }
        }
        return result.toString();
    }
    
    private boolean shouldAddConcat(char c1, char c2) {
        if (c1 == '(' || c1 == '|') return false;
        if (c2 == ')' || c2 == '|' || c2 == '*') return false;
        return true;
    }
    
    private String toPostfix(String regex) {
        StringBuilder output = new StringBuilder();
        Stack<Character> stack = new Stack<>();
        Map<Character, Integer> precedence = new HashMap<>();
        precedence.put('|', 1);
        precedence.put('.', 2);
        precedence.put('*', 3);
        
        for (char c : regex.toCharArray()) {
            if (isOperand(c)) {
                output.append(c);
            } else if (c == '(') {
                stack.push(c);
            } else if (c == ')') {
                while (!stack.isEmpty() && stack.peek() != '(') {
                    output.append(stack.pop());
                }
                stack.pop(); // Remove '('
            } else {
                while (!stack.isEmpty() && precedence.getOrDefault(stack.peek(), 0) 
                       >= precedence.getOrDefault(c, 0)) {
                    output.append(stack.pop());
                }
                stack.push(c);
            }
        }
        
        while (!stack.isEmpty()) {
            output.append(stack.pop());
        }
        
        return output.toString();
    }
    
    private boolean isOperand(char c) {
        return c != '(' && c != ')' && c != '|' && c != '.' && c != '*';
    }
    
    private NFAFragment basicNFA(String symbol) {
        String start = "q" + stateCounter++;
        String end = "q" + stateCounter++;
        
        Set<String> states = new HashSet<>(Arrays.asList(start, end));
        Set<String> finals = new HashSet<>(Collections.singletonList(end));
        
        Map<String, Map<String, Set<String>>> transitions = new HashMap<>();
        transitions.put(start, new HashMap<>());
        transitions.get(start).put(symbol, new HashSet<>(Collections.singletonList(end)));
        
        return new NFAFragment(states, finals, transitions, start);
    }
    
    private NFAFragment concatenate(NFAFragment nfa1, NFAFragment nfa2) {
        Set<String> finals1 = nfa1.finals;
        Map<String, Map<String, Set<String>>> trans1 = nfa1.transitions;
        
        String start2 = nfa2.start;
        Map<String, Map<String, Set<String>>> trans2 = nfa2.transitions;
        
        // Add epsilon transitions from finals of nfa1 to start of nfa2
        for (String finalState : finals1) {
            trans1.putIfAbsent(finalState, new HashMap<>());
            trans1.get(finalState).putIfAbsent("ε", new HashSet<>());
            trans1.get(finalState).get("ε").add(start2);
        }
        
        // Merge transitions
        trans1.putAll(trans2);
        
        Set<String> states = new HashSet<>(nfa1.states);
        states.addAll(nfa2.states);
        
        return new NFAFragment(states, nfa2.finals, trans1, nfa1.start);
    }
    
    private NFAFragment union(NFAFragment nfa1, NFAFragment nfa2) {
        String newStart = "q" + stateCounter++;
        String newFinal = "q" + stateCounter++;
        
        Map<String, Map<String, Set<String>>> trans1 = nfa1.transitions;
        Map<String, Map<String, Set<String>>> trans2 = nfa2.transitions;
        
        Map<String, Map<String, Set<String>>> transitions = new HashMap<>();
        transitions.putAll(trans1);
        transitions.putAll(trans2);
        
        // Add new start state
        transitions.put(newStart, new HashMap<>());
        transitions.get(newStart).put("ε", new HashSet<>());
        transitions.get(newStart).get("ε").add(nfa1.start);
        transitions.get(newStart).get("ε").add(nfa2.start);
        
        // Add epsilon transitions from old finals to new final
        Set<String> finals1 = nfa1.finals;
        Set<String> finals2 = nfa2.finals;
        
        for (String finalState : finals1) {
            transitions.putIfAbsent(finalState, new HashMap<>());
            transitions.get(finalState).putIfAbsent("ε", new HashSet<>());
            transitions.get(finalState).get("ε").add(newFinal);
        }
        
        for (String finalState : finals2) {
            transitions.putIfAbsent(finalState, new HashMap<>());
            transitions.get(finalState).putIfAbsent("ε", new HashSet<>());
            transitions.get(finalState).get("ε").add(newFinal);
        }
        
        // Collect all states
        Set<String> states = new HashSet<>(nfa1.states);
        states.addAll(nfa2.states);
        states.add(newStart);
        states.add(newFinal);
        
        return new NFAFragment(states, Collections.singleton(newFinal), transitions, newStart);
    }
    
    private NFAFragment kleeneStar(NFAFragment nfa) {
        String newStart = "q" + stateCounter++;
        String newFinal = "q" + stateCounter++;
        
        Map<String, Map<String, Set<String>>> transitions = nfa.transitions;
        
        // Add epsilon from new start to old start and new final
        transitions.put(newStart, new HashMap<>());
        transitions.get(newStart).put("ε", new HashSet<>());
        transitions.get(newStart).get("ε").add(nfa.start);
        transitions.get(newStart).get("ε").add(newFinal);
        
        // Add epsilon from old finals to old start and new final
        Set<String> finals = nfa.finals;
        
        for (String finalState : finals) {
            transitions.putIfAbsent(finalState, new HashMap<>());
            transitions.get(finalState).putIfAbsent("ε", new HashSet<>());
            transitions.get(finalState).get("ε").add(nfa.start);
            transitions.get(finalState).get("ε").add(newFinal);
        }
        
        // Collect all states
        Set<String> states = new HashSet<>(nfa.states);
        states.add(newStart);
        states.add(newFinal);
        
        return new NFAFragment(states, Collections.singleton(newFinal), transitions, newStart);
    }
}