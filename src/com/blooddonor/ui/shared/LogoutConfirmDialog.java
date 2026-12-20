package com.blooddonor.ui.shared;

import com.blooddonor.service.SessionManager;
import com.blooddonor.ui.auth.LoginFrame;
import com.blooddonor.ui.components.PinkWaveHeaderPanel;
import com.blooddonor.ui.components.RoundedButton;
import com.blooddonor.ui.components.RoundedPanel;
import com.blooddonor.ui.theme.AppTheme;
import com.blooddonor.util.AssetManager;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Logout confirmation dialog matching Reference Image 3 (3D red exit door,
 * "Are you sure you want to logout?", Cancel & Logout buttons, redirects to LoginFrame).
 */
public final class LogoutConfirmDialog {

    private LogoutConfirmDialog() {
    }

    public static void showAndHandle(JFrame parentFrame) {
        JDialog dlg = new JDialog((Frame) parentFrame, "Logout", true);
        dlg.setSize(410, 340);
        dlg.setLocationRelativeTo(parentFrame);

        PinkWaveHeaderPanel bg = new PinkWaveHeaderPanel(new GridBagLayout());

        RoundedPanel card = new RoundedPanel(20, Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setContentPadding(24, 28, 24, 28);
        card.setPreferredSize(new Dimension(350, 275));

        JLabel icon = new JLabel(new ImageIcon(AssetManager.getExitDoor3D(92)));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel question = new JLabel("Are you sure you want to logout?", SwingConstants.CENTER);
        question.setFont(AppTheme.FONT_SUBTITLE);
        question.setForeground(AppTheme.TEXT_DARK);
        question.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("You will be redirected to login page.", SwingConstants.CENTER);
        sub.setFont(AppTheme.FONT_SMALL);
        sub.setForeground(AppTheme.TEXT_MUTED);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        btnRow.setOpaque(false);
        RoundedButton cancelBtn = RoundedButton.outlineGray("Cancel");
        cancelBtn.setPreferredSize(new Dimension(118, 38));
        cancelBtn.addActionListener(e -> dlg.dispose());

        RoundedButton logoutBtn = RoundedButton.primaryRed("Logout");
        logoutBtn.setPreferredSize(new Dimension(118, 38));
        logoutBtn.addActionListener(e -> {
            SessionManager.clear();
            dlg.dispose();
            new LoginFrame().setVisible(true);
            parentFrame.dispose();
        });

        btnRow.add(cancelBtn);
        btnRow.add(logoutBtn);

        card.add(icon);
        card.add(Box.createVerticalStrut(10));
        card.add(question);
        card.add(Box.createVerticalStrut(6));
        card.add(sub);
        card.add(Box.createVerticalStrut(18));
        card.add(btnRow);

        bg.add(card);
        dlg.setContentPane(bg);
        dlg.setVisible(true);
    }
}
