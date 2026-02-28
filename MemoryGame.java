import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class MemoryGame extends JFrame {
    private JButton[] buttons;
    private int[] cardValues;
    private boolean[] cardRevealed;
    private int firstSelection = -1;
    private int secondSelection = -1;
    private int attempts = 0;
    private final String HISTORY_FILE = "history.txt";

    public MemoryGame() {
        setTitle("Memory Game");
        setSize(400, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(4, 4));

        buttons = new JButton[16];
        cardValues = new int[16];
        cardRevealed = new boolean[16];

        initGame();
        setVisible(true);
    }

    private void initGame() {
        java.util.List<Integer> values = new java.util.ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            values.add(i);
            values.add(i);
        }
        Collections.shuffle(values);

        for (int i = 0; i < 16; i++) {
            cardValues[i] = values.get(i);
            cardRevealed[i] = false;
            buttons[i] = new JButton("?");
            final int index = i;

            buttons[i].addActionListener(e -> handleCardClick(index));
            add(buttons[i]);
        }
    }

    private void handleCardClick(int index) {
        if (cardRevealed[index] || index == firstSelection) return;

        buttons[index].setText(String.valueOf(cardValues[index]));
        if (firstSelection == -1) {
            firstSelection = index;
        } else {
            secondSelection = index;
            attempts++;
            Timer timer = new Timer(1000, e -> checkMatch());
timer.setRepeats(false);
timer.start();
        }
    }

    private void checkMatch() {
        if (cardValues[firstSelection] == cardValues[secondSelection]) {
            cardRevealed[firstSelection] = true;
            cardRevealed[secondSelection] = true;
        } else {
            buttons[firstSelection].setText("?");
            buttons[secondSelection].setText("?");
        }
        firstSelection = -1;
        secondSelection = -1;

        if (isGameComplete()) {
            JOptionPane.showMessageDialog(this, "Game complete in " + attempts + " attempts!");
            saveAttemptsToFile();
        }
    }

    private boolean isGameComplete() {
        for (boolean revealed : cardRevealed) {
            if (!revealed) return false;
        }
        return true;
    }

    private void saveAttemptsToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HISTORY_FILE, true))) {
            writer.write("Attempts: " + attempts + " - " + new Date().toString());
            writer.newLine();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving to file: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MemoryGame::new);
    }
}
