import javax.swing.ImageIcon;
import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.BasicStroke;
import java.awt.Stroke;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Point;
import java.awt.Image;
import java.util.Set;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.stream.Collectors;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class AutomataVisualizer {
    private static final int STATE_RADIUS = 30;
    private static final int ARROW_SIZE = 10;
    
    // Last positions (state -> center) from the most recent draw
    private Map<String, Point> lastPositions = new HashMap<>();

    public static class Options {
        public boolean showLegend = true;
        public boolean dualArrows = true;   // show opposite-direction curved edges
        public boolean midArrow = true;     // draw an extra mid arrow for single edges
        public boolean showExpandedDfaStates = false; // show DFA state as set
        public Color forwardColor = Color.BLACK;
        /** Color used for backward/reverse edges (preferred) */
        public Color backwardColor = Color.MAGENTA;
        /** Deprecated alias for backwardColor for backward compatibility */
        public Color reverseColor = backwardColor;
        public Set<String> highlightStates = new HashSet<>();
        public Map<String, Set<String>> dfaStateToNfaSet = null;

        // New visual tuning options
        /** Pixel spacing for parallel arcs (smaller = tighter grouping) */
        public int parallelSpacing = 18;
        /** Scale applied to curve offsets (1.0 is default) */
        public double curveScale = 1.0;
        /** Color used for epsilon transitions */
        public Color epsilonColor = new Color(120,120,120);
        /** Dash pattern used for epsilon transitions */
        public float[] epsilonDash = new float[]{6f,6f};
        /** Dash pattern used for reverse edges */
        public float[] reverseDash = new float[]{8f,6f};
    }

    public ImageIcon drawAutomaton(Object automaton, String title, int width, int height) {
        // default: use default options
        return drawAutomaton(automaton, title, width, height, new Options());
    }

    public ImageIcon drawAutomaton(Object automaton, String title, int width, int height, Options opts) {
        // Create image
        Image image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = (Graphics2D) image.getGraphics();
        
        // Setup graphics
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        // Fill background
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, width, height);
        
        // Draw title
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        FontMetrics fm = g2d.getFontMetrics();
        int titleWidth = fm.stringWidth(title);
        g2d.drawString(title, (width - titleWidth) / 2, 30);
        
        // Get automaton data
        Set<String> states = new HashSet<>();
        Set<String> finalStates = new HashSet<>();
        String startState = "";
        List<TransitionEdge> edges = new ArrayList<>();
        
        if (automaton instanceof NFA) {
            NFA nfa = (NFA) automaton;
            states = nfa.getStates();
            finalStates = nfa.getFinalStates();
            startState = nfa.getStartState();
            edges = extractTransitionsFromNFA(nfa);
        } else if (automaton instanceof DFA) {
            DFA dfa = (DFA) automaton;
            states = dfa.getStates();
            finalStates = dfa.getFinalStates();
            startState = dfa.getStartState();
            edges = extractTransitionsFromDFA(dfa);
        }
        
        // Calculate positions
        Map<String, Point> positions = calculatePositions(states, width, height);
        this.lastPositions = new HashMap<>(positions);
        
        // Draw edges first (so they appear behind states)
        drawEdges(g2d, edges, positions, opts);
        
        // Draw states (pass options for highlighting / expanded labels)
        drawStates(g2d, states, finalStates, startState, positions, opts);
        
        // Draw start arrow
        if (positions.containsKey(startState)) {
            drawStartArrow(g2d, positions.get(startState));
        }
        
        // Draw legend explaining arrow styles when enabled
        if (opts.showLegend) drawLegend(g2d, width, height, opts);

        g2d.dispose();
        return new ImageIcon(image);
    }

    private void drawLegend(Graphics2D g2d, int width, int height, Options opts) {
        int x = width - 220;
        int y = height - 110; // taller to fit extra legend example
        int w = 200;
        int h = 100;

        // Background box
        g2d.setColor(new Color(250, 250, 250, 220));
        g2d.fillRoundRect(x, y, w, h, 8, 8);
        g2d.setColor(Color.GRAY);
        g2d.drawRoundRect(x, y, w, h, 8, 8);

        g2d.setFont(new Font("Arial", Font.PLAIN, 11));
        g2d.setColor(Color.BLACK);
        g2d.drawString("Legend:", x + 10, y + 15);

        // Solid arrow example
        g2d.setColor(Color.BLACK);
        g2d.drawLine(x + 12, y + 30, x + 60, y + 30);
        drawArrowHead(g2d, x + 60, y + 30, 1.0, 0.0);
        g2d.drawString("Forward (solid)", x + 70, y + 34);

        // Dashed backward example
        Stroke old = g2d.getStroke();
        float[] dash = opts.reverseDash;
        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_MITER, 10f, dash, 0f));
        g2d.setColor(opts.backwardColor == null ? Color.MAGENTA : opts.backwardColor);
        drawCurvedLine(g2d, x + 35, y + 48, x + 85, y + 48, -18);
        drawArrowHead(g2d, x + 21, y + 48, -1.0, 0.0);
        g2d.setStroke(old);
        g2d.setColor(Color.BLACK);
        g2d.drawString("Backward (dashed)", x + 90, y + 52);

        // Epsilon transition example (dashed gray)
        Stroke oldE = g2d.getStroke();
        float[] dashE = opts.epsilonDash;
        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_MITER, 10f, dashE, 0f));
        g2d.setColor(opts.epsilonColor == null ? new Color(120,120,120) : opts.epsilonColor);
        drawCurvedLine(g2d, x + 35, y + 60, x + 85, y + 60, -8);
        drawArrowHead(g2d, x + 21, y + 60, -1.0, 0.0);
        g2d.setStroke(oldE);
        g2d.setColor(Color.BLACK);
        g2d.drawString("ε (epsilon, dashed)", x + 90, y + 64);

        // Multiple-parallel-curves example (multiple transitions)
        int ax1 = x + 28;
        int ay = y + 72;
        int ax2 = x + 88;
        int[] offsets = new int[]{-18, 0, 18};
        String[] labels = new String[]{"a", "b", "c"};
        for (int i = 0; i < offsets.length; i++) {
            int off = offsets[i];
            Stroke old2 = g2d.getStroke();
            g2d.setStroke(new BasicStroke(2));
            g2d.setColor(Color.BLACK);
            drawCurvedLine(g2d, ax1, ay, ax2, ay, off);

            // Compute control point for label/arrow placement (same math as drawCurvedLine)
            int midX = (ax1 + ax2) / 2;
            int midY = ay;
            double dx = ax2 - ax1;
            double dy = ay - ay; // zero
            double dist = Math.sqrt(dx * dx + dy * dy);
            double perpX = -dy / (dist == 0 ? 1 : dist) * off;
            double perpY = dx / (dist == 0 ? 1 : dist) * off;
            int ctrlX = (int)(midX + perpX);
            int ctrlY = (int)(midY + perpY);

            Point arrowPoint = bezierPoint(ax1, ay, ctrlX, ctrlY, ax2, ay, 0.88);
            double[] tan = bezierTangent(ax1, ay, ctrlX, ctrlY, ax2, ay, 0.88);
            double adx = tan[0]; double ady = tan[1]; double alen = Math.sqrt(adx * adx + ady * ady);
            if (alen != 0) { adx /= alen; ady /= alen; }

            drawArrowHead(g2d, arrowPoint.x, arrowPoint.y, adx, ady);
            g2d.setColor(Color.BLUE);
            g2d.setFont(new Font("Arial", Font.PLAIN, 11));
            g2d.drawString(labels[i], arrowPoint.x - 6 + i * 3, arrowPoint.y - 10 - Math.abs(off) / 3);
            g2d.setStroke(old2);
        }

        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Arial", Font.PLAIN, 11));
        g2d.drawString("Multiple transitions (parallel curves)", x + 10, y + 88);
        g2d.setFont(new Font("Arial", Font.PLAIN, 10));
        g2d.drawString("Tip: spacing adjustable via Options.parallelSpacing (tight/loose)", x + 10, y + 98);
    }
    
    private Map<String, Point> calculatePositions(Set<String> states, int width, int height) {
        Map<String, Point> positions = new HashMap<>();
        int centerX = width / 2;
        int centerY = height / 2;
        
        int stateCount = states.size();
        
        if (stateCount <= 1) {
            positions.put(states.iterator().next(), new Point(centerX, centerY));
            return positions;
        }
        
        if (stateCount <= 8) {
            int radius = Math.min(width, height) / 3;
            double angleStep = 2 * Math.PI / stateCount;
            int i = 0;
            
            for (String state : states) {
                double angle = i * angleStep;
                int x = (int)(centerX + radius * Math.cos(angle));
                int y = (int)(centerY + radius * Math.sin(angle));
                positions.put(state, new Point(x, y));
                i++;
            }
        } else {
            int cols = (int) Math.ceil(Math.sqrt(stateCount));
            int rows = (int) Math.ceil((double) stateCount / cols);
            
            int cellWidth = (width - 100) / cols;
            int cellHeight = (height - 100) / rows;
            
            int i = 0;
            for (String state : states) {
                int row = i / cols;
                int col = i % cols;
                int x = 50 + col * cellWidth + cellWidth / 2;
                int y = 50 + row * cellHeight + cellHeight / 2;
                positions.put(state, new Point(x, y));
                i++;
            }
        }
        
        return positions;
    }
    
    private List<TransitionEdge> extractTransitionsFromNFA(NFA nfa) {
        List<TransitionEdge> edges = new ArrayList<>();
        Map<String, Map<String, Set<String>>> transitions = nfa.getTransitions();
        
        for (Map.Entry<String, Map<String, Set<String>>> fromEntry : transitions.entrySet()) {
            String from = fromEntry.getKey();
            for (Map.Entry<String, Set<String>> symbolEntry : fromEntry.getValue().entrySet()) {
                String symbol = symbolEntry.getKey();
                for (String to : symbolEntry.getValue()) {
                    edges.add(new TransitionEdge(from, to, symbol));
                }
            }
        }
        
        return edges;
    }
    
    private List<TransitionEdge> extractTransitionsFromDFA(DFA dfa) {
        List<TransitionEdge> edges = new ArrayList<>();
        Map<String, Map<String, String>> transitions = dfa.getTransitions();
        
        for (Map.Entry<String, Map<String, String>> fromEntry : transitions.entrySet()) {
            String from = fromEntry.getKey();
            for (Map.Entry<String, String> symbolEntry : fromEntry.getValue().entrySet()) {
                String symbol = symbolEntry.getKey();
                String to = symbolEntry.getValue();
                // Skip epsilon labels in DFA visualization (DFAs should not have epsilons)
                if (symbol == null) continue;
                if (symbol.equals("ε") || symbol.equals("e")) continue;
                edges.add(new TransitionEdge(from, to, symbol));
            }
        }
        
        return edges;
    }
    
    private void drawEdges(Graphics2D g2d, List<TransitionEdge> edges, 
                          Map<String, Point> positions, Options opts) {
        g2d.setStroke(new BasicStroke(2));

        // Aggregate labels by from->to preserving multiplicity as a list
        Map<String, Map<String, List<String>>> grouped = new HashMap<>();
        for (TransitionEdge e : edges) {
            grouped.putIfAbsent(e.getFrom(), new HashMap<>());
            grouped.get(e.getFrom()).putIfAbsent(e.getTo(), new ArrayList<>());
            grouped.get(e.getFrom()).get(e.getTo()).add(e.getLabel());
        }

        int spacing = opts == null ? 18 : (int)Math.round(opts.parallelSpacing);
        double curveScale = opts == null ? 1.0 : opts.curveScale; // not directly used in offset generation but available for future fine tuning

        for (String from : grouped.keySet()) {
            for (String to : grouped.get(from).keySet()) {
                Point pFrom = positions.get(from);
                Point pTo = positions.get(to);
                if (pFrom == null || pTo == null) continue;

                List<String> labels = new ArrayList<>(grouped.get(from).get(to));
                labels.sort(Comparator.naturalOrder());

                // Self-loops: draw one loop per label, stacked outward
                if (from.equals(to)) {
                    drawSelfLoops(g2d, pFrom, labels, opts);
                    continue;
                }

                // Check for reverse edges
                boolean hasReverse = grouped.containsKey(to) && grouped.get(to).containsKey(from);
                List<String> revLabels = hasReverse ? new ArrayList<>(grouped.get(to).get(from)) : null;
                if (revLabels != null) revLabels.sort(Comparator.naturalOrder());

                if (hasReverse && opts.dualArrows) {
                    // For both sides, compute offsets so arcs don't collide
                    int[] offsetsA = generateOffsets(labels.size(), +1, (int)Math.round(spacing * curveScale), revLabels.size() > 0);
                    int[] offsetsB = generateOffsets(revLabels.size(), -1, (int)Math.round(spacing * curveScale), labels.size() > 0);

                    // Draw forward side (uses forwardColor). Epsilon transitions are dashed gray.
                    for (int i = 0; i < labels.size(); i++) {
                        String lab = labels.get(i);
                        boolean isEps = "ε".equals(lab) || "e".equals(lab);
                        Color col = isEps ? new Color(120,120,120) : (opts.forwardColor == null ? Color.BLACK : opts.forwardColor);
                        boolean dashed = isEps; // epsilons shown dashed
                        boolean drawMid = opts.midArrow && labels.size() > 1;
                        drawRegularEdge(g2d, pFrom, pTo, lab, offsetsA[i], col, dashed, drawMid, opts);
                    }

                    // Draw reverse side (uses backwardColor and dashed for reverse). Preserve epsilon styling if present.
                    for (int i = 0; i < revLabels.size(); i++) {
                        String lab = revLabels.get(i);
                        boolean isEps = "ε".equals(lab) || "e".equals(lab);
                        Color col = isEps ? opts.epsilonColor : (opts.backwardColor == null ? Color.MAGENTA : opts.backwardColor);
                        boolean dashed = true; // reverse edges use dashed style by default
                        boolean drawMidRev = opts.midArrow && revLabels.size() > 1;
                        drawRegularEdge(g2d, pTo, pFrom, lab, offsetsB[i], col, dashed, drawMidRev, opts);
                    }
                } else {
                    // Single-direction edges: draw parallel arcs if multiple labels
                    if (labels.size() == 1) {
                        String lab = labels.get(0);
                        boolean isEps = "ε".equals(lab) || "e".equals(lab);
                        Color col = isEps ? (opts.epsilonColor == null ? new Color(120,120,120) : opts.epsilonColor) : (opts.forwardColor == null ? Color.BLACK : opts.forwardColor);
                        boolean dashed = isEps;
                        boolean drawMid = false; // single visual line => single arrow only
                        drawRegularEdge(g2d, pFrom, pTo, lab, 0, col, dashed, drawMid, opts);
                    } else {
                        int[] offsets = generateOffsets(labels.size(), 0, (int)Math.round(spacing * curveScale), false);
                        for (int i = 0; i < labels.size(); i++) {
                            String lab = labels.get(i);
                            boolean isEps = "ε".equals(lab) || "e".equals(lab);
                            Color col = isEps ? (opts.epsilonColor == null ? new Color(120,120,120) : opts.epsilonColor) : (opts.forwardColor == null ? Color.BLACK : opts.forwardColor);
                            boolean dashed = isEps;
                            boolean drawMid = opts.midArrow && labels.size() > 1;
                            drawRegularEdge(g2d, pFrom, pTo, lab, offsets[i], col, dashed, drawMid, opts);
                        }
                    }
                }
            }
        }
    }
    
    private void drawRegularEdge(Graphics2D g2d, Point from, Point to, String label, int curveOffset, Color color, boolean dashed, boolean drawMidArrow, Options opts) {
        // Calculate vector and validate
        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double distance = Math.sqrt(dx * dx + dy * dy);
        if (distance == 0) return; // coincident points

        // Normalize
        dx /= distance;
        dy /= distance;

        // Adjust endpoints to state boundaries
        int startX = from.x + (int)(dx * STATE_RADIUS);
        int startY = from.y + (int)(dy * STATE_RADIUS);
        int endX = to.x - (int)(dx * STATE_RADIUS);
        int endY = to.y - (int)(dy * STATE_RADIUS);

        // If curveOffset is zero -> straight line
        if (curveOffset == 0) {
            g2d.setColor(color);
            g2d.drawLine(startX, startY, endX, endY);

            // Draw main arrow at the end (larger for single-line clarity)
            int mainArrowSize = drawMidArrow ? ARROW_SIZE : ARROW_SIZE + 4;
            drawArrowHead(g2d, endX, endY, dx, dy, mainArrowSize);

            // Draw an additional small arrow near the middle only when requested and when multiple arcs are present
            if (drawMidArrow) {
                int midX = (startX + endX) / 2;
                int midY = (startY + endY) / 2;
                drawSmallArrowHead(g2d, midX, midY, dx, dy, Math.max(4, ARROW_SIZE / 2));
            }

            // Place label closer to the main arrow
            int labelX = (startX + endX) / 2 + (int)(-dy * 18);
            int labelY = (startY + endY) / 2 + (int)(dx * 18);
            g2d.setColor(Color.BLUE);
            g2d.setFont(new Font("Arial", Font.PLAIN, 12));
            g2d.drawString(label, labelX - 10, labelY - 6);
            return;
        }

        // Curved edge: compute control point
        int midX = (startX + endX) / 2;
        int midY = (startY + endY) / 2;
        double vx = endX - startX;
        double vy = endY - startY;
        double len = Math.sqrt(vx * vx + vy * vy);
        double perpX = -vy / len * curveOffset;
        double perpY = vx / len * curveOffset;
        int ctrlX = (int)(midX + perpX);
        int ctrlY = (int)(midY + perpY);

        // Draw the curve (dashed if requested)
        Stroke old = g2d.getStroke();
        if (dashed) {
            float[] dash = {8f, 6f};
            g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_MITER, 10f, dash, 0f));
        } else {
            g2d.setStroke(new BasicStroke(2));
        }
        g2d.setColor(color);
        drawCurvedLine(g2d, startX, startY, endX, endY, curveOffset);
        g2d.setStroke(old);

        // Compute arrow placement along bezier
        Point arrowPoint = bezierPoint(startX, startY, ctrlX, ctrlY, endX, endY, 0.88);
        double[] tan = bezierTangent(startX, startY, ctrlX, ctrlY, endX, endY, 0.88);
        double adx = tan[0];
        double ady = tan[1];
        double alen = Math.sqrt(adx * adx + ady * ady);
        if (alen != 0) { adx /= alen; ady /= alen; }

        // Draw main arrowhead and label
        int mainArrowSize = drawMidArrow ? ARROW_SIZE : ARROW_SIZE + 4;
        drawArrowHead(g2d, arrowPoint.x, arrowPoint.y, adx, ady, mainArrowSize);
        int labelX = arrowPoint.x + (int)(-ady * 14);
        int labelY = arrowPoint.y + (int)(adx * 14);
        g2d.setColor(Color.BLUE);
        g2d.setFont(new Font("Arial", Font.PLAIN, 12));
        g2d.drawString(label, labelX - 10, labelY - 6);

        // Draw smaller mid-arrow for readability only when requested
        if (drawMidArrow) {
            Point midArrow = bezierPoint(startX, startY, ctrlX, ctrlY, endX, endY, 0.45);
            double[] mt = bezierTangent(startX, startY, ctrlX, ctrlY, endX, endY, 0.45);
            double mdx = mt[0]; double mdy = mt[1]; double mlen = Math.sqrt(mdx*mdx+mdy*mdy);
            if (mlen!=0){ mdx/=mlen; mdy/=mlen; }
            drawSmallArrowHead(g2d, midArrow.x, midArrow.y, mdx, mdy, Math.max(4, ARROW_SIZE/2));
        }
    }

    // Draw multiple self-loops around a state when there are several labels
    private void drawSelfLoops(Graphics2D g2d, Point point, List<String> labels, Options opts) {
        for (int i = 0; i < labels.size(); i++) {
            int offset = 8 + i * 12;
            int x = point.x - STATE_RADIUS - offset;
            int y = point.y - STATE_RADIUS * 2 - offset;
            int width = (STATE_RADIUS + offset) * 2;
            int height = (STATE_RADIUS + offset);

            g2d.setColor(Color.BLACK);
            g2d.drawArc(x, y, width, height, 0, 360);

            // Place arrow on loop (top-right quadrant), shift angle slightly for each loop
            double angle = Math.toRadians(-45 + i * 10);
            int arrowX = point.x + (int)((STATE_RADIUS + offset/2.0) * Math.cos(angle));
            int arrowY = point.y - (int)((STATE_RADIUS + offset/2.0) * Math.sin(angle));
            double dx = Math.cos(Math.toRadians(45 + i * 5));
            double dy = Math.sin(Math.toRadians(45 + i * 5));
            drawArrowHead(g2d, arrowX, arrowY, dx, -dy);

            // Draw label near the top of the loop
            g2d.setColor(Color.BLUE);
            g2d.setFont(new Font("Arial", Font.PLAIN, 12));
            g2d.drawString(labels.get(i), point.x + STATE_RADIUS - 10 + i * 8, point.y - STATE_RADIUS * 2 + 6 - i * 6);
        }
    }

    // Generate offsets for n parallel arcs. sideSign: -1,0,+1 where sign pushes group outward when paired
    private int[] generateOffsets(int count, int sideSign, int spacing, boolean opponentPresent) {
        int[] out = new int[count];
        if (count == 0) return out;
        if (sideSign == 0) {
            // Centered symmetric offsets: e.g. for 3 -> -s,0,+s
            double base = (count - 1) / 2.0;
            for (int i = 0; i < count; i++) {
                out[i] = (int) Math.round((i - base) * spacing);
            }
        } else {
            // All arcs for this side should be on the given sideSign (push outward)
            // Offsets increase in magnitude to avoid overlap: spacing, 2*spacing, ...
            int extra = opponentPresent ? spacing / 2 : 0; // small shift when opponent present
            for (int i = 0; i < count; i++) {
                out[i] = sideSign * (spacing * (i + 1) + extra);
            }
        }
        return out;
    }
    
    private void drawCurvedLine(Graphics2D g2d, int x1, int y1, int x2, int y2, int curveOffset) {
        // Calculate control point for quadratic curve
        int midX = (x1 + x2) / 2;
        int midY = (y1 + y2) / 2;
        
        // Perpendicular offset
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dist = Math.sqrt(dx * dx + dy * dy);

        // Clamp curveOffset based on distance so short edges don't have extreme loops
        double maxOffset = Math.max(12, dist / 1.8);
        double useOffset = Math.max(-maxOffset, Math.min(maxOffset, curveOffset));
        double perpX = -dy / (dist == 0 ? 1 : dist) * useOffset;
        double perpY = dx / (dist == 0 ? 1 : dist) * useOffset;

        int ctrlX = (int)(midX + perpX);
        int ctrlY = (int)(midY + perpY);
        
        // Draw quadratic curve using line segments
        int segments = 40; // more segments for smoother curve
        int prevX = x1, prevY = y1;
        for (int i = 1; i <= segments; i++) {
            double t = (double) i / segments;
            double u = 1 - t;
            int x = (int)(u * u * x1 + 2 * u * t * ctrlX + t * t * x2);
            int y = (int)(u * u * y1 + 2 * u * t * ctrlY + t * t * y2);
            g2d.drawLine(prevX, prevY, x, y);
            prevX = x;
            prevY = y;
        }
    }

    // Compute point on a quadratic bezier (for label/arrow positioning)
    private Point bezierPoint(int x1, int y1, int ctrlX, int ctrlY, int x2, int y2, double t) {
        double u = 1 - t;
        int x = (int)(u * u * x1 + 2 * u * t * ctrlX + t * t * x2);
        int y = (int)(u * u * y1 + 2 * u * t * ctrlY + t * t * y2);
        return new Point(x, y);
    }

    // Compute tangent of quadratic bezier at t
    private double[] bezierTangent(int x1, int y1, int ctrlX, int ctrlY, int x2, int y2, double t) {
        double tx = 2 * (1 - t) * (ctrlX - x1) + 2 * t * (x2 - ctrlX);
        double ty = 2 * (1 - t) * (ctrlY - y1) + 2 * t * (y2 - ctrlY);
        return new double[]{tx, ty};
    }
    
    private void drawSelfLoop(Graphics2D g2d, Point point, String label) {
        int x = point.x - STATE_RADIUS;
        int y = point.y - STATE_RADIUS * 2;
        int width = STATE_RADIUS * 2;
        int height = STATE_RADIUS * 2;
        
        g2d.setColor(Color.BLACK);
        g2d.drawArc(x, y, width, height, 0, 360);
        
        // Place arrow on loop (top-right quadrant) to indicate direction, using a small tangent
        double angle = Math.toRadians(-45); // -45 degrees (top-right)
        int arrowX = point.x + (int)((STATE_RADIUS) * Math.cos(angle));
        int arrowY = point.y - (int)((STATE_RADIUS + 4) * Math.sin(-angle));
        // Tangent approximate (clockwise direction)
        double dx = Math.cos(Math.toRadians(45));
        double dy = Math.sin(Math.toRadians(45));
        // Draw arrow head
        g2d.setColor(Color.BLACK);
        drawArrowHead(g2d, arrowX, arrowY, dx, -dy);

        // Draw a smaller arrow on the left side as well to show loop direction clearly
        int arrowX2 = point.x - (int)(STATE_RADIUS * Math.cos(angle));
        int arrowY2 = point.y - (int)(STATE_RADIUS * Math.sin(angle));
        drawSmallArrowHead(g2d, arrowX2, arrowY2, -dx, -dy);

        // Draw label near the top of the loop
        g2d.setColor(Color.BLUE);
        g2d.setFont(new Font("Arial", Font.PLAIN, 12));
        g2d.drawString(label, point.x + STATE_RADIUS - 10, point.y - STATE_RADIUS * 2 + 6);
    }
    
    private void drawArrowHead(Graphics2D g2d, int x, int y, double dx, double dy) {
        drawArrowHead(g2d, x, y, dx, dy, ARROW_SIZE);
    }

    private void drawSmallArrowHead(Graphics2D g2d, int x, int y, double dx, double dy) {
        drawSmallArrowHead(g2d, x, y, dx, dy, Math.max(4, ARROW_SIZE / 2));
    }

    private void drawArrowHead(Graphics2D g2d, int x, int y, double dx, double dy, int size) {
        double perpX = -dy;
        double perpY = dx;
        Polygon arrow = new Polygon();
        arrow.addPoint(x, y);
        arrow.addPoint(x - (int)(dx * size) + (int)(perpX * size / 2),
                      y - (int)(dy * size) + (int)(perpY * size / 2));
        arrow.addPoint(x - (int)(dx * size) - (int)(perpX * size / 2),
                      y - (int)(dy * size) - (int)(perpY * size / 2));

        Color oldColor = g2d.getColor();
        Stroke oldStroke = g2d.getStroke();
        g2d.fillPolygon(arrow);
        // Draw outline for higher contrast and visibility
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(1));
        g2d.drawPolygon(arrow);
        g2d.setColor(oldColor);
        g2d.setStroke(oldStroke);
    }

    private void drawSmallArrowHead(Graphics2D g2d, int x, int y, double dx, double dy, int size) {
        double perpX = -dy;
        double perpY = dx;
        Polygon arrow = new Polygon();
        arrow.addPoint(x, y);
        arrow.addPoint(x - (int)(dx * size) + (int)(perpX * size / 2),
                      y - (int)(dy * size) + (int)(perpY * size / 2));
        arrow.addPoint(x - (int)(dx * size) - (int)(perpX * size / 2),
                      y - (int)(dy * size) - (int)(perpY * size / 2));

        Color oldColor = g2d.getColor();
        Stroke oldStroke = g2d.getStroke();
        g2d.fillPolygon(arrow);
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(1));
        g2d.drawPolygon(arrow);
        g2d.setColor(oldColor);
        g2d.setStroke(oldStroke);
    }
    
    private void drawStates(Graphics2D g2d, Set<String> states, 
                           Set<String> finalStates, String startState,
                           Map<String, Point> positions, Options opts) {
        for (String state : states) {
            Point pos = positions.get(state);
            if (pos == null) continue;
            
            // Determine if state is highlighted
            boolean highlighted = opts != null && opts.highlightStates != null && opts.highlightStates.contains(state);

            // Determine state color
            Color fillColor;
            if (state.equals(startState) && finalStates.contains(state)) {
                fillColor = new Color(144, 238, 144); // Light green for start & final
            } else if (state.equals(startState)) {
                fillColor = Color.GREEN; // Green for start state
            } else if (finalStates.contains(state)) {
                fillColor = Color.RED; // Red for final states
            } else if (state.equals("∅") || state.equals("DEAD")) {
                fillColor = new Color(255, 100, 100); // Darker red for dead state
            } else {
                fillColor = Color.WHITE; // White for normal states
            }
            
            // Draw highlight halo if requested
            if (highlighted) {
                g2d.setColor(new Color(255, 255, 150));
                g2d.fillOval(pos.x - STATE_RADIUS - 6, pos.y - STATE_RADIUS - 6,
                             (STATE_RADIUS + 6) * 2, (STATE_RADIUS + 6) * 2);
            }

            // Draw state circle
            g2d.setColor(fillColor);
            g2d.fillOval(pos.x - STATE_RADIUS, pos.y - STATE_RADIUS,
                        STATE_RADIUS * 2, STATE_RADIUS * 2);
            
            // Draw border
            g2d.setColor(Color.BLACK);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawOval(pos.x - STATE_RADIUS, pos.y - STATE_RADIUS,
                        STATE_RADIUS * 2, STATE_RADIUS * 2);
            
            // Draw double circle for final states
            if (finalStates.contains(state)) {
                g2d.setColor(Color.BLACK);
                g2d.drawOval(pos.x - STATE_RADIUS + 5, pos.y - STATE_RADIUS + 5,
                           (STATE_RADIUS - 5) * 2, (STATE_RADIUS - 5) * 2);
            }
            
            // Draw state label (use symbol '∅' for dead state or expanded set if requested)
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.BOLD, 14));
            FontMetrics fm = g2d.getFontMetrics();
            String displayLabel = state;
            if (opts != null && opts.showExpandedDfaStates && opts.dfaStateToNfaSet != null && opts.dfaStateToNfaSet.containsKey(state)) {
                java.util.Set<String> sset = opts.dfaStateToNfaSet.get(state);
                java.util.List<String> ordered = new java.util.ArrayList<>(sset);
                java.util.Collections.sort(ordered);
                displayLabel = "{" + String.join(",", ordered) + "}";
            } else if (state.equals("∅") || state.equals("DEAD")) {
                // Use an explicit 'dead' label for clarity in diagrams
                displayLabel = "dead";
            }
            int textWidth = fm.stringWidth(displayLabel);
            int textHeight = fm.getHeight();
            g2d.drawString(displayLabel, pos.x - textWidth / 2, pos.y + textHeight / 4);
        }
    }
    
    private void drawStartArrow(Graphics2D g2d, Point startPos) {
        int arrowX = startPos.x - STATE_RADIUS - 50;
        int arrowY = startPos.y;
        
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2));
        
        // Draw arrow line
        g2d.drawLine(arrowX, arrowY, startPos.x - STATE_RADIUS, arrowY);
        
        // Draw arrow head
        Polygon arrowHead = new Polygon();
        arrowHead.addPoint(startPos.x - STATE_RADIUS, arrowY);
        arrowHead.addPoint(startPos.x - STATE_RADIUS - ARROW_SIZE, arrowY - ARROW_SIZE / 2);
        arrowHead.addPoint(startPos.x - STATE_RADIUS - ARROW_SIZE, arrowY + ARROW_SIZE / 2);
        g2d.fillPolygon(arrowHead);
        
        // Draw "start" label
        g2d.drawString("start", arrowX - 30, arrowY - 10);
    }

    // Expose last drawn positions (copy) so external UI can map clicks to states
    public Map<String, Point> getLastPositions() {
        return new HashMap<>(this.lastPositions);
    }

    /**
     * Small demo entry point so this class can be executed directly.
     * Generates a sample automaton visualization and writes it to test_outputs.
     */
    public static void main(String[] args) {
        try {
            java.util.Set<String> sts = new java.util.HashSet<>();
            sts.add("q0"); sts.add("q1");
            java.util.Set<String> alpha = new java.util.HashSet<>();
            alpha.add("a"); alpha.add("b"); alpha.add("c"); alpha.add("x"); alpha.add("y"); alpha.add("s");

            java.util.Map<String, java.util.Map<String, java.util.Set<String>>> trans = new java.util.HashMap<>();
            trans.put("q0", new java.util.HashMap<>());
            trans.put("q1", new java.util.HashMap<>());

            // q0 -> q1 with a,b,c
            trans.get("q0").put("a", new java.util.HashSet<>()); trans.get("q0").get("a").add("q1");
            trans.get("q0").put("b", new java.util.HashSet<>()); trans.get("q0").get("b").add("q1");
            trans.get("q0").put("c", new java.util.HashSet<>()); trans.get("q0").get("c").add("q1");
            // q1 -> q0 with x,y
            trans.get("q1").put("x", new java.util.HashSet<>()); trans.get("q1").get("x").add("q0");
            trans.get("q1").put("y", new java.util.HashSet<>()); trans.get("q1").get("y").add("q0");
            // self-loop on q0
            trans.get("q0").put("s", new java.util.HashSet<>()); trans.get("q0").get("s").add("q0");

            java.util.Set<String> fins = new java.util.HashSet<>(); fins.add("q1");
            NFA demo = new NFA(sts, alpha, trans, "q0", fins);

            AutomataVisualizer viz = new AutomataVisualizer();
            ImageIcon icon = viz.drawAutomaton(demo, "AutomataVisualizer Demo", 800, 600);

            java.awt.image.BufferedImage bi = new java.awt.image.BufferedImage(icon.getIconWidth(), icon.getIconHeight(), java.awt.image.BufferedImage.TYPE_INT_ARGB);
            java.awt.Graphics2D g = bi.createGraphics();
            g.drawImage(icon.getImage(), 0, 0, null);
            g.dispose();

            java.io.File out = new java.io.File("test_outputs");
            out.mkdirs();
            java.io.File f = new java.io.File(out, "automata_visualizer_demo.png");
            javax.imageio.ImageIO.write(bi, "png", f);

            System.out.println("Demo image written to: " + f.getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Demo failed: " + e.getMessage());
            System.exit(1);
        }
    }
}