package com.geoxify.util;

public class ConsoleUtil {

    /**
     * Prints text to the console character-by-character to simulate 
     * an AI typing out the response in real-time.
     *
     * @param text The full string to print.
     */
    public static void printTypewriter(String text) {
        if (text == null) return;

        for (char c : text.toCharArray()) {
            System.out.print(c);
            try {
                // 15 milliseconds per character provides a fast, natural reading speed.
                // Increase this number to make the typing slower.
                Thread.sleep(3);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                // If interrupted, just print the rest of the text instantly
                System.out.print(text.substring(text.indexOf(c) + 1));
                break;
            }
        }
        System.out.println(); // Print a final newline when done
    }
}