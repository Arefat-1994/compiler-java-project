public class TestRunner {
    public static void main(String[] args) {
        try {
            String regex = "(a|b)*abb";
            System.out.println("Regex: " + regex);

            RegexToNFA converter = new RegexToNFA();
            NFA nfa = converter.convert(regex);
            System.out.println("NFA states: " + nfa.getStates());
            System.out.println("NFA transitions: " + nfa.getTransitions());

            NFAToDFAConverter n2d = new NFAToDFAConverter();
            DFA dfa = n2d.convert(nfa);
            System.out.println("DFA states: " + dfa.getStates());
            System.out.println("DFA transitions: " + dfa.getTransitions());

            DFAMinimizer minimizer = new DFAMinimizer();
            DFA min = minimizer.minimize(dfa);
            System.out.println("Minimized DFA states: " + min.getStates());

            System.out.println("Minimization steps:");
            for (String s : minimizer.getMinimizationSteps()) {
                System.out.println(" - " + s);
            }

            System.out.println("Smoke test completed successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Smoke test failed: " + e.getMessage());
            System.exit(1);
        }
    }
}