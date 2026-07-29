package com.airline.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Central place for the color palette, fonts and small reusable UI factory
 * methods so every panel in the application looks consistent.
 */
public final class UITheme {
    public static final Color NAVY = new Color(16, 42, 67);
    public static final Color NAVY_DARK = new Color(10, 27, 43);
    public static final Color SKY_BLUE = new Color(41, 128, 185);
    public static final Color ACCENT_GOLD = new Color(230, 165, 45);
    public static final Color LIGHT_BG = new Color(244, 247, 250);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color SUCCESS = new Color(39, 174, 96);
    public static final Color DANGER = new Color(192, 57, 43);
    public static final Color TEXT_MUTED = new Color(108, 122, 137);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 15);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 13);

    private UITheme() { }

    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        styleButton(b, SKY_BLUE, Color.WHITE);
        return b;
    }

    public static JButton accentButton(String text) {
        JButton b = new JButton(text);
        styleButton(b, ACCENT_GOLD, NAVY_DARK);
        return b;
    }

    public static JButton dangerButton(String text) {
        JButton b = new JButton(text);
        styleButton(b, DANGER, Color.WHITE);
        return b;
    }

    public static JButton successButton(String text) {
        JButton b = new JButton(text);
        styleButton(b, SUCCESS, Color.WHITE);
        return b;
    }

    public static JButton ghostButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT_LABEL);
        b.setBackground(LIGHT_BG);
        b.setForeground(NAVY);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 18, 10, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static void styleButton(JButton b, Color bg, Color fg) {
        b.setFont(FONT_LABEL);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 20, 10, 20));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.setBorderPainted(false);
    }

    public static JLabel sectionHeader(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_HEADER);
        l.setForeground(NAVY);
        return l;
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(224, 229, 235), 1, true),
                new EmptyBorder(18, 18, 18, 18)));
        return p;
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 208, 216), 1, true),
                new EmptyBorder(6, 8, 6, 8)));
    }

    public static void styleComboBox(JComboBox<?> box) {
        box.setFont(FONT_BODY);
        box.setBackground(Color.WHITE);
    }
}
