package com.airline;

import com.airline.gui.MainFrame;

import javax.swing.*;

/**
 * Application entry point. Sets a native-looking Look & Feel where
 * available, then launches the main window on the Swing event thread.
 */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fall back silently to the default cross-platform Look & Feel.
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
