import javax.swing.ImageIcon;
import javax.swing.JLabel;
import java.io.File;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class VisualizerTests {
    public static void main(String[] args) {
        try {
            System.out.println("Running Visualizer smoke tests...");

            // 1) Construct a small NFA with alphabet {0,1} and only 0 transitions so DFA must get a dead state for symbol 1
            java.util.Set<String> nStates = new java.util.HashSet<>();
            nStates.add("q0");
            java.util.Set<String> nAlpha = new java.util.HashSet<>();
            nAlpha.add("0"); nAlpha.add("1");
            java.util.Map<String, java.util.Map<String, java.util.Set<String>>> nTrans = new java.util.HashMap<>();
            nTrans.put("q0", new java.util.HashMap<>());
            java.util.HashSet<String> targets = new java.util.HashSet<>(); targets.add("q0");
            nTrans.get("q0").put("0", targets);
            java.util.Set<String> nFinal = new java.util.HashSet<>();
            NFA small = new NFA(nStates, nAlpha, nTrans, "q0", nFinal);
            NFAToDFAConverter n2d = new NFAToDFAConverter();
            DFA dfa = n2d.convert(small);
            if (!dfa.getStates().contains("∅")) {
                throw new Exception("DFA expected to contain dead state '∅' but it does not: " + dfa.getStates());
            }
            System.out.println("Test1 PASS: Dead state '∅' exists in DFA states");

            // 2) Create simple bidirectional DFA and render
            java.util.Set<String> states = new java.util.HashSet<>();
            java.util.Set<String> alpha = new java.util.HashSet<>();
            states.add("q0"); states.add("q1");
            alpha.add("0");
            java.util.Map<String, java.util.Map<String,String>> trans = new java.util.HashMap<>();
            trans.put("q0", new java.util.HashMap<>());
            trans.put("q1", new java.util.HashMap<>());
            trans.get("q0").put("0", "q1");
            trans.get("q1").put("0", "q0");
            DFA bidi = new DFA(states, alpha, trans, "q0", new java.util.HashSet<>());

            AutomataVisualizer viz = new AutomataVisualizer();
            ImageIcon icon = viz.drawAutomaton(bidi, "Bidirectional DFA", 600, 400);
            if (icon == null || icon.getIconWidth() <= 0) throw new Exception("Visualizer returned invalid icon");
            System.out.println("Test2 PASS: Visualizer returned image for bidirectional DFA");

            // Save image for manual inspection
            BufferedImage bi = new BufferedImage(icon.getIconWidth(), icon.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g = bi.createGraphics();
            g.drawImage(icon.getImage(), 0, 0, null);
            g.dispose();
            File out = new File("test_outputs");
            out.mkdirs();
            File f = new File(out, "viz_bidi.png");
            ImageIO.write(bi, "png", f);
            if (!f.exists()) throw new Exception("Failed to save visualization PNG");
            System.out.println("Test2 PASS: Saved visualization to " + f.getAbsolutePath());

            // 3) Multi-arrow NFA (multiple distinct transitions between the same pair)
            java.util.Set<String> ms = new java.util.HashSet<>();
            ms.add("q0"); ms.add("q1");
            java.util.Set<String> malpha = new java.util.HashSet<>();
            malpha.add("a"); malpha.add("b"); malpha.add("c"); malpha.add("x"); malpha.add("y"); malpha.add("s1"); malpha.add("s2");
            java.util.Map<String, java.util.Map<String, java.util.Set<String>>> mtrans = new java.util.HashMap<>();
            mtrans.put("q0", new java.util.HashMap<>());
            mtrans.put("q1", new java.util.HashMap<>());
            // q0 -> q1 with a,b,c and an epsilon transition
            mtrans.get("q0").put("a", new java.util.HashSet<>()); mtrans.get("q0").get("a").add("q1");
            mtrans.get("q0").put("b", new java.util.HashSet<>()); mtrans.get("q0").get("b").add("q1");
            mtrans.get("q0").put("c", new java.util.HashSet<>()); mtrans.get("q0").get("c").add("q1");
            mtrans.get("q0").put("ε", new java.util.HashSet<>()); mtrans.get("q0").get("ε").add("q1");
            // q1 -> q0 with x,y
            mtrans.get("q1").put("x", new java.util.HashSet<>()); mtrans.get("q1").get("x").add("q0");
            mtrans.get("q1").put("y", new java.util.HashSet<>()); mtrans.get("q1").get("y").add("q0");
            // self-loops on q0
            mtrans.get("q0").put("s1", new java.util.HashSet<>()); mtrans.get("q0").get("s1").add("q0");
            mtrans.get("q0").put("s2", new java.util.HashSet<>()); mtrans.get("q0").get("s2").add("q0");
            java.util.Set<String> mfinal = new java.util.HashSet<>();
            NFA multi = new NFA(ms, malpha, mtrans, "q0", mfinal);
            ImageIcon icon3 = viz.drawAutomaton(multi, "Multi-Arrow NFA", 800, 600);
            BufferedImage bi3 = new BufferedImage(icon3.getIconWidth(), icon3.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g3 = bi3.createGraphics();
            g3.drawImage(icon3.getImage(), 0, 0, null);
            g3.dispose();
            File f3 = new File(out, "viz_multi_arrows.png");
            ImageIO.write(bi3, "png", f3);
            if (!f3.exists()) throw new Exception("Failed to save multi-arrow visualization PNG");
            System.out.println("Test3 PASS: Saved multi-arrow visualization to " + f3.getAbsolutePath());

            // Render tight spacing variant
            AutomataVisualizer.Options tight = new AutomataVisualizer.Options();
            tight.parallelSpacing = 10; tight.curveScale = 0.9;
            ImageIcon iconTight = viz.drawAutomaton(multi, "Multi-Arrow (tight)", 800, 600, tight);
            BufferedImage biT = new BufferedImage(iconTight.getIconWidth(), iconTight.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D gT = biT.createGraphics(); gT.drawImage(iconTight.getImage(), 0, 0, null); gT.dispose();
            File fT = new File(out, "viz_multi_tight.png"); ImageIO.write(biT, "png", fT);
            if (!fT.exists()) throw new Exception("Failed to save tight-spacing visualization PNG");
            System.out.println("Test4 PASS: Saved tight spacing visualization to " + fT.getAbsolutePath());

            // Render loose spacing variant
            AutomataVisualizer.Options loose = new AutomataVisualizer.Options();
            loose.parallelSpacing = 28; loose.curveScale = 1.1;
            ImageIcon iconL = viz.drawAutomaton(multi, "Multi-Arrow (loose)", 800, 600, loose);
            BufferedImage biL = new BufferedImage(iconL.getIconWidth(), iconL.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D gL = biL.createGraphics(); gL.drawImage(iconL.getImage(), 0, 0, null); gL.dispose();
            File fL = new File(out, "viz_multi_loose.png"); ImageIO.write(biL, "png", fL);
            if (!fL.exists()) throw new Exception("Failed to save loose-spacing visualization PNG");
            System.out.println("Test5 PASS: Saved loose spacing visualization to " + fL.getAbsolutePath());

            // Render backward color example
            AutomataVisualizer.Options backOpt = new AutomataVisualizer.Options();
            backOpt.backwardColor = java.awt.Color.ORANGE;
            ImageIcon iconB = viz.drawAutomaton(multi, "Multi-Arrow (backward color)", 800, 600, backOpt);
            BufferedImage biB = new BufferedImage(iconB.getIconWidth(), iconB.getIconHeight(), BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D gB = biB.createGraphics(); gB.drawImage(iconB.getImage(), 0, 0, null); gB.dispose();
            File fB = new File(out, "viz_backward_color.png"); ImageIO.write(biB, "png", fB);
            if (!fB.exists()) throw new Exception("Failed to save backward-color visualization PNG");
            System.out.println("Test6 PASS: Saved backward-color visualization to " + fB.getAbsolutePath());

            System.out.println("All visualizer tests passed.");
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Visualizer tests FAILED: " + e.getMessage());
            System.exit(1);
        }
    }
}