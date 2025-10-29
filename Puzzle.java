package OOP;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

interface PuzzleGame {
    void startPuzzle(int level, Integer savedTime);
    void savePuzzle();
    void loadPuzzle();
}

public class Puzzle extends JFrame implements PuzzleGame {
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private final JPanel puzzlePage;
    private BufferedImage puzzleImage;
    private final JTextArea promptArea = new JTextArea("Welcome to the Puzzle Solver");
    private ArrayList<JButton> puzzlePieces;
    private int currentLevel;
    private File selectedImageFile;
    private Timer puzzleTimer;
    private int timeLeft;
    private JLabel timerLabel;

    public Puzzle() {
        setTitle("Puzzle solver");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        puzzlePage = new JPanel(new BorderLayout());
        puzzlePieces = new ArrayList<>();

        JPanel entryPage = new JPanel(new BorderLayout());
        promptArea.setEditable(false);
        entryPage.add(promptArea, BorderLayout.NORTH);
        JLabel heading = new JLabel("Let's Solve Puzzle", SwingConstants.CENTER);
        heading.setFont(new Font("Serif", Font.BOLD, 36));
        heading.setForeground(Color.BLUE);

        JButton goButton = new JButton("Go");
        goButton.setFont(new Font("Arial", Font.BOLD, 20));
        goButton.addActionListener(e -> cardLayout.show(mainPanel, "LevelSelectionPage"));

        entryPage.add(heading, BorderLayout.CENTER);
        entryPage.add(goButton, BorderLayout.SOUTH);

        JPanel levelSelectionPage = new JPanel(new GridBagLayout());
        levelSelectionPage.setBackground(Color.LIGHT_GRAY);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 5, 10, 10));
        buttonPanel.setOpaque(false);

        String[] levels = {"Level 1", "Level 2", "Level 3", "Level 4", "Level 5"};
        for (int i = 0; i < levels.length; i++) {
            int level = i + 1;
            JButton levelButton = new JButton(levels[i]);
            levelButton.setFont(new Font("Arial", Font.BOLD, 16));
            levelButton.setPreferredSize(new Dimension(150, 50));
            levelButton.addActionListener(e -> selectImageAndStartPuzzle(level));
            buttonPanel.add(levelButton);
        }

        levelSelectionPage.add(buttonPanel, gbc);

        mainPanel.add(entryPage, "EntryPage");
        mainPanel.add(levelSelectionPage, "LevelSelectionPage");
        mainPanel.add(puzzlePage, "PuzzlePage");

        add(mainPanel, BorderLayout.CENTER);
        cardLayout.show(mainPanel, "EntryPage");
    }

    private void selectImageAndStartPuzzle(int level) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Puzzle Image");
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Image Files", "jpg", "jpeg", "png");
        fileChooser.setFileFilter(filter);

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            selectedImageFile = fileChooser.getSelectedFile();
            startPuzzle(level, null);
        } else {
            JOptionPane.showMessageDialog(this, "No image selected. Please select an image to continue.", "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }

    @Override
    public void startPuzzle(int level, Integer savedTime) {
        try {
            currentLevel = level;
            if (selectedImageFile == null) {
                throw new IOException("No image file selected.");
            }
            BufferedImage originalImage = ImageIO.read(selectedImageFile);

            int gridSize;
            int defaultTimerDuration;
            switch (level) {
                case 1 -> {
                    gridSize = 2;
                    defaultTimerDuration = 30 * 1000;
                }
                case 2 -> {
                    gridSize = 3;
                    defaultTimerDuration = 60 * 1000;
                }
                case 3 -> {
                    gridSize = 4;
                    defaultTimerDuration = 90 * 1000;
                }
                case 4 -> {
                    gridSize = 5;
                    defaultTimerDuration = 2 * 60 * 1000;
                }
                case 5 -> {
                    gridSize = 6;
                    defaultTimerDuration = 3 * 60 * 1000;
                }
                default -> throw new IllegalArgumentException("Invalid level: " + level);
            }

            timeLeft = savedTime != null ? savedTime : defaultTimerDuration / 1000;

            int panelWidth = puzzlePage.getWidth() > 0 ? puzzlePage.getWidth() : 800;
            int panelHeight = puzzlePage.getHeight() > 0 ? puzzlePage.getHeight() : 600;
            Image scaledImage = originalImage.getScaledInstance(panelWidth, panelHeight, Image.SCALE_SMOOTH);
            puzzleImage = new BufferedImage(panelWidth, panelHeight, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = puzzleImage.createGraphics();
            g2d.drawImage(scaledImage, 0, 0, null);
            g2d.dispose();

            int pieceWidth = puzzleImage.getWidth() / gridSize;
            int pieceHeight = puzzleImage.getHeight() / gridSize;

            puzzlePieces.clear();
            JPanel puzzleGrid = new JPanel(new GridLayout(gridSize, gridSize));
            JButton[] selectedButtons = new JButton[2];

            for (int row = 0; row < gridSize; row++) {
                for (int col = 0; col < gridSize; col++) {
                    BufferedImage piece = puzzleImage.getSubimage(col * pieceWidth, row * pieceHeight, pieceWidth, pieceHeight);
                    ImageIcon icon = new ImageIcon(piece);
                    JButton button = new JButton(icon);
                    button.putClientProperty("position", row * gridSize + col);
                    puzzlePieces.add(button);

                    button.addActionListener(e -> {
                        if (selectedButtons[0] == null) {
                            selectedButtons[0] = button;
                        } else if (selectedButtons[1] == null) {
                            selectedButtons[1] = button;

                            swapButtons(selectedButtons[0], selectedButtons[1]);

                            selectedButtons[0] = null;
                            selectedButtons[1] = null;

                            checkPuzzle(puzzlePieces);
                        }
                    });

                    puzzleGrid.add(button);
                }
            }

            if (savedTime == null) {
                Collections.shuffle(puzzlePieces);
            }
            puzzleGrid.removeAll();
            for (JButton piece : puzzlePieces) {
                puzzleGrid.add(piece);
            }

            JPanel controlPanel = new JPanel(new FlowLayout());
            JButton saveButton = new JButton("Save Puzzle");
            saveButton.addActionListener(e -> savePuzzle());
            JButton loadButton = new JButton("Load Puzzle");
            loadButton.addActionListener(e -> loadPuzzle());

            controlPanel.add(saveButton);
            controlPanel.add(loadButton);

            timerLabel = new JLabel("Time Left: " + timeLeft + "s");
            timerLabel.setFont(new Font("Arial", Font.BOLD, 16));

            JPanel timerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            timerPanel.add(timerLabel);

            JPanel southPanel = new JPanel(new BorderLayout());
            southPanel.add(controlPanel, BorderLayout.WEST);
            southPanel.add(timerPanel, BorderLayout.EAST);

            puzzlePage.removeAll();
            puzzlePage.add(new JLabel("Solve the Puzzle!", SwingConstants.CENTER), BorderLayout.NORTH);
            puzzlePage.add(puzzleGrid, BorderLayout.CENTER);
            puzzlePage.add(southPanel, BorderLayout.SOUTH);

            puzzlePage.revalidate();
            puzzlePage.repaint();

            cardLayout.show(mainPanel, "PuzzlePage");

            startTimer();

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error loading puzzle image: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            cardLayout.show(mainPanel, "LevelSelectionPage");
        }
    }

    private void startTimer() {
        if (puzzleTimer != null) {
            puzzleTimer.stop();
        }

        puzzleTimer = new Timer(1000, new ActionListener() {
            
            public void actionPerformed(ActionEvent e) {
                timeLeft--;
                timerLabel.setText("Time Left: " + timeLeft + "s");

                if (timeLeft <= 0) {
                    puzzleTimer.stop();
                    int choice = JOptionPane.showOptionDialog(
                        Puzzle.this,
                        "⏰ Time's up! You lost the puzzle.\nWhat would you like to do next?",
                        "Time's Up",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE,
                        null,
                        new String[]{"Play Again", "Quit"},
                        "Play Again"
                    );

                    if (choice == JOptionPane.YES_OPTION) {
                        cardLayout.show(mainPanel, "LevelSelectionPage");
                    } else if (choice == JOptionPane.NO_OPTION) {
                        System.exit(0);
                    }
                }
            }
        });
        puzzleTimer.setRepeats(true);
        puzzleTimer.start();
    }

    private void swapButtons(JButton button1, JButton button2) {
        Icon tempIcon = button1.getIcon();
        button1.setIcon(button2.getIcon());
        button2.setIcon(tempIcon);

        Object tempPosition = button1.getClientProperty("position");
        button1.putClientProperty("position", button2.getClientProperty("position"));
        button2.putClientProperty("position", tempPosition);
    }

    private void checkPuzzle(ArrayList<JButton> pieces) {
        boolean isSolved = true;
        for (int i = 0; i < pieces.size(); i++) {
            int correctPosition = (int) pieces.get(i).getClientProperty("position");
            if (correctPosition != i) {
                isSolved = false;
                break;
            }
        }

        if (isSolved) {
            if (puzzleTimer != null) {
                puzzleTimer.stop();
            }
            int choice = JOptionPane.showOptionDialog(
                this,
                "🎉😊 Congratulations! You solved the puzzle! 😊🎉\nWhat would you like to do next?",
                "Puzzle Solved",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                new String[]{"OK", "Quit Puzzle"},
                "OK"
            );

            if (choice == JOptionPane.YES_OPTION) {
                cardLayout.show(mainPanel, "LevelSelectionPage");
            } else if (choice == JOptionPane.NO_OPTION) {
                System.exit(0);
            }
        }
    }

    
    public void savePuzzle() {
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Puzzle State");
            FileNameExtensionFilter filter = new FileNameExtensionFilter("Puzzle Files", "puzzle");
            fileChooser.setFileFilter(filter);
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();
                if (!file.getName().endsWith(".puzzle")) {
                    file = new File(file.getAbsolutePath() + ".puzzle");
                }

                try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
                    oos.writeInt(currentLevel);
                    oos.writeObject(selectedImageFile.getAbsolutePath());
                    oos.writeInt(timeLeft);

                    int[] positions = new int[puzzlePieces.size()];
                    ImageIcon[] icons = new ImageIcon[puzzlePieces.size()];
                    for (int i = 0; i < puzzlePieces.size(); i++) {
                        positions[i] = (int) puzzlePieces.get(i).getClientProperty("position");
                        icons[i] = (ImageIcon) puzzlePieces.get(i).getIcon();
                    }
                    oos.writeObject(positions);
                    oos.writeObject(icons);
                    JOptionPane.showMessageDialog(this, "Puzzle state saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving puzzle state: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void loadPuzzle() {
        try {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Load Puzzle State");
            FileNameExtensionFilter filter = new FileNameExtensionFilter("Puzzle Files", "puzzle");
            fileChooser.setFileFilter(filter);

            if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File file = fileChooser.getSelectedFile();

                try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                    int level = ois.readInt();
                    String imagePath = (String) ois.readObject();
                    int remainingTime = ois.readInt();
                    int[] positions = (int[]) ois.readObject();
                    ImageIcon[] icons = (ImageIcon[]) ois.readObject();

                    selectedImageFile = new File(imagePath);
                    startPuzzle(level, remainingTime);

                    for (int i = 0; i < puzzlePieces.size(); i++) {
                        puzzlePieces.get(i).setIcon(icons[i]);
                        puzzlePieces.get(i).putClientProperty("position", positions[i]);
                    }

                    JOptionPane.showMessageDialog(this, "Puzzle loaded successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Error loading puzzle: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Puzzle app = new Puzzle();
            app.setVisible(true);
        });
    }
}