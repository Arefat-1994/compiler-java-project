import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.ArrayList;


import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

public class Main extends JFrame {
    private NFA nfa;
    private DFA dfa;
    private DFA minimizedDfa;
    
   
    private JTabbedPane tabbedPane;
    private JTextArea nfaTextArea, dfaTextArea, minimizedTextArea;
    private JLabel nfaImageLabel, dfaImageLabel, minimizedImageLabel;
    private JTextField regexField, testStringField;
    private JTextArea historyArea;
    private JLabel statusLabel;
    
    
    private AutomataVisualizer visualizer = new AutomataVisualizer();
    
    private AutomataVisualizer.Options vizOptions = new AutomataVisualizer.Options();
    
    private NFAToDFAConverter lastConverter = null;
    
   
    private JCheckBox cbShowLegend, cbDualArrows, cbMidArrow, cbExpandedDfa;
    private JButton forwardColorBtn, backwardColorBtn;
    
   
    private List<String> testHistory = new ArrayList<>();
    
    
    private static final Color PRIMARY_COLOR = new Color(52, 152, 219);
    private static final Color SUCCESS_COLOR = new Color(46, 204, 113);
    private static final Color ERROR_COLOR = new Color(231, 76, 60);
    private static final Color WARNING_COLOR = new Color(241, 196, 15);
    private static final Color BG_COLOR = new Color(245, 245, 245);
    
