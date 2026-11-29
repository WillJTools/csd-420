/*
 * Author: William Judd II
 * Date: November 29, 2026
 * Course: CSD-420
 * Assignment: Module 8.2
 *
 * Description: Displays random letters, digits, and special
 * characters using three threads.
 *
 * Reference: Professor Darrell Payne's Module 8 thread examples.
 */

import java.lang.reflect.InvocationTargetException;
import javax.swing.*;

public class JuddThreeThreads implements Runnable {

    private static final int COUNT = 10000;

    private JTextArea textArea;
    private String characters;

    /**
     * Creates a task using the given text area and characters.
     *
     * @param textArea the area used to display characters
     * @param characters the characters used by the thread
     */
    public JuddThreeThreads(JTextArea textArea, String characters) {
        this.textArea = textArea;
        this.characters = characters;
    }

    /**
     * Generates and displays 10,000 random characters.
     */
    @Override
    public void run() {

        try {
            for (int i = 0; i < COUNT; i++) {

                int index = (int) (Math.random() * characters.length());
                char character = characters.charAt(index);

                // Display each character in the shared text area.
                SwingUtilities.invokeAndWait(() ->
                        textArea.append(String.valueOf(character)));
            }

            System.out.println(Thread.currentThread().getName()
                    + " completed " + COUNT + " characters.");

        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            exception.printStackTrace();

        } catch (InvocationTargetException exception) {
            exception.printStackTrace();
        }
    }

    /**
     * Creates the window and starts the three threads.
     */
    private static void createWindow() {

        JFrame frame = new JFrame("Judd Three Threads");
        JTextArea textArea = new JTextArea(25, 60);

        textArea.setEditable(false);
        textArea.setLineWrap(true);

        frame.add(new JScrollPane(textArea));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // Create three threads with different character sets.
        Thread letters = new Thread(
                new JuddThreeThreads(textArea,
                        "abcdefghijklmnopqrstuvwxyz"), "Letters");

        Thread digits = new Thread(
                new JuddThreeThreads(textArea,
                        "0123456789"), "Digits");

        Thread symbols = new Thread(
                new JuddThreeThreads(textArea,
                        "!@#$%^&*"), "Symbols");

        letters.start();
        digits.start();
        symbols.start();
    }

    /**
     * Runs the application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> createWindow());
    }
}