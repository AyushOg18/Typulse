import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class TypingSpeedGame extends JFrame {
    // UI Components
    private JLabel wordLabel;
    private JTextField inputField;
    private JLabel timerLabel;
    private JLabel statsLabel;
    private JLabel levelLabel;
    private JLabel missesLabel;
    private JButton startButton;
    private JButton resetButton;
    private JLabel statusLabel;
    private JComboBox<String> levelComboBox;
    
    // Game State
    private javax.swing.Timer gameTimer;
    private javax.swing.Timer wordTimer;
    private int timeElapsed;
    private int wordsTyped;
    private int correctChars;
    private int totalChars;
    private int wordsMissed;
    private boolean gameRunning;
    private String currentWord;
    private DifficultyLevel currentLevel;
    private int currentWordTimeRemaining;
    private JLabel wordTimerLabel;
    
    // Word Lists
    private List<String> easyWords;
    private List<String> mediumWords;
    private List<String> hardWords;
    private Random random;
    
    // Game Constants
    private static final int MAX_MISSES = 5;
    
    // Difficulty levels with timing
    public enum DifficultyLevel {
        EASY(15000, "Easy"),     // 15 seconds
        MEDIUM(10000, "Medium"), // 10 seconds
        HARD(5000, "Hard");      // 5 seconds
        
        private final int wordTimeMs;
        private final String displayName;
        
        DifficultyLevel(int wordTimeMs, String displayName) {
            this.wordTimeMs = wordTimeMs;
            this.displayName = displayName;
        }
        
        public int getWordTimeMs() { return wordTimeMs; }
        public String getDisplayName() { return displayName; }
    }
    
    public TypingSpeedGame() {
        initializeComponents();
        setupLayout();
        setupEventListeners();
        initializeWordList();
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Typing Speed Game - Typulse");
        setSize(900, 700);
        setLocationRelativeTo(null);
        setResizable(false);
    }
    
    private void initializeComponents() {
        // Word display
        wordLabel = new JLabel("", JLabel.CENTER);
        wordLabel.setFont(new Font("Consolas", Font.BOLD, 28));
        wordLabel.setForeground(new Color(41, 128, 185));
        wordLabel.setBorder(BorderFactory.createLineBorder(new Color(52, 73, 94), 2));
        wordLabel.setBackground(new Color(236, 240, 241));
        wordLabel.setOpaque(true);
        
        // Input field
        inputField = new JTextField();
        inputField.setFont(new Font("Consolas", Font.PLAIN, 20));
        inputField.setHorizontalAlignment(JTextField.CENTER);
        inputField.setEnabled(false);
        inputField.setBorder(BorderFactory.createLineBorder(new Color(52, 73, 94), 2));
        
        // Timer and stats
        timerLabel = new JLabel("Time: 00:00", JLabel.CENTER);
        timerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        timerLabel.setForeground(new Color(231, 76, 60));
        
        // Word timer display
        wordTimerLabel = new JLabel("Word Time: 00:00", JLabel.CENTER);
        wordTimerLabel.setFont(new Font("Arial", Font.BOLD, 16));
        wordTimerLabel.setForeground(new Color(155, 89, 182));
        
        levelLabel = new JLabel("Level: Easy", JLabel.CENTER);
        levelLabel.setFont(new Font("Arial", Font.BOLD, 14));
        levelLabel.setForeground(new Color(155, 89, 182));
        
        missesLabel = new JLabel("Misses: 0/5", JLabel.CENTER);
        missesLabel.setFont(new Font("Arial", Font.BOLD, 14));
        missesLabel.setForeground(new Color(230, 126, 34));
        
        statsLabel = new JLabel("Words: 0 | Total Words: 0 | Accuracy: 0% | WPM: 0", JLabel.CENTER);
        statsLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        statsLabel.setForeground(new Color(52, 73, 94));
        
        // Buttons
        startButton = new JButton("Start Game");
        startButton.setFont(new Font("Arial", Font.BOLD, 14));
        startButton.setPreferredSize(new Dimension(140, 45));
        startButton.setBackground(new Color(46, 204, 113));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.setBorderPainted(false);
        startButton.setOpaque(true);
        startButton.setContentAreaFilled(true);
        
        resetButton = new JButton("Reset");
        resetButton.setFont(new Font("Arial", Font.BOLD, 14));
        resetButton.setPreferredSize(new Dimension(140, 45));
        resetButton.setBackground(new Color(231, 76, 60));
        resetButton.setForeground(Color.WHITE);
        resetButton.setFocusPainted(false);
        resetButton.setBorderPainted(false);
        resetButton.setOpaque(true);
        resetButton.setContentAreaFilled(true);
        resetButton.setEnabled(false);
        
        // Level selection
        levelComboBox = new JComboBox<>(new String[]{"Easy", "Medium", "Hard"});
        levelComboBox.setFont(new Font("Arial", Font.BOLD, 12));
        levelComboBox.setPreferredSize(new Dimension(100, 30));
        levelComboBox.setSelectedIndex(0);
        
        // Status label
        statusLabel = new JLabel("Select difficulty and click 'Start Game' to begin!", JLabel.CENTER);
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 13));
        statusLabel.setForeground(new Color(127, 140, 141));
        
        // Initialize game state
        random = new Random();
        gameRunning = false;
        timeElapsed = 0;
        wordsTyped = 0;
        correctChars = 0;
        totalChars = 0;
        wordsMissed = 0;
        currentLevel = DifficultyLevel.EASY;
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(236, 240, 241));
        
        // Top panel for timer, level, and misses
        JPanel topPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        topPanel.setBackground(new Color(236, 240, 241));
        
        JPanel timerPanel = new JPanel(new BorderLayout());
        timerPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(231, 76, 60), 2), "Game Time", 0, 0, new Font("Arial", Font.BOLD, 12), new Color(231, 76, 60)));
        timerPanel.add(timerLabel, BorderLayout.CENTER);
        timerPanel.setBackground(Color.WHITE);
        
        JPanel wordTimerPanel = new JPanel(new BorderLayout());
        wordTimerPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(155, 89, 182), 2), "Word Timer", 0, 0, new Font("Arial", Font.BOLD, 12), new Color(155, 89, 182)));
        wordTimerPanel.add(wordTimerLabel, BorderLayout.CENTER);
        wordTimerPanel.setBackground(Color.WHITE);
        
        JPanel levelPanel = new JPanel(new BorderLayout());
        levelPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(155, 89, 182), 2), "Difficulty", 0, 0, new Font("Arial", Font.BOLD, 12), new Color(155, 89, 182)));
        levelPanel.add(levelLabel, BorderLayout.CENTER);
        levelPanel.setBackground(Color.WHITE);
        
        JPanel missesPanel = new JPanel(new BorderLayout());
        missesPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(230, 126, 34), 2), "Misses", 0, 0, new Font("Arial", Font.BOLD, 12), new Color(230, 126, 34)));
        missesPanel.add(missesLabel, BorderLayout.CENTER);
        missesPanel.setBackground(Color.WHITE);
        
        topPanel.add(timerPanel);
        topPanel.add(wordTimerPanel);
        topPanel.add(levelPanel);
        topPanel.add(missesPanel);
        
        // Center panel for word display and input
        JPanel centerPanel = new JPanel(new BorderLayout(20, 20));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        centerPanel.setBackground(new Color(236, 240, 241));
        
        // Word display panel
        JPanel wordPanel = new JPanel(new BorderLayout());
        wordPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(41, 128, 185), 2), "Type This Word", 0, 0, new Font("Arial", Font.BOLD, 14), new Color(41, 128, 185)));
        wordPanel.add(wordLabel, BorderLayout.CENTER);
        wordPanel.setBackground(Color.WHITE);
        wordPanel.setPreferredSize(new Dimension(0, 120));
        
        // Input panel
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(52, 73, 94), 2), "Your Input", 0, 0, new Font("Arial", Font.BOLD, 14), new Color(52, 73, 94)));
        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setPreferredSize(new Dimension(0, 80));
        
        centerPanel.add(wordPanel, BorderLayout.CENTER);
        centerPanel.add(inputPanel, BorderLayout.SOUTH);
        
        // Stats panel
        JPanel statsPanel = new JPanel(new BorderLayout());
        statsPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(52, 73, 94), 2), "Statistics", 0, 0, new Font("Arial", Font.BOLD, 12), new Color(52, 73, 94)));
        statsPanel.add(statsLabel, BorderLayout.CENTER);
        statsPanel.setBackground(Color.WHITE);
        statsPanel.setPreferredSize(new Dimension(0, 60));
        
        // Bottom panel for controls and status
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));
        bottomPanel.setBackground(new Color(236, 240, 241));
        
        // Controls panel
        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        controlsPanel.setBackground(new Color(236, 240, 241));
        
        JLabel levelSelectLabel = new JLabel("Select Level:");
        levelSelectLabel.setFont(new Font("Arial", Font.BOLD, 12));
        levelSelectLabel.setForeground(new Color(52, 73, 94));
        
        controlsPanel.add(levelSelectLabel);
        controlsPanel.add(levelComboBox);
        controlsPanel.add(Box.createHorizontalStrut(30));
        controlsPanel.add(startButton);
        controlsPanel.add(resetButton);
        
        bottomPanel.add(controlsPanel, BorderLayout.CENTER);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);
        
        // Add all panels
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(statsPanel, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.PAGE_END);
    }
    
    private void setupEventListeners() {
        startButton.addActionListener(e -> startGame());
        resetButton.addActionListener(e -> resetGame());
        
        levelComboBox.addActionListener(e -> {
            if (!gameRunning) {
                String selectedLevel = (String) levelComboBox.getSelectedItem();
                currentLevel = DifficultyLevel.valueOf(selectedLevel.toUpperCase());
                levelLabel.setText("Level: " + currentLevel.getDisplayName());
                statusLabel.setText("Level changed to " + currentLevel.getDisplayName() + ". Click 'Start Game' to begin!");
            }
        });
        
        inputField.addActionListener(e -> checkWord());
        inputField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (gameRunning) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        checkWord();
                    }
                }
            }
        });
    }
    
    private void initializeWordList() {
        // Easy words - short and common
        easyWords = Arrays.asList(
            "code", "java", "class", "method", "object", "string", "array", "list",
            "loop", "if", "else", "for", "while", "true", "false", "null",
            "public", "private", "static", "void", "int", "char", "bool", "float",
            "print", "input", "data", "file", "text", "number", "value", "type",
            "test", "run", "start", "stop", "open", "close", "save", "load",
            "read", "write", "find", "sort", "search", "add", "remove", "clear",
            "size", "length", "count", "index", "key", "value", "pair", "item",
            "name", "id", "time", "date", "user", "admin", "login", "logout",
            "page", "form", "button", "link", "menu", "table", "row", "column",
            "color", "red", "blue", "green", "black", "white", "gray", "yellow"
        );
        
        // Medium words - longer and more technical
        mediumWords = Arrays.asList(
            "programming", "algorithm", "database", "software", "application",
            "development", "interface", "function", "variable", "inheritance",
            "polymorphism", "encapsulation", "abstraction", "framework", "library",
            "package", "exception", "thread", "synchronization", "collection",
            "iterator", "recursion", "iteration", "optimization", "performance",
            "efficiency", "architecture", "implementation", "testing", "debugging",
            "deployment", "configuration", "environment", "platform", "language",
            "syntax", "semantics", "compiler", "interpreter", "runtime", "memory",
            "garbage", "reference", "pointer", "binary", "search", "merge", "quick",
            "bubble", "insertion", "selection", "heap", "radix", "counting",
            "dynamic", "volatile", "transient", "synchronized", "native", "enum",
            "annotation", "metadata", "serialization", "deserialization", "reflection",
            "generics", "wildcard", "lambda", "stream", "functional", "imperative",
            "declarative", "asynchronous", "concurrent", "parallel", "distributed"
        );
        
        // Hard words - very long and complex technical terms
        hardWords = Arrays.asList(
            "implementation", "optimization", "synchronization", "configuration",
            "deserialization", "reflection", "asynchronous", "concurrent",
            "distributed", "architecture", "polymorphism", "encapsulation",
            "abstraction", "inheritance", "deployment", "environment",
            "serialization", "metaprogramming", "introspection", "interoperability",
            "extensibility", "maintainability", "scalability", "portability",
            "compatibility", "functionality", "capability", "responsibility",
            "authentication", "authorization", "cryptography", "encryption",
            "decryption", "hashing", "compression", "decompression",
            "transformation", "normalization", "denormalization", "optimization",
            "validation", "verification", "authentication", "authorization",
            "initialization", "finalization", "instantiation", "destruction",
            "construction", "deconstruction", "reconstruction", "restructuring",
            "reengineering", "refactoring", "modernization", "standardization",
            "customization", "personalization", "internationalization", "localization",
            "globalization", "regionalization", "specialization", "generalization",
            "categorization", "classification", "organization", "structuring",
            "modularization", "componentization", "systematization", "institutionalization"
        );
    }
    
    private void startGame() {
        // Update current level from combo box
        String selectedLevel = (String) levelComboBox.getSelectedItem();
        currentLevel = DifficultyLevel.valueOf(selectedLevel.toUpperCase());
        levelLabel.setText("Level: " + currentLevel.getDisplayName());
        
        gameRunning = true;
        inputField.setEnabled(true);
        inputField.requestFocus();
        startButton.setEnabled(false);
        resetButton.setEnabled(true);
        levelComboBox.setEnabled(false);
        
        statusLabel.setText("Game started! Type the word and press Enter.");
        statusLabel.setForeground(new Color(46, 204, 113));
        
        // Reset game stats
        wordsMissed = 0;
        missesLabel.setText("Misses: 0/5");
        missesLabel.setForeground(new Color(230, 126, 34));
        
        selectNewWord();
        startTimer();
    }
    
    private void resetGame() {
        gameRunning = false;
        inputField.setEnabled(false);
        inputField.setText("");
        startButton.setEnabled(true);
        resetButton.setEnabled(false);
        levelComboBox.setEnabled(true);
        
        if (gameTimer != null) {
            gameTimer.stop();
        }
        if (wordTimer != null) {
            wordTimer.stop();
            wordTimer = null;
        }
        
        timeElapsed = 0;
        wordsTyped = 0;
        correctChars = 0;
        totalChars = 0;
        wordsMissed = 0;
        
        wordLabel.setText("");
        timerLabel.setText("Time: 00:00");
        wordTimerLabel.setText("Word Time: 00:00");
        wordTimerLabel.setForeground(new Color(155, 89, 182));
        missesLabel.setText("Misses: 0/5");
        missesLabel.setForeground(new Color(230, 126, 34));
        statsLabel.setText("Words: 0 | Accuracy: 0% | WPM: 0");
        statusLabel.setText("Select difficulty and click 'Start Game' to begin!");
        statusLabel.setForeground(new Color(127, 140, 141));
    }
    
    private void selectNewWord() {
        List<String> currentWordList = getCurrentWordList();
        if (!currentWordList.isEmpty()) {
            currentWord = currentWordList.get(random.nextInt(currentWordList.size()));
            wordLabel.setText(currentWord);
            wordLabel.setForeground(new Color(41, 128, 185));
            inputField.setText("");
            inputField.requestFocus();
            
            // Start word timer for automatic progression
            startWordTimer();
        }
    }
    
    private List<String> getCurrentWordList() {
        switch (currentLevel) {
            case EASY:
                return easyWords;
            case MEDIUM:
                return mediumWords;
            case HARD:
                return hardWords;
            default:
                return easyWords;
        }
    }
    
    private void startWordTimer() {
        // Stop any existing word timer
        if (wordTimer != null) {
            wordTimer.stop();
            wordTimer = null;
        }
        
        // Reset word timer to full duration
        currentWordTimeRemaining = currentLevel.getWordTimeMs();
        updateWordTimerDisplay();
        
        wordTimer = new javax.swing.Timer(100, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Only update if this is still the current timer
                if (wordTimer != null && wordTimer.equals(e.getSource())) {
                    currentWordTimeRemaining -= 100;
                    updateWordTimerDisplay();
                    
                    if (currentWordTimeRemaining <= 0) {
                        // Time expired - count as miss
                        wordsMissed++;
                        totalChars += currentWord.length();
                        updateMissesDisplay();
                        
                        if (wordsMissed >= MAX_MISSES) {
                            gameOver();
                        } else {
                            statusLabel.setText("Time's up! Word missed. Try the next one!");
                            statusLabel.setForeground(new Color(230, 126, 34));
                            selectNewWord();
                        }
                    }
                }
            }
        });
        wordTimer.setRepeats(true);
        wordTimer.start();
    }
    
    private void updateWordTimerDisplay() {
        int seconds = currentWordTimeRemaining / 1000;
        int milliseconds = (currentWordTimeRemaining % 1000) / 100;
        wordTimerLabel.setText(String.format("Word Time: %02d:%01d", seconds, milliseconds));
        
        // Change color based on remaining time
        if (currentWordTimeRemaining <= 3000) { // Less than 3 seconds
            wordTimerLabel.setForeground(new Color(231, 76, 60)); // Red
        } else if (currentWordTimeRemaining <= 7000) { // Less than 7 seconds
            wordTimerLabel.setForeground(new Color(230, 126, 34)); // Orange
        } else {
            wordTimerLabel.setForeground(new Color(155, 89, 182)); // Purple
        }
    }
    
    private void updateMissesDisplay() {
        missesLabel.setText("Misses: " + wordsMissed + "/5");
        if (wordsMissed >= 3) {
            missesLabel.setForeground(new Color(231, 76, 60));
        } else {
            missesLabel.setForeground(new Color(230, 126, 34));
        }
    }
    
    private void gameOver() {
        gameRunning = false;
        inputField.setEnabled(false);
        startButton.setEnabled(true);
        resetButton.setEnabled(true);
        levelComboBox.setEnabled(true);
        
        if (gameTimer != null) {
            gameTimer.stop();
        }
        if (wordTimer != null) {
            wordTimer.stop();
            wordTimer = null;
        }
        
        double accuracy = totalChars > 0 ? (double) correctChars / totalChars * 100 : 0;
        double wpm = timeElapsed > 0 ? (double) wordsTyped / (timeElapsed / 600.0) : 0;
        
        statusLabel.setText(String.format("GAME OVER! Final Score: %d words, %.1f%% accuracy, %.1f WPM", 
                                        wordsTyped, accuracy, wpm));
        statusLabel.setForeground(new Color(231, 76, 60));
        
        // Show game over dialog
        int totalWordsAttempted = wordsTyped + wordsMissed;
        String message = String.format(
            "Game Over!\n\n" +
            "Final Statistics:\n" +
            "Words Typed Correctly: %d\n" +
            "Total Words Attempted: %d\n" +
            "Accuracy: %.1f%%\n" +
            "Words Per Minute: %.1f\n" +
            "Misses: %d/5\n\n" +
            "Click Reset to try again!",
            wordsTyped, totalWordsAttempted, accuracy, wpm, wordsMissed
        );
        
        JOptionPane.showMessageDialog(this, message, "Game Over", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void startTimer() {
        gameTimer = new javax.swing.Timer(100, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                timeElapsed++;
                updateTimerDisplay();
                updateStats();
            }
        });
        gameTimer.start();
    }
    
    private void updateTimerDisplay() {
        int minutes = timeElapsed / 600;
        int seconds = (timeElapsed / 10) % 60;
        timerLabel.setText(String.format("Time: %02d:%02d", minutes, seconds));
    }
    
    private void updateStats() {
        double accuracy = totalChars > 0 ? (double) correctChars / totalChars * 100 : 0;
        double wpm = timeElapsed > 0 ? (double) wordsTyped / (timeElapsed / 600.0) : 0;
        int totalWordsAttempted = wordsTyped + wordsMissed;
        
        statsLabel.setText(String.format("Words: %d | Total Words: %d | Accuracy: %.1f%% | WPM: %.1f", 
                                        wordsTyped, totalWordsAttempted, accuracy, wpm));
    }
    
    private void checkWord() {
        String userInput = inputField.getText().trim();
        
        // Stop the word timer since user submitted
        if (wordTimer != null) {
            wordTimer.stop();
            wordTimer = null;
        }
        
        if (userInput.equals(currentWord)) {
            // Correct word - do NOT count as miss
            wordsTyped++;
            correctChars += currentWord.length();
            totalChars += currentWord.length();
            
            statusLabel.setText("Correct! Great job!");
            statusLabel.setForeground(new Color(46, 204, 113));
            
            // Visual feedback
            wordLabel.setForeground(new Color(46, 204, 113));
            javax.swing.Timer feedbackTimer = new javax.swing.Timer(500, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    wordLabel.setForeground(new Color(41, 128, 185));
                    ((javax.swing.Timer) e.getSource()).stop();
                    selectNewWord(); // This will reset the timer for the next word
                }
            });
            feedbackTimer.setRepeats(false);
            feedbackTimer.start();
            
        } else if (!userInput.isEmpty()) {
            // Incorrect word - count as miss (only when user types wrong word and presses Enter)
            wordsMissed++;
            totalChars += Math.max(userInput.length(), currentWord.length());
            updateMissesDisplay();
            
            statusLabel.setText("Incorrect! Word missed.");
            statusLabel.setForeground(new Color(231, 76, 60));
            
            // Visual feedback
            wordLabel.setForeground(new Color(231, 76, 60));
            javax.swing.Timer feedbackTimer = new javax.swing.Timer(500, new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    wordLabel.setForeground(new Color(41, 128, 185));
                    ((javax.swing.Timer) e.getSource()).stop();
                    
                    if (wordsMissed >= MAX_MISSES) {
                        gameOver();
                    } else {
                        selectNewWord(); // This will reset the timer for the next word
                    }
                }
            });
            feedbackTimer.setRepeats(false);
            feedbackTimer.start();
        }
        
        inputField.setText("");
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TypingSpeedGame().setVisible(true);
        });
    }
}