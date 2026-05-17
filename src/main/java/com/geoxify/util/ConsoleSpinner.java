package com.geoxify.util;

/**
 * A utility thread that displays a rotating ASCII spinner in the console.
 * Provides visual feedback during blocking network calls.
 */
public class ConsoleSpinner extends Thread {
    private volatile boolean running = true;

    @Override
    public void run() {
        String[] frames = {"|", "/", "-", "\\"};
        int i = 0;

        while (running) {
            // \r returns the carriage to the start of the line, overwriting the previous frame
            System.out.print("\r" + frames[i++ % 4] + " Thinking...");
            try {
                Thread.sleep(150);
            } catch (InterruptedException e) {
                // If interrupted, break the loop immediately to stop spinning
                break;
            }
        }

        // Clear the line completely when the spinner stops
        System.out.print("\r" + " ".repeat(20) + "\r");
    }

    /**
     * Signals the thread to stop and interrupts it to wake it from sleep immediately.
     */
    public void stopSpinner() {
        running = false;
        this.interrupt();
    }
}