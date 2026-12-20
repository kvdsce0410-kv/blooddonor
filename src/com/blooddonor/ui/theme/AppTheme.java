package com.blooddonor.ui.theme;

import java.awt.Color;
import java.awt.Font;
import javax.swing.UIManager;

/**
 * Centralized color palette and typography matching the Smart Blood Donor Finder UI reference designs.
 */
public final class AppTheme {

    public static final Color PRIMARY_RED = new Color(0xE5, 0x09, 0x20);
    public static final Color DARK_RED = new Color(0xB8, 0x00, 0x16);
    public static final Color HOVER_RED = new Color(0xCC, 0x08, 0x1C);
    public static final Color LIGHT_PINK_BG = new Color(0xFF, 0xF0, 0xF2);
    public static final Color SOFT_PINK_CARD = new Color(0xFF, 0xF5, 0xF6);
    public static final Color PINK_ACCENT_WAVE = new Color(0xFC, 0xDC, 0xE1);
    public static final Color SIDEBAR_ACTIVE_BG = new Color(0xFF, 0xE3, 0xE7);
    public static final Color BORDER_LIGHT = new Color(0xF1, 0xD4, 0xD8);
    public static final Color BORDER_GRAY = new Color(0xEA, 0xEA, 0xEE);

    public static final Color WHITE = Color.WHITE;
    public static final Color TEXT_DARK = new Color(0x19, 0x19, 0x19);
    public static final Color TEXT_MUTED = new Color(0x66, 0x66, 0x6E);

    public static final Color SUCCESS_GREEN = new Color(0x15, 0x94, 0x47);
    public static final Color MINT_BG = new Color(0xEE, 0xFB, 0xF3);
    public static final Color MINT_BORDER = new Color(0xBF, 0xE7, 0xCD);

    public static final Color INFO_BLUE = new Color(0x1E, 0x78, 0xD6);
    public static final Color BLUE_BG = new Color(0xEF, 0xF7, 0xFF);
    public static final Color BLUE_BORDER = new Color(0xC7, 0xE1, 0xFA);

    public static final Color AMBER_TEXT = new Color(0xB4, 0x53, 0x09);
    public static final Color AMBER_BG = new Color(0xFF, 0xF3, 0xDB);

    public static final Font FONT_HERO = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 21);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_KPI = new Font("Segoe UI", Font.BOLD, 26);

    private AppTheme() {
    }

    public static void installLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        UIManager.put("Panel.background", WHITE);
        UIManager.put("OptionPane.background", WHITE);
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_BODY_BOLD);
        UIManager.put("ScrollPane.border", null);
    }
}