    public Main() {
        setTitle("Compiler Project Group 1 - NFA to DFA Converter");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 900);
        setLocationRelativeTo(null);
        
       
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
           
        }
        
        initComponents();
        setupMenuBar();
        setupEventListeners();
        setupKeyboardShortcuts();
    }
    
    private void initComponents() {
       
        Container container = getContentPane();
        container.setLayout(new BorderLayout(5, 5));
        container.setBackground(BG_COLOR);
        
        JPanel topPanel = createStyledPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
       
        JPanel regexPanel = createStyledPanel();
        regexPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        regexPanel.setBorder(BorderFactory.createTitledBorder("Regular Expression Input"));
        
        JLabel regexLabel = new JLabel("Enter Regex:");
        regexLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        regexField = new JTextField(35);
        regexField.setFont(new Font("Consolas", Font.PLAIN, 12));
        JButton regexSubmitBtn = createStyledButton("Convert to NFA", PRIMARY_COLOR);
        JButton regexCancelBtn = createStyledButton("Clear", Color.GRAY);
        JButton loadImageBtn = createStyledButton("Load Image", PRIMARY_COLOR);
        
        regexPanel.add(regexLabel);
        regexPanel.add(regexField);
        regexPanel.add(regexSubmitBtn);
        regexPanel.add(regexCancelBtn);
        regexPanel.add(loadImageBtn);
        
       
        statusLabel = new JLabel("Ready");
        statusLabel.setForeground(PRIMARY_COLOR);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        regexPanel.add(statusLabel);
        
        topPanel.add(regexPanel);
        
       
        JPanel quickPanel = createStyledPanel();
        quickPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 10));
        quickPanel.setBorder(BorderFactory.createTitledBorder("Quick Actions"));
        
        JButton manualNfaBtn = createStyledButton("Manual NFA Input", PRIMARY_COLOR);
        JButton manualDfaBtn = createStyledButton("Manual DFA Input", PRIMARY_COLOR);
        JButton loadJsonBtn = createStyledButton("Load JSON", SUCCESS_COLOR);
        JButton saveJsonBtn = createStyledButton("Save JSON", SUCCESS_COLOR);
        JButton convertBtn = createStyledButton("NFA → DFA", WARNING_COLOR);
        JButton minimizeBtn = createStyledButton("Minimize DFA", WARNING_COLOR);
        
        quickPanel.add(manualNfaBtn);
        quickPanel.add(manualDfaBtn);
        quickPanel.add(loadJsonBtn);
        quickPanel.add(saveJsonBtn);
        quickPanel.add(convertBtn);
        quickPanel.add(minimizeBtn);
        
        topPanel.add(quickPanel);
        
        
        JPanel testPanel = createStyledPanel();
        testPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 10));
        testPanel.setBorder(BorderFactory.createTitledBorder("Test Strings"));
        
        JLabel testLabel = new JLabel("Test String:");
        testLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        testStringField = new JTextField(25);
        testStringField.setFont(new Font("Consolas", Font.PLAIN, 12));
        JButton testBtn = createStyledButton("Test", SUCCESS_COLOR);
        JButton testMultipleBtn = createStyledButton("Test Multiple", SUCCESS_COLOR);
        JButton genTestBtn = createStyledButton("Generate Tests", PRIMARY_COLOR);
        
        testPanel.add(testLabel);
        testPanel.add(testStringField);
        testPanel.add(testBtn);
        testPanel.add(testMultipleBtn);
        testPanel.add(genTestBtn);
        
        topPanel.add(testPanel);
        
        
        JPanel graphStylePanel = createStyledPanel();
        graphStylePanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        graphStylePanel.setBorder(BorderFactory.createTitledBorder("Graph Style"));

        cbShowLegend = new JCheckBox("Show Legend", vizOptions.showLegend);
        cbDualArrows = new JCheckBox("Dual Arrows", vizOptions.dualArrows);
        cbMidArrow = new JCheckBox("Mid Arrow", vizOptions.midArrow);
        cbExpandedDfa = new JCheckBox("Expanded DFA States", vizOptions.showExpandedDfaStates);

        cbShowLegend.setBackground(BG_COLOR);
        cbDualArrows.setBackground(BG_COLOR);
        cbMidArrow.setBackground(BG_COLOR);
        cbExpandedDfa.setBackground(BG_COLOR);

        forwardColorBtn = new JButton("Forward Color");
        backwardColorBtn = new JButton("Backward Color");
        forwardColorBtn.setBackground(vizOptions.forwardColor);
        backwardColorBtn.setBackground(vizOptions.backwardColor);
        forwardColorBtn.setOpaque(true);
        backwardColorBtn.setOpaque(true);
        forwardColorBtn.setBorderPainted(false);
        backwardColorBtn.setBorderPainted(false);

        graphStylePanel.add(cbShowLegend);
        graphStylePanel.add(cbDualArrows);
        graphStylePanel.add(cbMidArrow);
        graphStylePanel.add(cbExpandedDfa);
        graphStylePanel.add(forwardColorBtn);
        graphStylePanel.add(backwardColorBtn);

       
        cbShowLegend.addActionListener(e -> { vizOptions.showLegend = cbShowLegend.isSelected(); refreshVisualizations(); });
        cbDualArrows.addActionListener(e -> { vizOptions.dualArrows = cbDualArrows.isSelected(); refreshVisualizations(); });
        cbMidArrow.addActionListener(e -> { vizOptions.midArrow = cbMidArrow.isSelected(); refreshVisualizations(); });
        cbExpandedDfa.addActionListener(e -> { vizOptions.showExpandedDfaStates = cbExpandedDfa.isSelected(); refreshVisualizations(); });

        forwardColorBtn.addActionListener(e -> {
            Color chosen = JColorChooser.showDialog(this, "Select forward edge color", vizOptions.forwardColor);
            if (chosen != null) { vizOptions.forwardColor = chosen; forwardColorBtn.setBackground(chosen); refreshVisualizations(); }
        });
        backwardColorBtn.addActionListener(e -> {
            Color chosen = JColorChooser.showDialog(this, "Select backward edge color", vizOptions.backwardColor);
            if (chosen != null) { vizOptions.backwardColor = chosen; backwardColorBtn.setBackground(chosen); refreshVisualizations(); }
        });

        topPanel.add(graphStylePanel);
        
        container.add(topPanel, BorderLayout.NORTH);
        
        
        tabbedPane = new JTabbedPane();
        tabbedPane.setTabPlacement(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
       
        JPanel nfaTab = createTab("NFA");
        nfaTextArea = new JTextArea();
        nfaImageLabel = new JLabel();
        setupTabPanel(nfaTab, nfaTextArea, nfaImageLabel);
        tabbedPane.addTab("NFA", nfaTab);
        
        
        JPanel dfaTab = createTab("DFA");
        dfaTextArea = new JTextArea();
        dfaImageLabel = new JLabel();
        setupTabPanel(dfaTab, dfaTextArea, dfaImageLabel);
        tabbedPane.addTab("DFA", dfaTab);
        
        
        JPanel minimizedTab = createTab("Minimized DFA");
        minimizedTextArea = new JTextArea();
        minimizedImageLabel = new JLabel();
        setupTabPanel(minimizedTab, minimizedTextArea, minimizedImageLabel);
        tabbedPane.addTab("Minimized DFA", minimizedTab);
        
        container.add(tabbedPane, BorderLayout.CENTER);
        
        dfaImageLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { handleImageClick("DFA", e, dfaImageLabel); }
        });
        nfaImageLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { handleImageClick("NFA", e, nfaImageLabel); }
        });
        minimizedImageLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { handleImageClick("Minimized DFA", e, minimizedImageLabel); }
        });
        
       
        JPanel historyPanel = createStyledPanel();
        historyPanel.setLayout(new BorderLayout());
        historyPanel.setBorder(BorderFactory.createTitledBorder("Test History"));
        historyPanel.setPreferredSize(new Dimension(300, 150));
        
        JPanel historyButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton clearHistoryBtn = createStyledButton("Clear History", ERROR_COLOR);
        JButton saveHistoryBtn = createStyledButton("Save History", SUCCESS_COLOR);
        historyButtons.add(clearHistoryBtn);
        historyButtons.add(saveHistoryBtn);
        
        historyArea = new JTextArea(6, 50);
        historyArea.setFont(new Font("Consolas", Font.PLAIN, 11));
        historyArea.setBackground(Color.WHITE);
        JScrollPane historyScroll = new JScrollPane(historyArea);
        historyScroll.setBorder(BorderFactory.createEmptyBorder());
        
        historyPanel.add(historyButtons, BorderLayout.NORTH);
        historyPanel.add(historyScroll, BorderLayout.CENTER);
        
        container.add(historyPanel, BorderLayout.SOUTH);
        
        
        regexSubmitBtn.addActionListener(e -> convertRegexToNFA());
        regexCancelBtn.addActionListener(e -> {
            regexField.setText("");
            regexField.requestFocus();
        });
        loadImageBtn.addActionListener(e -> loadImage());
        manualNfaBtn.addActionListener(e -> showManualInputDialog("NFA"));
        manualDfaBtn.addActionListener(e -> showManualInputDialog("DFA"));
        loadJsonBtn.addActionListener(e -> loadJSON());
        saveJsonBtn.addActionListener(e -> saveJSON());
        convertBtn.addActionListener(e -> convertNFAToDFA());
        minimizeBtn.addActionListener(e -> minimizeDFA());
        testBtn.addActionListener(e -> testString());
        testMultipleBtn.addActionListener(e -> showMultipleTestDialog());
        genTestBtn.addActionListener(e -> generateTestCases());
        clearHistoryBtn.addActionListener(e -> clearHistory());
        saveHistoryBtn.addActionListener(e -> saveHistory());
        
        
        regexField.addActionListener(e -> convertRegexToNFA());
        testStringField.addActionListener(e -> testString());
    }
    
    private JPanel createStyledPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        return panel;
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 11));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        return button;
    }
    
    private JPanel createTab(String title) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panel.setBackground(BG_COLOR);
        return panel;
    }
    
    private void setupTabPanel(JPanel tab, JTextArea textArea, JLabel imageLabel) {
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.4);
        splitPane.setDividerLocation(450);
        splitPane.setDividerSize(5);
        
       
        textArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        textArea.setEditable(false);
        textArea.setBackground(Color.WHITE);
        JScrollPane textScroll = new JScrollPane(textArea);
        textScroll.setBorder(BorderFactory.createTitledBorder("Details"));
        
      
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setVerticalAlignment(SwingConstants.CENTER);
        imageLabel.setBorder(BorderFactory.createTitledBorder("Visualization"));
        imageLabel.setBackground(Color.WHITE);
        imageLabel.setOpaque(true);
        JScrollPane imageScroll = new JScrollPane(imageLabel);
        
       
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(imageScroll, BorderLayout.CENTER);
        JPanel bottomBtnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton saveGraphBtn = createStyledButton("Save Graph", SUCCESS_COLOR);
        saveGraphBtn.addActionListener(e -> saveGraphForLabel(imageLabel));
        bottomBtnPanel.add(saveGraphBtn);
        rightPanel.add(bottomBtnPanel, BorderLayout.SOUTH);
        
        splitPane.setLeftComponent(textScroll);
        splitPane.setRightComponent(rightPanel);
        
        tab.add(splitPane, BorderLayout.CENTER);
    }
    
    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(Color.WHITE);
        
        
        JMenu fileMenu = new JMenu("File");
        fileMenu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JMenuItem newNfaItem = new JMenuItem("New NFA Input");
        JMenuItem newDfaItem = new JMenuItem("New DFA Input");
        JMenuItem loadJsonItem = new JMenuItem("Load JSON");
        JMenuItem saveJsonItem = new JMenuItem("Save JSON");
        JMenuItem saveGraphItem = new JMenuItem("Save Graph");
        JMenuItem exitItem = new JMenuItem("Exit");
        
        fileMenu.add(newNfaItem);
        fileMenu.add(newDfaItem);
        fileMenu.addSeparator();
        fileMenu.add(loadJsonItem);
        fileMenu.add(saveJsonItem);
        fileMenu.add(saveGraphItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
       
        JMenu editMenu = new JMenu("Edit");
        editMenu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JMenuItem addStateItem = new JMenuItem("Add State");
        JMenuItem addTransitionItem = new JMenuItem("Add Transition");
        JMenuItem clearAllItem = new JMenuItem("Clear All");
        
        editMenu.add(addStateItem);
        editMenu.add(addTransitionItem);
        editMenu.addSeparator();
        editMenu.add(clearAllItem);
        
      
        JMenu convertMenu = new JMenu("Convert");
        convertMenu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JMenuItem nfaToDfaItem = new JMenuItem("NFA to DFA");
        JMenuItem dfaToNfaItem = new JMenuItem("DFA to NFA");
        JMenuItem minimizeDfaItem = new JMenuItem("Minimize DFA");
        
        convertMenu.add(nfaToDfaItem);
        convertMenu.add(dfaToNfaItem);
        convertMenu.add(minimizeDfaItem);
        
        
        JMenu viewMenu = new JMenu("View");
        viewMenu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JMenuItem viewNfaItem = new JMenuItem("NFA Graph");
        JMenuItem viewDfaItem = new JMenuItem("DFA Graph");
        JMenuItem viewMinimizedItem = new JMenuItem("Minimized DFA Graph");
        JMenuItem viewDetailsItem = new JMenuItem("View Details");
        
        viewMenu.add(viewNfaItem);
        viewMenu.add(viewDfaItem);
        viewMenu.add(viewMinimizedItem);
        viewMenu.addSeparator();
        viewMenu.add(viewDetailsItem);
        
       
        JMenu testMenu = new JMenu("Test");
        testMenu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JMenuItem testStringItem = new JMenuItem("Test String");
        JMenuItem testMultipleItem = new JMenuItem("Test Multiple Strings");
        JMenuItem generateTestsItem = new JMenuItem("Generate Test Cases");
        
        testMenu.add(testStringItem);
        testMenu.add(testMultipleItem);
        testMenu.add(generateTestsItem);
        
        
        JMenu helpMenu = new JMenu("Help");
        helpMenu.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JMenuItem aboutItem = new JMenuItem("About");
        JMenuItem docsItem = new JMenuItem("Documentation");
        
        helpMenu.add(aboutItem);
        helpMenu.add(docsItem);
        
        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(convertMenu);
        menuBar.add(viewMenu);
        menuBar.add(testMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
        
        
        newNfaItem.addActionListener(e -> showManualInputDialog("NFA"));
        newDfaItem.addActionListener(e -> showManualInputDialog("DFA"));
        loadJsonItem.addActionListener(e -> loadJSON());
        saveJsonItem.addActionListener(e -> saveJSON());
        saveGraphItem.addActionListener(e -> saveGraph());
        exitItem.addActionListener(e -> exitApp());
        
        addStateItem.addActionListener(e -> addStateDialog());
        addTransitionItem.addActionListener(e -> addTransitionDialog());
        clearAllItem.addActionListener(e -> clearAll());
        
        nfaToDfaItem.addActionListener(e -> convertNFAToDFA());
        dfaToNfaItem.addActionListener(e -> convertDFAToNFA());
        minimizeDfaItem.addActionListener(e -> minimizeDFA());
        
        viewNfaItem.addActionListener(e -> tabbedPane.setSelectedIndex(0));
        viewDfaItem.addActionListener(e -> tabbedPane.setSelectedIndex(1));
        viewMinimizedItem.addActionListener(e -> tabbedPane.setSelectedIndex(2));
        viewDetailsItem.addActionListener(e -> showDetails());
        
        testStringItem.addActionListener(e -> testString());
        testMultipleItem.addActionListener(e -> showMultipleTestDialog());
        generateTestsItem.addActionListener(e -> generateTestCases());
        
        aboutItem.addActionListener(e -> showAbout());
        docsItem.addActionListener(e -> showDocumentation());
    }
    
    private void setupEventListeners() {
       
    }
    
    private void setupKeyboardShortcuts() {
      
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), "newNFA");
        getRootPane().getActionMap().put("newNFA", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showManualInputDialog("NFA");
            }
        });
        
       
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "saveJSON");
        getRootPane().getActionMap().put("saveJSON", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveJSON();
            }
        });
        
        
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
            .put(KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK), "loadJSON");
        getRootPane().getActionMap().put("loadJSON", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadJSON();
            }
        });
    }
    

    
    private void convertRegexToNFA() {
        String regex = regexField.getText().trim();
        if (regex.isEmpty()) {
            showError("Please enter a regular expression", "Input Error");
            return;
        }
        
        try {
            statusLabel.setText("Converting regex to NFA...");
            statusLabel.setForeground(PRIMARY_COLOR);
            statusLabel.repaint();
            
            RegexToNFA converter = new RegexToNFA();
            nfa = converter.convert(regex);
            displayAutomaton("NFA", nfa, nfaTextArea, nfaImageLabel);
            statusLabel.setText("✓ NFA created from regex");
            statusLabel.setForeground(SUCCESS_COLOR);
        } catch (Exception e) {
            statusLabel.setText("✗ Error: " + e.getMessage());
            statusLabel.setForeground(ERROR_COLOR);
            showError("Error converting regex: " + e.getMessage(), "Conversion Error");
        }
    }
    
    
    private void minimizeDFA() {
        if (dfa == null) {
            showError("No DFA available for minimization", "Error");
            return;
        }
        
        try {
            statusLabel.setText("Minimizing DFA...");
            statusLabel.setForeground(PRIMARY_COLOR);
            statusLabel.repaint();
            
            DFAMinimizer minimizer = new DFAMinimizer();
            minimizedDfa = minimizer.minimize(dfa);
            displayAutomaton("Minimized DFA", minimizedDfa, minimizedTextArea, minimizedImageLabel);
            
            java.util.List<String> steps = minimizer.getMinimizationSteps();
            StringBuilder stepsText = new StringBuilder();
            stepsText.append("=== DFA Minimization Steps (Hopcroft's Algorithm) ===\n\n");
            for (int i = 0; i < steps.size(); i++) {
                stepsText.append(i + 1).append(". ").append(steps.get(i)).append("\n");
            }
            stepsText.append("\n=== Comparison ===\n");
            stepsText.append("Original DFA States: ").append(dfa.getStates().size()).append("\n");
            stepsText.append("Minimized DFA States: ").append(minimizedDfa.getStates().size()).append("\n");
            stepsText.append("Reduction: ").append(dfa.getStates().size() - minimizedDfa.getStates().size())
                    .append(" states removed\n");
            
            minimizedTextArea.setText(stepsText.toString() + "\n" + minimizedTextArea.getText());
            
            statusLabel.setText("✓ DFA minimized (" + minimizedDfa.getStates().size() + " states)");
            statusLabel.setForeground(SUCCESS_COLOR);
        } catch (Exception e) {
            statusLabel.setText("✗ Error: " + e.getMessage());
            statusLabel.setForeground(ERROR_COLOR);
            showError("Error minimizing DFA: " + e.getMessage(), "Minimization Error");
        }
    }
    
    private void displayAutomaton(String type, Object automaton, JTextArea textArea, JLabel imageLabel) {
        StringBuilder details = new StringBuilder();
        details.append("=== ").append(type).append(" Details ===\n\n");
        
        if (automaton instanceof NFA) {
            NFA n = (NFA) automaton;
            details.append("States: ").append(n.getStates()).append("\n");
            details.append("Alphabet: ").append(n.getAlphabet()).append("\n");
            details.append("Start State: ").append(n.getStartState()).append("\n");
            details.append("Final States: ").append(n.getFinalStates()).append("\n\n");
            details.append("Transitions:\n");
            for (Map.Entry<String, Map<String, Set<String>>> entry : n.getTransitions().entrySet()) {
                for (Map.Entry<String, Set<String>> trans : entry.getValue().entrySet()) {
                    details.append(entry.getKey()).append(" --")
                           .append(trans.getKey()).append("--> ")
                           .append(trans.getValue()).append("\n");
                }
            }
        } else if (automaton instanceof DFA) {
            DFA d = (DFA) automaton;
            details.append("States: ").append(d.getStates()).append("\n");
            details.append("Alphabet: ").append(d.getAlphabet()).append("\n");
            details.append("Start State: ").append(d.getStartState()).append("\n");
            details.append("Final States: ").append(d.getFinalStates()).append("\n\n");
            details.append("Transitions:\n");
            for (Map.Entry<String, Map<String, String>> entry : d.getTransitions().entrySet()) {
                for (Map.Entry<String, String> trans : entry.getValue().entrySet()) {
                    details.append(entry.getKey()).append(" --")
                           .append(trans.getKey()).append("--> ")
                           .append(trans.getValue()).append("\n");
                }
            }
        }
        
        textArea.setText(details.toString());
        
        
        AutomataVisualizer.Options opts = new AutomataVisualizer.Options();
       
        opts.showLegend = vizOptions.showLegend;
        opts.dualArrows = vizOptions.dualArrows;
        opts.midArrow = vizOptions.midArrow;
        opts.showExpandedDfaStates = vizOptions.showExpandedDfaStates;
        opts.forwardColor = vizOptions.forwardColor;
        opts.backwardColor = vizOptions.backwardColor; 
        opts.highlightStates = vizOptions.highlightStates;

        
        if (automaton instanceof DFA && lastConverter != null) {
            opts.dfaStateToNfaSet = lastConverter.getStateToNfaSet();
        }

        ImageIcon image = visualizer.drawAutomaton(automaton, type, 700, 500, opts);
        imageLabel.setIcon(image);
        imageLabel.revalidate();
        imageLabel.repaint();
    }
    
    private void testString() {
        int tabIndex = tabbedPane.getSelectedIndex();
        Object automaton = null;
        String type = "";
        
        switch (tabIndex) {
            case 0:
                automaton = nfa;
                type = "NFA";
                break;
            case 1:
                automaton = dfa;
                type = "DFA";
                break;
            case 2:
                automaton = minimizedDfa;
                type = "Minimized DFA";
                break;
        }
        
        if (automaton == null) {
            showError("No automaton available for testing", "Error");
            return;
        }
        
        String testString = testStringField.getText().trim();
        if (testString.isEmpty()) {
            showError("Please enter a test string", "Input Error");
            return;
        }
        
        TestResult result;
        
        if (automaton instanceof NFA) {
            result = ((NFA) automaton).testString(testString);
        } else {
            result = ((DFA) automaton).testString(testString);
        }
        
        String status = result.isAccepted() ? "ACCEPTED" : "REJECTED";
        
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        String timestamp = sdf.format(new Date());
        String logEntry = String.format("[%s] %s: '%s' -> %s\nPath: %s\n%s\n",
            timestamp, type, testString, status, result.getMessage(), "-".repeat(50));
        
        historyArea.append(logEntry);
        testHistory.add(logEntry);
        
        
        historyArea.setCaretPosition(historyArea.getDocument().getLength());
        
        JOptionPane.showMessageDialog(this,
            String.format("Test Result:\nString: '%s'\nResult: %s\n\nPath:\n%s",
                testString, status, result.getMessage()),
            "Test Result", result.isAccepted() ? 
                JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }

    private void refreshVisualizations() {
        if (nfa != null) displayAutomaton("NFA", nfa, nfaTextArea, nfaImageLabel);
        if (dfa != null) displayAutomaton("DFA", dfa, dfaTextArea, dfaImageLabel);
        if (minimizedDfa != null) displayAutomaton("Minimized DFA", minimizedDfa, minimizedTextArea, minimizedImageLabel);
    }

    private void handleImageClick(String type, MouseEvent e, JLabel imageLabel) {
        Icon ico = imageLabel.getIcon();
        if (ico == null) return;
        int imgW = ico.getIconWidth();
        int imgH = ico.getIconHeight();
        int offsetX = (imageLabel.getWidth() - imgW) / 2;
        int offsetY = (imageLabel.getHeight() - imgH) / 2;
        int x = e.getX() - offsetX;
        int y = e.getY() - offsetY;
        if (x < 0 || y < 0 || x > imgW || y > imgH) return;

        Map<String, Point> positions = visualizer.getLastPositions();
        if (positions == null || positions.isEmpty()) return;

        String nearest = null;
        double bestDist = Double.MAX_VALUE;
        for (Map.Entry<String, Point> ent : positions.entrySet()) {
            String st = ent.getKey();
            Point p = ent.getValue();
            double dx = p.x - x;
            double dy = p.y - y;
            double d = Math.sqrt(dx*dx + dy*dy);
            if (d < bestDist) { bestDist = d; nearest = st; }
        }
        final int HIT_THRESHOLD = 40;
        if (nearest == null || bestDist > HIT_THRESHOLD) {
           
            if (e.getClickCount() == 2) {
                vizOptions.highlightStates.clear();
                refreshVisualizations();
                statusLabel.setText("Highlight cleared");
            }
            return;
        }

        if (e.getClickCount() == 2) {
            vizOptions.highlightStates.clear();
            refreshVisualizations();
            statusLabel.setText("Highlight cleared");
            return;
        }

        java.util.Set<String> hset = new java.util.HashSet<>();
        hset.add(nearest);
        if ((type.equals("DFA") || type.equals("Minimized DFA")) && lastConverter != null) {
            Map<String, java.util.Set<String>> m = lastConverter.getStateToNfaSet();
            if (m != null && m.containsKey(nearest)) {
                hset.addAll(m.get(nearest));
            }
        }

        vizOptions.highlightStates = hset;
        refreshVisualizations();
        statusLabel.setText("Highlighted: " + nearest);
    }
    
   
    
    private void showManualInputDialog(String type) {
        ManualInputDialog dialog = new ManualInputDialog(this, type);
        dialog.setVisible(true);
    }
    
    private void showMultipleTestDialog() {
        if (nfa == null && dfa == null && minimizedDfa == null) {
            showError("No automaton available for testing", "Error");
            return;
        }
        
        MultipleTestDialog dialog = new MultipleTestDialog(this, 
            nfa != null ? nfa : (dfa != null ? dfa : minimizedDfa));
        dialog.setVisible(true);
    }
    
    private void addStateDialog() {
        String state = JOptionPane.showInputDialog(this, "Enter state name:", 
            "Add State", JOptionPane.QUESTION_MESSAGE);
        
        if (state != null && !state.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "State '" + state + "' would be added", 
                "Add State", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void addTransitionDialog() {
        JDialog dialog = new JDialog(this, "Add Transition", true);
        dialog.setLayout(new GridLayout(4, 2, 10, 10));
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);
        
        dialog.add(new JLabel("From State:"));
        JTextField fromField = new JTextField();
        dialog.add(fromField);
        
        dialog.add(new JLabel("Symbol:"));
        JTextField symbolField = new JTextField();
        dialog.add(symbolField);
        
        dialog.add(new JLabel("To State(s):"));
        JTextField toField = new JTextField();
        dialog.add(toField);
        
        JButton addBtn = new JButton("Add");
        JButton cancelBtn = new JButton("Cancel");
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(addBtn);
        buttonPanel.add(cancelBtn);
        
        dialog.add(new JLabel());
        dialog.add(buttonPanel);
        
        addBtn.addActionListener(e -> {
            dialog.dispose();
        });
        
        cancelBtn.addActionListener(e -> dialog.dispose());
        
        dialog.setVisible(true);
    }
    
    private void showDetails() {
        int tabIndex = tabbedPane.getSelectedIndex();
        Object automaton = null;
        String type = "";
        
        switch (tabIndex) {
            case 0:
                automaton = nfa;
                type = "NFA";
                break;
            case 1:
                automaton = dfa;
                type = "DFA";
                break;
            case 2:
                automaton = minimizedDfa;
                type = "Minimized DFA";
                break;
        }
        
        if (automaton == null) {
            showError("No automaton available", "Error");
            return;
        }
        
        String details;
        if (automaton instanceof NFA) {
            NFA n = (NFA) automaton;
            details = String.format(
                "NFA Details:\n" +
                "============\n" +
                "States: %d\n" +
                "Alphabet Size: %d\n" +
                "Start State: %s\n" +
                "Final States: %d\n" +
                "Transitions: %d",
                n.getStates().size(), n.getAlphabet().size(),
                n.getStartState(), n.getFinalStates().size(),
                countTransitions(n.getTransitions()));
        } else {
            DFA d = (DFA) automaton;
            details = String.format(
                "DFA Details:\n" +
                "============\n" +
                "States: %d\n" +
                "Alphabet Size: %d\n" +
                "Start State: %s\n" +
                "Final States: %d\n" +
                "Transitions: %d",
                d.getStates().size(), d.getAlphabet().size(),
                d.getStartState(), d.getFinalStates().size(),
                countTransitions(d.getTransitions()));
        }
        
        JOptionPane.showMessageDialog(this, details, type + " Details", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private int countTransitions(Map<String, ?> transitions) {
        int count = 0;
        for (Map.Entry<String, ?> entry : transitions.entrySet()) {
            if (entry.getValue() instanceof Map) {
                count += ((Map<?, ?>) entry.getValue()).size();
            }
        }
        return count;
    }
    
   
    
    private void loadJSON() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "JSON files", "json"));
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                Scanner scanner = new Scanner(file);
                StringBuilder jsonContent = new StringBuilder();
                while (scanner.hasNextLine()) {
                    jsonContent.append(scanner.nextLine()).append("\n");
                }
                scanner.close();
                
                String content = jsonContent.toString();
                
               
                if (content.contains("\"type\": \"NFA\"")) {
                    parseNFAFromJSON(content);
                } else if (content.contains("\"type\": \"DFA\"")) {
                    parseDFAFromJSON(content);
                } else {
                    
                    if (content.contains("\"transitions\"")) {
                        
                        if (content.contains("Set") || content.contains("[")) {
                            parseNFAFromJSON(content);
                        } else {
                            parseDFAFromJSON(content);
                        }
                    } else {
                        throw new Exception("Invalid JSON format: Could not determine automaton type");
                    }
                }
                
                statusLabel.setText("✓ JSON loaded successfully");
                statusLabel.setForeground(SUCCESS_COLOR);
            } catch (Exception e) {
                statusLabel.setText("✗ Error loading JSON");
                statusLabel.setForeground(ERROR_COLOR);
                showError("Error loading JSON: " + e.getMessage(), "Error");
            }
        }
    }
    
    private void parseNFAFromJSON(String json) throws Exception {
        Set<String> states = new HashSet<>();
        Set<String> alphabet = new HashSet<>();
        String startState = "";
        Set<String> finalStates = new HashSet<>();
        Map<String, Map<String, Set<String>>> transitions = new HashMap<>();
        
        
        if (!json.contains("\"type\": \"NFA\"")) {
            throw new Exception("Not a valid NFA JSON file");
        }
        
        
        int statesStart = json.indexOf("\"states\": [") + 10;
        int statesEnd = json.indexOf("]", statesStart);
        if (statesStart > 9 && statesEnd > statesStart) {
            String statesStr = json.substring(statesStart, statesEnd);
            for (String s : statesStr.split(",")) {
                s = s.trim().replaceAll("\"|\\[|\\]", "");
                if (!s.isEmpty()) states.add(s);
            }
        }
        
        
        int alphaStart = json.indexOf("\"alphabet\": [") + 13;
        int alphaEnd = json.indexOf("]", alphaStart);
        if (alphaStart > 12 && alphaEnd > alphaStart) {
            String alphaStr = json.substring(alphaStart, alphaEnd);
            for (String s : alphaStr.split(",")) {
                s = s.trim().replaceAll("\"|\\[|\\]", "");
                if (!s.isEmpty()) alphabet.add(s);
            }
        }
        
        
        int startStart = json.indexOf("\"startState\": \"") + 16;
        int startEnd = json.indexOf("\"", startStart);
        if (startStart > 15 && startEnd > startStart) {
            startState = json.substring(startStart, startEnd);
        }
        
        
        int finalsStart = json.indexOf("\"finalStates\": [") + 16;
        int finalsEnd = json.indexOf("]", finalsStart);
        if (finalsStart > 15 && finalsEnd > finalsStart) {
            String finalsStr = json.substring(finalsStart, finalsEnd);
            for (String s : finalsStr.split(",")) {
                s = s.trim().replaceAll("\"|\\[|\\]", "");
                if (!s.isEmpty()) finalStates.add(s);
            }
        }
        
       
        int transStart = json.indexOf("\"transitions\": {");
        if (transStart > 0) {
            
            int braceCount = 1;
            int pos = transStart + 15;
            boolean inString = false;
            boolean escaped = false;
            
            while (pos < json.length() && braceCount > 0) {
                char c = json.charAt(pos);
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    inString = !inString;
                } else if (!inString) {
                    if (c == '{') braceCount++;
                    else if (c == '}') braceCount--;
                }
                pos++;
            }
            
            if (braceCount == 0) {
                String transSection = json.substring(transStart + 15, pos - 1);
                parseNFATransitions(transSection, transitions, states);
            }
        }
        
        if (states.isEmpty() || alphabet.isEmpty() || startState.isEmpty()) {
            throw new Exception("Invalid JSON: Missing required fields (states, alphabet, startState)");
        }
        
        nfa = new NFA(states, alphabet, transitions, startState, finalStates);
        displayAutomaton("NFA", nfa, nfaTextArea, nfaImageLabel);
    }
    
    private void parseDFAFromJSON(String json) throws Exception {
        Set<String> states = new HashSet<>();
        Set<String> alphabet = new HashSet<>();
        String startState = "";
        Set<String> finalStates = new HashSet<>();
        Map<String, Map<String, String>> transitions = new HashMap<>();
        
       
        if (!json.contains("\"type\": \"DFA\"")) {
            throw new Exception("Not a valid DFA JSON file");
        }
        
       
        int statesStart = json.indexOf("\"states\": [") + 10;
        int statesEnd = json.indexOf("]", statesStart);
        if (statesStart > 9 && statesEnd > statesStart) {
            String statesStr = json.substring(statesStart, statesEnd);
            for (String s : statesStr.split(",")) {
                s = s.trim().replaceAll("\"|\\[|\\]", "");
                if (!s.isEmpty()) states.add(s);
            }
        }
        
       
        int alphaStart = json.indexOf("\"alphabet\": [") + 13;
        int alphaEnd = json.indexOf("]", alphaStart);
        if (alphaStart > 12 && alphaEnd > alphaStart) {
            String alphaStr = json.substring(alphaStart, alphaEnd);
            for (String s : alphaStr.split(",")) {
                s = s.trim().replaceAll("\"|\\[|\\]", "");
                if (!s.isEmpty()) alphabet.add(s);
            }
        }
        
       
        int startStart = json.indexOf("\"startState\": \"") + 16;
        int startEnd = json.indexOf("\"", startStart);
        if (startStart > 15 && startEnd > startStart) {
            startState = json.substring(startStart, startEnd);
        }
        
        
        int finalsStart = json.indexOf("\"finalStates\": [") + 16;
        int finalsEnd = json.indexOf("]", finalsStart);
        if (finalsStart > 15 && finalsEnd > finalsStart) {
            String finalsStr = json.substring(finalsStart, finalsEnd);
            for (String s : finalsStr.split(",")) {
                s = s.trim().replaceAll("\"|\\[|\\]", "");
                if (!s.isEmpty()) finalStates.add(s);
            }
        }
        
        
        int transStart = json.indexOf("\"transitions\": {");
        if (transStart > 0) {
           
            int braceCount = 1;
            int pos = transStart + 15;
            boolean inString = false;
            boolean escaped = false;
            
            while (pos < json.length() && braceCount > 0) {
                char c = json.charAt(pos);
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    inString = !inString;
                } else if (!inString) {
                    if (c == '{') braceCount++;
                    else if (c == '}') braceCount--;
                }
                pos++;
            }
            
            if (braceCount == 0) {
                String transSection = json.substring(transStart + 15, pos - 1);
                parseDFATransitions(transSection, transitions, states);
            }
        }
        
        if (states.isEmpty() || alphabet.isEmpty() || startState.isEmpty()) {
            throw new Exception("Invalid JSON: Missing required fields (states, alphabet, startState)");
        }
        
        dfa = new DFA(states, alphabet, transitions, startState, finalStates);
        displayAutomaton("DFA", dfa, dfaTextArea, dfaImageLabel);
    }
    
    private void parseNFATransitions(String transSection, Map<String, Map<String, Set<String>>> transitions, Set<String> states) {
        
        String[] lines = transSection.split("\n");
        String currentState = null;
        String currentSymbol = null;
        
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty() || line.equals("}")) {
                currentState = null;
                continue;
            }
            
            
            if (line.matches(".*\"[^\"]+\"\\s*:\\s*\\{.*")) {
                int stateStart = line.indexOf("\"") + 1;
                int stateEnd = line.indexOf("\"", stateStart);
                if (stateStart > 0 && stateEnd > stateStart) {
                    currentState = line.substring(stateStart, stateEnd);
                    if (states.contains(currentState)) {
                        transitions.putIfAbsent(currentState, new HashMap<>());
                    } else {
                        currentState = null;
                    }
                }
            }
           
            else if (currentState != null && line.contains(":")) {
                int colonIndex = line.indexOf(":");
                if (colonIndex > 0) {
                    String beforeColon = line.substring(0, colonIndex).trim();
                    int symbolStart = beforeColon.indexOf("\"");
                    if (symbolStart >= 0) {
                        int symbolEnd = beforeColon.indexOf("\"", symbolStart + 1);
                        if (symbolEnd > symbolStart) {
                            currentSymbol = beforeColon.substring(symbolStart + 1, symbolEnd);
                            
                            String afterColon = line.substring(colonIndex + 1).trim();
                            if (afterColon.startsWith("[")) {
                                Set<String> targets = new HashSet<>();
                                int arrayEnd = afterColon.lastIndexOf("]");
                                if (arrayEnd > 0) {
                                    String targetsContent = afterColon.substring(1, arrayEnd);
                                    for (String t : targetsContent.split(",")) {
                                        t = t.trim().replaceAll("\"", "");
                                        if (!t.isEmpty() && states.contains(t)) {
                                            targets.add(t);
                                        }
                                    }
                                }
                                if (!targets.isEmpty() && transitions.containsKey(currentState)) {
                                    transitions.get(currentState).put(currentSymbol, targets);
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    private void parseDFATransitions(String transSection, Map<String, Map<String, String>> transitions, Set<String> states) {
        
        String[] lines = transSection.split("\n");
        String currentState = null;
        
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty() || line.equals("}")) {
                currentState = null;
                continue;
            }
            
           
            if (line.matches(".*\"[^\"]+\"\\s*:\\s*\\{.*")) {
                int stateStart = line.indexOf("\"") + 1;
                int stateEnd = line.indexOf("\"", stateStart);
                if (stateStart > 0 && stateEnd > stateStart) {
                    currentState = line.substring(stateStart, stateEnd);
                    if (states.contains(currentState)) {
                        transitions.putIfAbsent(currentState, new HashMap<>());
                    } else {
                        currentState = null;
                    }
                }
            }
            
            else if (currentState != null && line.contains(":")) {
                int colonIndex = line.indexOf(":");
                if (colonIndex > 0) {
                    String beforeColon = line.substring(0, colonIndex).trim();
                    int symbolStart = beforeColon.indexOf("\"");
                    if (symbolStart >= 0) {
                        int symbolEnd = beforeColon.indexOf("\"", symbolStart + 1);
                        if (symbolEnd > symbolStart) {
                            String symbol = beforeColon.substring(symbolStart + 1, symbolEnd);
                            
                            String afterColon = line.substring(colonIndex + 1).trim();
                            if (afterColon.startsWith("\"")) {
                                int targetStart = afterColon.indexOf("\"") + 1;
                                int targetEnd = afterColon.indexOf("\"", targetStart);
                                if (targetEnd > targetStart) {
                                    String target = afterColon.substring(targetStart, targetEnd);
                                    if (states.contains(target) && transitions.containsKey(currentState)) {
                                        transitions.get(currentState).put(symbol, target);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    private void saveJSON() {
        int tabIndex = tabbedPane.getSelectedIndex();
        Object automaton = null;
        String defaultName = "";
        
        switch (tabIndex) {
            case 0:
                automaton = nfa;
                defaultName = "nfa";
                break;
            case 1:
                automaton = dfa;
                defaultName = "dfa";
                break;
            case 2:
                automaton = minimizedDfa;
                defaultName = "minimized_dfa";
                break;
        }
        
        if (automaton == null) {
            showError("No automaton available to save", "Error");
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File(defaultName + ".json"));
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "JSON files", "json"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            String filename = file.getName();
            if (!filename.toLowerCase().endsWith(".json")) {
                file = new File(file.getParent(), filename + ".json");
            }
            
            try (PrintWriter writer = new PrintWriter(file)) {
                writer.println("{");
                
                if (automaton instanceof NFA) {
                    NFA n = (NFA) automaton;
                    writer.println("  \"type\": \"NFA\",");
                    writer.println("  \"states\": " + formatSetForJSON(n.getStates()) + ",");
                    writer.println("  \"alphabet\": " + formatSetForJSON(n.getAlphabet()) + ",");
                    writer.println("  \"startState\": \"" + n.getStartState() + "\",");
                    writer.println("  \"finalStates\": " + formatSetForJSON(n.getFinalStates()) + ",");
                    writer.println("  \"transitions\": " + formatTransitionsForJSON(n.getTransitions()));
                } else if (automaton instanceof DFA) {
                    DFA d = (DFA) automaton;
                    writer.println("  \"type\": \"DFA\",");
                    writer.println("  \"states\": " + formatSetForJSON(d.getStates()) + ",");
                    writer.println("  \"alphabet\": " + formatSetForJSON(d.getAlphabet()) + ",");
                    writer.println("  \"startState\": \"" + d.getStartState() + "\",");
                    writer.println("  \"finalStates\": " + formatSetForJSON(d.getFinalStates()) + ",");
                    writer.println("  \"transitions\": " + formatDFATransitionsForJSON(d.getTransitions()));
                }
                
                writer.println("}");
                
                statusLabel.setText("✓ JSON saved successfully");
                statusLabel.setForeground(SUCCESS_COLOR);
                JOptionPane.showMessageDialog(this, 
                    "Automaton saved successfully to:\n" + file.getAbsolutePath(),
                    "Save Successful", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                statusLabel.setText("✗ Error saving JSON");
                statusLabel.setForeground(ERROR_COLOR);
                showError("Error saving JSON: " + e.getMessage(), "Error");
            }
        }
    }
    
    private String formatSetForJSON(Set<String> set) {
        StringBuilder sb = new StringBuilder("[");
        List<String> sorted = new ArrayList<>(set);
        Collections.sort(sorted);
        for (int i = 0; i < sorted.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append("\"").append(sorted.get(i)).append("\"");
        }
        sb.append("]");
        return sb.toString();
    }
    
    private String formatTransitionsForJSON(Map<String, Map<String, Set<String>>> transitions) {
        StringBuilder sb = new StringBuilder("{");
        List<String> sortedStates = new ArrayList<>(transitions.keySet());
        Collections.sort(sortedStates);
        boolean first = true;
        for (String state : sortedStates) {
            if (!first) sb.append(", ");
            first = false;
            sb.append("\n    \"").append(state).append("\": {");
            Map<String, Set<String>> symbolMap = transitions.get(state);
            List<String> sortedSymbols = new ArrayList<>(symbolMap.keySet());
            Collections.sort(sortedSymbols);
            boolean firstSymbol = true;
            for (String symbol : sortedSymbols) {
                if (!firstSymbol) sb.append(", ");
                firstSymbol = false;
                sb.append("\"").append(symbol).append("\": ").append(formatSetForJSON(symbolMap.get(symbol)));
            }
            sb.append("}");
        }
        sb.append("\n  }");
        return sb.toString();
    }
    
    private String formatDFATransitionsForJSON(Map<String, Map<String, String>> transitions) {
        StringBuilder sb = new StringBuilder("{");
        List<String> sortedStates = new ArrayList<>(transitions.keySet());
        Collections.sort(sortedStates);
        boolean first = true;
        for (String state : sortedStates) {
            if (!first) sb.append(", ");
            first = false;
            sb.append("\n    \"").append(state).append("\": {");
            Map<String, String> symbolMap = transitions.get(state);
            List<String> sortedSymbols = new ArrayList<>(symbolMap.keySet());
            Collections.sort(sortedSymbols);
            boolean firstSymbol = true;
            for (String symbol : sortedSymbols) {
                if (!firstSymbol) sb.append(", ");
                firstSymbol = false;
                sb.append("\"").append(symbol).append("\": \"").append(symbolMap.get(symbol)).append("\"");
            }
            sb.append("}");
        }
        sb.append("\n  }");
        return sb.toString();
    }
    
    
    private void saveGraphForLabel(JLabel imageLabel) {
        if (imageLabel == null || imageLabel.getIcon() == null) {
            showError("No graph image to save", "Error");
            return;
        }
        ImageIcon icon = (ImageIcon) imageLabel.getIcon();
        Image img = icon.getImage();
        BufferedImage bi = new BufferedImage(img.getWidth(null), img.getHeight(null), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = bi.createGraphics();
        g.drawImage(img, 0, 0, null);
        g.dispose();

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("graph.png"));
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PNG Image", "png"));
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".png")) {
                file = new File(file.getParent(), file.getName() + ".png");
            }
            try {
                ImageIO.write(bi, "png", file);
                statusLabel.setText("✓ Graph saved: " + file.getName());
                statusLabel.setForeground(SUCCESS_COLOR);
                JOptionPane.showMessageDialog(this, "Graph saved to:\n" + file.getAbsolutePath(), "Save Successful", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                statusLabel.setText("✗ Error saving graph");
                statusLabel.setForeground(ERROR_COLOR);
                showError("Error saving graph: " + e.getMessage(), "Error");
            }
        }
    }
    

    
    private void saveGraph() {
        int tabIndex = tabbedPane.getSelectedIndex();
        Object automaton = null;
        String type = "";
        JLabel imageLabel = null;
        
        switch (tabIndex) {
            case 0:
                automaton = nfa;
                type = "NFA";
                imageLabel = nfaImageLabel;
                break;
            case 1:
                automaton = dfa;
                type = "DFA";
                imageLabel = dfaImageLabel;
                break;
            case 2:
                automaton = minimizedDfa;
                type = "Minimized_DFA";
                imageLabel = minimizedImageLabel;
                break;
        }
        
        if (automaton == null || imageLabel == null || imageLabel.getIcon() == null) {
            showError("No graph available to save", "Error");
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File(type + "_graph.png"));
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "PNG files", "png"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            String filename = file.getName();
            if (!filename.toLowerCase().endsWith(".png")) {
                file = new File(file.getParent(), filename + ".png");
            }
            
            try {
                ImageIcon icon = (ImageIcon) imageLabel.getIcon();
                Image image = icon.getImage();
                BufferedImage bufferedImage = new BufferedImage(
                    image.getWidth(null), image.getHeight(null), BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2d = bufferedImage.createGraphics();
                g2d.drawImage(image, 0, 0, null);
                g2d.dispose();
                
                ImageIO.write(bufferedImage, "png", file);
                
                statusLabel.setText("✓ Graph saved successfully");
                statusLabel.setForeground(SUCCESS_COLOR);
                JOptionPane.showMessageDialog(this, 
                    "Graph saved successfully to:\n" + file.getAbsolutePath(),
                    "Save Successful", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                statusLabel.setText("✗ Error saving graph");
                statusLabel.setForeground(ERROR_COLOR);
                showError("Error saving graph: " + e.getMessage(), "Error");
            }
        }
    }
    
    private void loadImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Image files", "png", "jpg", "jpeg", "gif"));
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            try {
                ImageIcon icon = new ImageIcon(file.getAbsolutePath());
                Image image = icon.getImage();
                Image scaledImage = image.getScaledInstance(700, 500, Image.SCALE_SMOOTH);
                ImageIcon scaledIcon = new ImageIcon(scaledImage);
                
                int tabIndex = tabbedPane.getSelectedIndex();
                switch (tabIndex) {
                    case 0:
                        nfaImageLabel.setIcon(scaledIcon);
                        break;
                    case 1:
                        dfaImageLabel.setIcon(scaledIcon);
                        break;
                    case 2:
                        minimizedImageLabel.setIcon(scaledIcon);
                        break;
                }
                
                statusLabel.setText("✓ Image loaded successfully");
                statusLabel.setForeground(SUCCESS_COLOR);
            } catch (Exception e) {
                statusLabel.setText("✗ Error loading image");
                statusLabel.setForeground(ERROR_COLOR);
                showError("Error loading image: " + e.getMessage(), "Error");
            }
        }
    }
    
    private void generateTestCases() {
        Set<String> alphabet = new HashSet<>();
        
        if (nfa != null) {
            alphabet = nfa.getAlphabet();
        } else if (dfa != null) {
            alphabet = dfa.getAlphabet();
        } else if (minimizedDfa != null) {
            alphabet = minimizedDfa.getAlphabet();
        } else {
            showError("No automaton available for generating test cases", "Error");
            return;
        }
        
        
        alphabet.remove("ε");
        
        if (alphabet.isEmpty()) {
            showError("No valid alphabet symbols found", "Error");
            return;
        }
        
        List<String> testCases = new ArrayList<>();
        testCases.add(""); 
        
        
        for (String symbol : alphabet) {
            testCases.add(symbol);
        }
        
        
        for (String a : alphabet) {
            for (String b : alphabet) {
                testCases.add(a + b);
            }
        }
        
       
        Random random = new Random();
        for (int i = 0; i < 5; i++) {
            int length = random.nextInt(5) + 3;
            StringBuilder sb = new StringBuilder();
            List<String> alphaList = new ArrayList<>(alphabet);
            for (int j = 0; j < length; j++) {
                sb.append(alphaList.get(random.nextInt(alphaList.size())));
            }
            testCases.add(sb.toString());
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("Generated Test Cases:\n");
        sb.append("====================\n");
        for (int i = 0; i < testCases.size(); i++) {
            sb.append(i + 1).append(". \"").append(testCases.get(i)).append("\"\n");
        }
        
        JTextArea textArea = new JTextArea(sb.toString(), 20, 40);
        textArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        
        JOptionPane.showMessageDialog(this, scrollPane, 
            "Generated Test Cases", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void clearAll() {
        int result = JOptionPane.showConfirmDialog(this,
            "Clear all automata and history? This cannot be undone.",
            "Confirm Clear", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (result == JOptionPane.YES_OPTION) {
            nfa = null;
            dfa = null;
            minimizedDfa = null;
            
            nfaTextArea.setText("");
            dfaTextArea.setText("");
            minimizedTextArea.setText("");
            
            nfaImageLabel.setIcon(null);
            dfaImageLabel.setIcon(null);
            minimizedImageLabel.setIcon(null);
            
            historyArea.setText("");
            testHistory.clear();
            
            regexField.setText("");
            testStringField.setText("");
            
            statusLabel.setText("All cleared");
            statusLabel.setForeground(PRIMARY_COLOR);
        }
    }
    
    private void clearHistory() {
        historyArea.setText("");
        testHistory.clear();
        statusLabel.setText("History cleared");
        statusLabel.setForeground(PRIMARY_COLOR);
    }
    
    private void saveHistory() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("automata_history.txt"));
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Text files", "txt"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            String filename = file.getName();
            if (!filename.toLowerCase().endsWith(".txt")) {
                file = new File(file.getParent(), filename + ".txt");
            }
            
            try (PrintWriter writer = new PrintWriter(file)) {
                for (String entry : testHistory) {
                    writer.print(entry);
                }
                statusLabel.setText("✓ History saved successfully");
                statusLabel.setForeground(SUCCESS_COLOR);
                JOptionPane.showMessageDialog(this, 
                    "History saved successfully to:\n" + file.getAbsolutePath(),
                    "Save Successful", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                statusLabel.setText("✗ Error saving history");
                statusLabel.setForeground(ERROR_COLOR);
                showError("Error saving history: " + e.getMessage(), "Error");
            }
        }
    }
    
    private void convertNFAToDFA() {
        if (nfa == null) {
            showError("No NFA available for conversion", "Error");
            return;
        }
        
        try {
            statusLabel.setText("Converting NFA to DFA...");
            statusLabel.setForeground(PRIMARY_COLOR);
            statusLabel.repaint();
            
            NFAToDFAConverter converter = new NFAToDFAConverter();
            dfa = converter.convert(nfa);
            
            lastConverter = converter;
            displayAutomaton("DFA", dfa, dfaTextArea, dfaImageLabel);
            
           
            java.util.List<String> steps = converter.getSubsetConstructionSteps();
            StringBuilder sb = new StringBuilder("=== Subset Construction Steps ===\n\n");
            for (int i = 0; i < steps.size(); i++) sb.append(i + 1).append(". ").append(steps.get(i)).append("\n");
            dfaTextArea.setText(sb.toString() + "\n" + dfaTextArea.getText());
            
            statusLabel.setText("✓ DFA created from NFA");
            statusLabel.setForeground(SUCCESS_COLOR);
        } catch (Exception e) {
            statusLabel.setText("✗ Error: " + e.getMessage());
            statusLabel.setForeground(ERROR_COLOR);
            showError("Error converting NFA to DFA: " + e.getMessage(), "Conversion Error");
        }
    }
    
    
    private void convertDFAToNFA() {
        if (dfa == null && minimizedDfa == null) {
            showError("No DFA available for conversion", "Error");
            return;
        }
        
        try {
            DFA sourceDfa = (minimizedDfa != null) ? minimizedDfa : dfa;
            
            statusLabel.setText("Converting DFA to NFA...");
            statusLabel.setForeground(PRIMARY_COLOR);
            statusLabel.repaint();
            
            nfa = convertDFAToNFAInternal(sourceDfa);
            displayAutomaton("NFA", nfa, nfaTextArea, nfaImageLabel);
            
            statusLabel.setText("✓ NFA created from DFA");
            statusLabel.setForeground(SUCCESS_COLOR);
        } catch (Exception e) {
            statusLabel.setText("✗ Error: " + e.getMessage());
            statusLabel.setForeground(ERROR_COLOR);
            showError("Error converting DFA to NFA: " + e.getMessage(), "Conversion Error");
        }
    }
    
    private NFA convertDFAToNFAInternal(DFA dfa) {
        Map<String, Map<String, Set<String>>> nfaTransitions = new HashMap<>();
        
        for (Map.Entry<String, Map<String, String>> entry : dfa.getTransitions().entrySet()) {
            Map<String, Set<String>> transMap = new HashMap<>();
            for (Map.Entry<String, String> trans : entry.getValue().entrySet()) {
                Set<String> targets = new HashSet<>();
                targets.add(trans.getValue());
                transMap.put(trans.getKey(), targets);
            }
            nfaTransitions.put(entry.getKey(), transMap);
        }
        
        return new NFA(dfa.getStates(), dfa.getAlphabet(), nfaTransitions,
                      dfa.getStartState(), dfa.getFinalStates());
    }
    
    private void showAbout() {
        String aboutText = 
            "Compiler Project\n" +
            "Version 2.0\n\n" +
            "A comprehensive tool for:\n" +
            "• Converting NFA to DFA\n" +
            "• Minimizing DFA\n" +
            "• Testing strings against automata\n" +
            "• Visualizing automata\n" +
            "• JSON import/export\n\n" +
            "Developed for educational purposes\n" +
            "© 2024 Computer Science Department";
        
        JOptionPane.showMessageDialog(this, aboutText, 
            "About", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showDocumentation() {
        JDialog dialog = new JDialog(this, "Documentation", true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(this);
        
        JTextArea textArea = new JTextArea();
        textArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        textArea.setEditable(false);
        textArea.setBackground(Color.WHITE);
        
        String docs = 
            "Compiler  PROJECT - DOCUMENTATION\n" +
            "========================================\n\n" +
            "1. OVERVIEW\n" +
            "   This tool converts Non-Deterministic Finite Automata (NFA) to\n" +
            "   Deterministic Finite Automata (DFA) and minimizes the resulting DFA.\n\n" +
            "2. FEATURES\n" +
            "   • NFA to DFA conversion using subset construction\n" +
            "   • DFA minimization using Hopcroft's algorithm\n" +
            "   • Graphical visualization of automata\n" +
            "   • String testing against automata\n" +
            "   • Support for epsilon transitions\n" +
            "   • JSON import/export\n" +
            "   • Graph image export\n\n" +
            "3. HOW TO USE\n" +
            "   a. Input Methods:\n" +
            "      - Enter regular expression\n" +
            "      - Manual NFA/DFA input\n" +
            "      - Load from JSON file\n\n" +
            "   b. Conversion:\n" +
            "      - Click 'Convert to NFA' for regex\n" +
            "      - Click 'NFA → DFA' for conversion\n" +
            "      - Click 'Minimize DFA' for optimization\n\n" +
            "   c. Testing:\n" +
            "      - Enter test string in test field\n" +
            "      - Click 'Test' to check acceptance\n" +
            "      - View results in history panel\n\n" +
            "4. KEYBOARD SHORTCUTS\n" +
            "   • Ctrl+N: New NFA Input\n" +
            "   • Ctrl+O: Load JSON\n" +
            "   • Ctrl+S: Save JSON\n\n" +
            "5. FILE FORMAT\n" +
            "   JSON format for saving/loading automata:\n" +
            "   {\n" +
            "     \"states\": [\"q0\", \"q1\", ...],\n" +
            "     \"alphabet\": [\"a\", \"b\", ...],\n" +
            "     \"transitions\": {...},\n" +
            "     \"start_state\": \"q0\",\n" +
            "     \"final_states\": [\"q2\", ...]\n" +
            "   }";
        
        textArea.setText(docs);
        JScrollPane scrollPane = new JScrollPane(textArea);
        dialog.add(scrollPane);
        
        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(closeBtn);
        
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
    
    private void exitApp() {
        int result = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to exit?",
            "Exit", JOptionPane.YES_NO_OPTION);
        
        if (result == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
    
    private void showError(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
               
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                
                
                Main app = new Main();
                app.setVisible(true);
                
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                    "Error starting application: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
    
    
    class ManualInputDialog extends JDialog {
        private String type;
        private Main parent;
        
        public ManualInputDialog(Frame parentFrame, String type) {
            super(parentFrame, "Manual " + type + " Input", true);
            this.type = type;
            this.parent = (Main) parentFrame;
            initComponents();
        }
        
        private void initComponents() {
            setLayout(new BorderLayout(10, 10));
            setSize(800, 700);
            setLocationRelativeTo(getParent());
            
            JPanel mainPanel = new JPanel(new GridBagLayout());
            mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
            mainPanel.setBackground(BG_COLOR);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            
            gbc.gridx = 0; gbc.gridy = 0;
            mainPanel.add(new JLabel("States (comma separated):"), gbc);
            gbc.gridx = 1;
            JTextField statesField = new JTextField(30);
            mainPanel.add(statesField, gbc);
            
            gbc.gridx = 0; gbc.gridy = 1;
            String alphabetLabel = type.equals("NFA") ? 
                "Alphabet (comma separated, use 'e' for epsilon):" : 
                "Alphabet (comma separated, NO epsilon allowed):";
            mainPanel.add(new JLabel(alphabetLabel), gbc);
            gbc.gridx = 1;
            JTextField alphabetField = new JTextField(30);
            mainPanel.add(alphabetField, gbc);
            
            gbc.gridx = 0; gbc.gridy = 2;
            mainPanel.add(new JLabel("Start State:"), gbc);
            gbc.gridx = 1;
            JTextField startField = new JTextField(30);
            mainPanel.add(startField, gbc);
            
            gbc.gridx = 0; gbc.gridy = 3;
            mainPanel.add(new JLabel("Final States (comma separated):"), gbc);
            gbc.gridx = 1;
            JTextField finalField = new JTextField(30);
            mainPanel.add(finalField, gbc);
            
            gbc.gridx = 0; gbc.gridy = 4;
            gbc.gridwidth = 2;
            mainPanel.add(new JLabel("Transitions (format: from,symbol,to or from,symbol,to1|to2 for NFA):"), gbc);
            


            gbc.gridx = 0; gbc.gridy = 5;
            gbc.gridwidth = 2;
            gbc.weighty = 1.0;
            gbc.fill = GridBagConstraints.BOTH;
            JTextArea transitionsArea = new JTextArea(12, 50);
            transitionsArea.setFont(new Font("Consolas", Font.PLAIN, 11));
            transitionsArea.setBackground(Color.WHITE);
            JScrollPane scrollPane = new JScrollPane(transitionsArea);
            scrollPane.setBorder(BorderFactory.createTitledBorder("Transitions"));
            mainPanel.add(scrollPane, gbc);
            
            JScrollPane mainScroll = new JScrollPane(mainPanel);
            add(mainScroll, BorderLayout.CENTER);
            
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
            JButton createBtn = createStyledButton("Create " + type, SUCCESS_COLOR);
            JButton previewBtn = createStyledButton("Preview", PRIMARY_COLOR);
            JButton cancelBtn = createStyledButton("Cancel", ERROR_COLOR);

            JPanel swatchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
            swatchPanel.setOpaque(false);
            final JPanel forwardSwatch = new JPanel();
            forwardSwatch.setPreferredSize(new java.awt.Dimension(18, 18));
            forwardSwatch.setBackground(parent.vizOptions.forwardColor);
            forwardSwatch.setBorder(BorderFactory.createLineBorder(Color.BLACK));
            forwardSwatch.setToolTipText("Forward color (click to change)");
            final JPanel backwardSwatch = new JPanel();
            backwardSwatch.setPreferredSize(new java.awt.Dimension(18, 18));
            backwardSwatch.setBackground(parent.vizOptions.backwardColor);
            backwardSwatch.setBorder(BorderFactory.createLineBorder(Color.BLACK));
            backwardSwatch.setToolTipText("Backward color (click to change)");

           
            forwardSwatch.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            forwardSwatch.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent me) {
                    Color chosen = JColorChooser.showDialog(ManualInputDialog.this, "Select forward edge color", parent.vizOptions.forwardColor);
                    if (chosen != null) {
                        parent.vizOptions.forwardColor = chosen;
                        forwardSwatch.setBackground(chosen);
                       
                        if (parent.forwardColorBtn != null) parent.forwardColorBtn.setBackground(chosen);
                        parent.refreshVisualizations();
                    }
                }
            });

            backwardSwatch.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            backwardSwatch.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent me) {
                    Color chosen = JColorChooser.showDialog(ManualInputDialog.this, "Select backward edge color", parent.vizOptions.backwardColor);
                    if (chosen != null) {
                        parent.vizOptions.backwardColor = chosen;
                        backwardSwatch.setBackground(chosen);
                        
                        if (parent.backwardColorBtn != null) parent.backwardColorBtn.setBackground(chosen);
                        parent.refreshVisualizations();
                    }
                }
            });

            swatchPanel.add(forwardSwatch);
            swatchPanel.add(backwardSwatch);

            createBtn.addActionListener(e -> createAutomaton(statesField, alphabetField, 
                startField, finalField, transitionsArea));
            previewBtn.addActionListener(e -> {
                
                forwardSwatch.setBackground(parent.vizOptions.forwardColor);
                backwardSwatch.setBackground(parent.vizOptions.backwardColor);
                previewAutomaton(statesField, alphabetField, 
                    startField, finalField, transitionsArea);
            });
            cancelBtn.addActionListener(e -> dispose());

            
            buttonPanel.add(swatchPanel);
            buttonPanel.add(previewBtn);
            buttonPanel.add(createBtn);
            buttonPanel.add(cancelBtn);

            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private void previewAutomaton(JTextField statesField, JTextField alphabetField,
                                     JTextField startField, JTextField finalField,
                                     JTextArea transitionsArea) {
            try {
                if (type.equals("NFA")) {
                    NFA nfa = parseNFAInput(statesField, alphabetField, startField, finalField, transitionsArea);
                    if (nfa != null) {
                        parent.nfa = nfa;
                        parent.displayAutomaton("NFA", nfa, parent.nfaTextArea, parent.nfaImageLabel);
                        parent.statusLabel.setText("✓ NFA created and displayed");
                        parent.statusLabel.setForeground(SUCCESS_COLOR);
                        JOptionPane.showMessageDialog(this, "NFA preview generated successfully!", 
                            "Preview", JOptionPane.INFORMATION_MESSAGE);
                    }
                } else {
                    DFA dfa = parseDFAInput(statesField, alphabetField, startField, finalField, transitionsArea);
                    if (dfa != null) {
                        parent.dfa = dfa;
                        parent.displayAutomaton("DFA", dfa, parent.dfaTextArea, parent.dfaImageLabel);
                        parent.statusLabel.setText("✓ DFA created and displayed");
                        parent.statusLabel.setForeground(SUCCESS_COLOR);
                        JOptionPane.showMessageDialog(this, "DFA preview generated successfully!", 
                            "Preview", JOptionPane.INFORMATION_MESSAGE);
                    }
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                    "Preview Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        
        private void createAutomaton(JTextField statesField, JTextField alphabetField,
                                   JTextField startField, JTextField finalField,
                                   JTextArea transitionsArea) {
            try {
                if (type.equals("NFA")) {
                    NFA nfa = parseNFAInput(statesField, alphabetField, startField, finalField, transitionsArea);
                    if (nfa != null) {
                        parent.nfa = nfa;
                        parent.displayAutomaton("NFA", nfa, parent.nfaTextArea, parent.nfaImageLabel);
                        parent.statusLabel.setText("✓ NFA created successfully");
                        parent.statusLabel.setForeground(SUCCESS_COLOR);
                        dispose();
                    }
                } else {
                    DFA dfa = parseDFAInput(statesField, alphabetField, startField, finalField, transitionsArea);
                    if (dfa != null) {
                        parent.dfa = dfa;
                        parent.displayAutomaton("DFA", dfa, parent.dfaTextArea, parent.dfaImageLabel);
                        parent.statusLabel.setText("✓ DFA created successfully");
                        parent.statusLabel.setForeground(SUCCESS_COLOR);
                        dispose();
                    }
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                    "Creation Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        
        private NFA parseNFAInput(JTextField statesField, JTextField alphabetField,
                                 JTextField startField, JTextField finalField,
                                 JTextArea transitionsArea) throws Exception {
            Set<String> states = parseSet(statesField.getText());
            Set<String> alphabet = parseSet(alphabetField.getText());
            String startState = startField.getText().trim();
            Set<String> finalStates = parseSet(finalField.getText());
            
            if (states.isEmpty() || alphabet.isEmpty() || startState.isEmpty() || finalStates.isEmpty()) {
                throw new Exception("All fields must be filled");
            }
            
            if (!states.contains(startState)) {
                throw new Exception("Start state must be in states set");
            }
            
            for (String finalState : finalStates) {
                if (!states.contains(finalState)) {
                    throw new Exception("Final state '" + finalState + "' not in states set");
                }
            }
            
            Map<String, Map<String, Set<String>>> transitions = new HashMap<>();
            String transText = transitionsArea.getText();
            
            for (String line : transText.split("\n")) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                String[] parts = line.split(",");
                if (parts.length < 3) {
                    throw new Exception("Invalid transition format: " + line);
                }
                
                String from = parts[0].trim();
                String symbol = parts[1].trim();
                
              
                if (symbol.equals("e")) {
                    symbol = "ε";
                }
                
                if (!states.contains(from)) {
                    throw new Exception("State '" + from + "' not in states set");
                }
                
                if (!alphabet.contains(symbol) && !symbol.equals("ε")) {
                    throw new Exception("Symbol '" + symbol + "' not in alphabet (use 'e' or 'ε' for epsilon)");
                }
                
                transitions.putIfAbsent(from, new HashMap<>());
                transitions.get(from).putIfAbsent(symbol, new HashSet<>());
                
                for (int i = 2; i < parts.length; i++) {
                    String to = parts[i].trim();
                    if (!states.contains(to)) {
                        throw new Exception("State '" + to + "' not in states set");
                    }
                    transitions.get(from).get(symbol).add(to);
                }
            }
            
            return new NFA(states, alphabet, transitions, startState, finalStates);
        }
        
        private DFA parseDFAInput(JTextField statesField, JTextField alphabetField,
                                 JTextField startField, JTextField finalField,
                                 JTextArea transitionsArea) throws Exception {
            Set<String> states = parseSet(statesField.getText());
            Set<String> alphabet = parseSet(alphabetField.getText());
            String startState = startField.getText().trim();
            Set<String> finalStates = parseSet(finalField.getText());
            
            if (states.isEmpty() || alphabet.isEmpty() || startState.isEmpty() || finalStates.isEmpty()) {
                throw new Exception("All fields must be filled");
            }
            
            if (!states.contains(startState)) {
                throw new Exception("Start state must be in states set");
            }
            
            for (String finalState : finalStates) {
                if (!states.contains(finalState)) {
                    throw new Exception("Final state '" + finalState + "' not in states set");
                }
            }
            
            Map<String, Map<String, String>> transitions = new HashMap<>();
            String transText = transitionsArea.getText();
            
            for (String line : transText.split("\n")) {
                line = line.trim();
                if (line.isEmpty()) continue;
                
                String[] parts = line.split(",");
                if (parts.length != 3) {
                    throw new Exception("Invalid transition format (expected: from,symbol,to): " + line);
                }
                
                String from = parts[0].trim();
                String symbol = parts[1].trim();
                String to = parts[2].trim();
                
                
                if (symbol.equals("ε") || symbol.equals("e")) {
                    throw new Exception("ERROR: DFA cannot contain epsilon transitions!\n\nFound: " + from + " --" + symbol + "--> " + to + "\n\nEpsilon transitions are only allowed in NFA. Please use NFA input instead.");
                }
                
                if (!states.contains(from)) {
                    throw new Exception("State '" + from + "' not in states set");
                }
                
                if (!states.contains(to)) {
                    throw new Exception("State '" + to + "' not in states set");
                }
                
                if (!alphabet.contains(symbol)) {
                    throw new Exception("Symbol '" + symbol + "' not in alphabet");
                }
                
                transitions.putIfAbsent(from, new HashMap<>());
                if (transitions.get(from).containsKey(symbol)) {
                    throw new Exception("ERROR: Multiple transitions from same state with same symbol!\n\nState: " + from + "\nSymbol: " + symbol + "\n\nThis violates the DFA property. Each state must have exactly one transition per symbol.");
                }
                transitions.get(from).put(symbol, to);
            }
            
            return new DFA(states, alphabet, transitions, startState, finalStates);
        }
        
        private Set<String> parseSet(String input) {
            Set<String> result = new HashSet<>();
            if (input == null || input.trim().isEmpty()) {
                return result;
            }
            
            for (String item : input.split(",")) {
                String trimmed = item.trim();
                if (!trimmed.isEmpty()) {
                    result.add(trimmed);
                }
            }
            return result;
        }
    }
    
    class MultipleTestDialog extends JDialog {
        private Object automaton;
        
        public MultipleTestDialog(Frame parent, Object automaton) {
            super(parent, "Test Multiple Strings", true);
            this.automaton = automaton;
            initComponents();
        }
        
        private void initComponents() {
            setLayout(new BorderLayout());
            setSize(700, 500);
            setLocationRelativeTo(getParent());
            
            JTextArea inputArea = new JTextArea(10, 50);
            inputArea.setFont(new Font("Consolas", Font.PLAIN, 12));
            inputArea.setBackground(Color.WHITE);
            JScrollPane inputScroll = new JScrollPane(inputArea);
            
            JTextArea resultArea = new JTextArea(15, 50);
            resultArea.setFont(new Font("Consolas", Font.PLAIN, 12));
            resultArea.setEditable(false);
            resultArea.setBackground(Color.WHITE);
            JScrollPane resultScroll = new JScrollPane(resultArea);
            
            JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, 
                inputScroll, resultScroll);
            splitPane.setResizeWeight(0.5);
            
            JButton testBtn = createStyledButton("Test All", SUCCESS_COLOR);
            testBtn.addActionListener(e -> testAllStrings(inputArea, resultArea));
            
            add(splitPane, BorderLayout.CENTER);
            add(testBtn, BorderLayout.SOUTH);
        }
        
        private void testAllStrings(JTextArea inputArea, JTextArea resultArea) {
            String input = inputArea.getText();
            String[] strings = input.split("\n");
            
            StringBuilder results = new StringBuilder();
            int accepted = 0;
            int rejected = 0;
            
            for (String str : strings) {
                str = str.trim();
                if (str.isEmpty()) continue;
                
                TestResult result;
                if (automaton instanceof NFA) {
                    result = ((NFA) automaton).testString(str);
                } else {
                    result = ((DFA) automaton).testString(str);
                }
                
                results.append(str).append(" -> ")
                       .append(result.isAccepted() ? "ACCEPTED" : "REJECTED")
                       .append("\n");
                
                if (result.isAccepted()) accepted++;
                else rejected++;
            }
            
            results.append("\n").append("=".repeat(40)).append("\n");
            results.append("SUMMARY:\n");
            results.append("Total: ").append(accepted + rejected).append("\n");
            results.append("Accepted: ").append(accepted).append("\n");
            results.append("Rejected: ").append(rejected).append("\n");
            
            resultArea.setText(results.toString());
        }
    }
}