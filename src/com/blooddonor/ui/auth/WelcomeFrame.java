package com.blooddonor.ui.auth;

import com.blooddonor.ui.components.PinkWaveHeaderPanel;
import com.blooddonor.ui.components.RoundedButton;
import com.blooddonor.ui.components.RoundedPanel;
import com.blooddonor.ui.components.VectorIcons;
import com.blooddonor.ui.theme.AppTheme;
import com.blooddonor.util.AssetManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Step 1: Branded Welcome Screen with blood drop logo, blood bag & heart illustrations,
 * ECG waveform, and Get Started / Login / Create Account actions.
 */
public class WelcomeFrame extends JFrame {

    public WelcomeFrame() {
        setTitle("Smart Blood Donor Finder — Welcome");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 680);
        setMinimumSize(new Dimension(940, 600));
        setLocationRelativeTo(null);

        PinkWaveHeaderPanel root = new PinkWaveHeaderPanel(new BorderLayout(20, 20)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                PinkWaveHeaderPanel.paintEcg(g2, 40, getHeight() - 48, getWidth() - 80, 24);
                g2.dispose();
            }
        };
        root.setTopToBottomWash(true);
        root.setBorder(new EmptyBorder(24, 38, 30, 38));

        // Top Navigation Brand Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JPanel brandBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandBox.setOpaque(false);
        JLabel logoDrop = new JLabel(new ImageIcon(AssetManager.getBloodDrop(42, 48)));
        JLabel brandName = new JLabel("Blood Donor Finder");
        brandName.setFont(new Font("Segoe UI", Font.BOLD, 22));
        brandName.setForeground(AppTheme.TEXT_DARK);
        brandBox.add(logoDrop);
        brandBox.add(brandName);

        JPanel topButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        topButtons.setOpaque(false);
        RoundedButton topLoginBtn = RoundedButton.outlinePink("Login");
        topLoginBtn.setPreferredSize(new Dimension(112, 40));
        topLoginBtn.addActionListener(e -> openLogin());

        RoundedButton topRegBtn = RoundedButton.primaryRed("Create Account");
        topRegBtn.setPreferredSize(new Dimension(154, 40));
        topRegBtn.addActionListener(e -> openRegister());

        topButtons.add(topLoginBtn);
        topButtons.add(topRegBtn);

        topBar.add(brandBox, BorderLayout.WEST);
        topBar.add(topButtons, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // Center Hero Section
        JPanel heroGrid = new JPanel(new GridBagLayout());
        heroGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 14, 10, 14);
        gbc.fill = GridBagConstraints.BOTH;

        // Left: Copy + CTA Buttons
        JPanel leftCopy = new JPanel();
        leftCopy.setOpaque(false);
        leftCopy.setLayout(new BoxLayout(leftCopy, BoxLayout.Y_AXIS));

        JPanel pillRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pillRow.setOpaque(false);
        pillRow.setAlignmentX(LEFT_ALIGNMENT);
        RoundedPanel tagPill = new RoundedPanel(20, AppTheme.SIDEBAR_ACTIVE_BG);
        tagPill.setShowShadow(false);
        tagPill.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JLabel heartMini = new JLabel(VectorIcons.create(VectorIcons.Kind.HEART, 14, AppTheme.PRIMARY_RED));
        JLabel tagText = new JLabel("Donate Blood, Save Lives");
        tagText.setFont(AppTheme.FONT_BODY_BOLD);
        tagText.setForeground(AppTheme.DARK_RED);
        tagPill.add(heartMini);
        tagPill.add(tagText);
        pillRow.add(tagPill);

        JLabel title = new JLabel("<html><span style='color:#191919;'>SMART BLOOD</span><br><span style='color:#E50920;'>DONOR FINDER</span></html>");
        title.setFont(new Font("Segoe UI", Font.BOLD, 40));
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Donate Blood, Save Lives");
        subtitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        subtitle.setForeground(AppTheme.DARK_RED);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel welcomeMsg = new JLabel("<html>Welcome to the Smart Blood Donor Finder platform. Connect quickly with verified blood donors, submit urgent blood requests, manage hospital bloodstock, and register for upcoming community donation camps.</html>");
        welcomeMsg.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        welcomeMsg.setForeground(AppTheme.TEXT_MUTED);
        welcomeMsg.setAlignmentX(LEFT_ALIGNMENT);
        welcomeMsg.setMaximumSize(new Dimension(490, 120));

        JPanel ctaRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        ctaRow.setOpaque(false);
        ctaRow.setAlignmentX(LEFT_ALIGNMENT);

        RoundedButton getStartedBtn = RoundedButton.primaryRed("Get Started");
        getStartedBtn.setButtonIcon(VectorIcons.create(VectorIcons.Kind.BLOOD_DROP, 16, Color.WHITE));
        getStartedBtn.setPreferredSize(new Dimension(152, 44));
        getStartedBtn.addActionListener(e -> openLogin());

        RoundedButton loginBtn = RoundedButton.outlinePink("Login");
        loginBtn.setPreferredSize(new Dimension(112, 44));
        loginBtn.addActionListener(e -> openLogin());

        RoundedButton createAccBtn = RoundedButton.successGreen("Create Account");
        createAccBtn.setPreferredSize(new Dimension(154, 44));
        createAccBtn.addActionListener(e -> openRegister());

        ctaRow.add(getStartedBtn);
        ctaRow.add(loginBtn);
        ctaRow.add(createAccBtn);

        leftCopy.add(Box.createVerticalGlue());
        leftCopy.add(pillRow);
        leftCopy.add(Box.createVerticalStrut(14));
        leftCopy.add(title);
        leftCopy.add(Box.createVerticalStrut(8));
        leftCopy.add(subtitle);
        leftCopy.add(Box.createVerticalStrut(14));
        leftCopy.add(welcomeMsg);
        leftCopy.add(Box.createVerticalStrut(24));
        leftCopy.add(ctaRow);
        leftCopy.add(Box.createVerticalGlue());

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.54;
        gbc.weighty = 1.0;
        heroGrid.add(leftCopy, gbc);

        // Right: Visual Showcase Card (Large Blood Drop + Blood Bag + Heart)
        RoundedPanel visualCard = new RoundedPanel(24, Color.WHITE);
        visualCard.setGradient(Color.WHITE, AppTheme.SOFT_PINK_CARD);
        visualCard.setLayout(new BorderLayout(10, 10));
        visualCard.setContentPadding(22, 22, 22, 22);

        JPanel illustRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 12));
        illustRow.setOpaque(false);

        JLabel bigDrop = new JLabel(new ImageIcon(AssetManager.getBloodDrop(165, 200)));
        JLabel bagHeart = new JLabel(new ImageIcon(AssetManager.getBloodBagAndHeart(210, 210)));
        illustRow.add(bigDrop);
        illustRow.add(bagHeart);

        RoundedPanel heartBanner = new RoundedPanel(16, AppTheme.WHITE);
        heartBanner.setShowShadow(false);
        heartBanner.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 8));
        JLabel hIcon = new JLabel(new ImageIcon(AssetManager.scaleImage(AssetManager.getHeart3D(28), 24, 24)));
        JLabel hTxt = new JLabel("Your one donation can save up to 3 lives", SwingConstants.CENTER);
        hTxt.setFont(AppTheme.FONT_BODY_BOLD);
        hTxt.setForeground(AppTheme.TEXT_DARK);
        JLabel hIcon2 = new JLabel(new ImageIcon(AssetManager.scaleImage(AssetManager.getHeart3D(28), 24, 24)));
        heartBanner.add(hIcon);
        heartBanner.add(hTxt);
        heartBanner.add(hIcon2);

        visualCard.add(illustRow, BorderLayout.CENTER);
        visualCard.add(heartBanner, BorderLayout.SOUTH);

        gbc.gridx = 1;
        gbc.weightx = 0.46;
        heroGrid.add(visualCard, gbc);

        root.add(heroGrid, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void openLogin() {
        new LoginFrame().setVisible(true);
        dispose();
    }

    private void openRegister() {
        new RegisterFrame().setVisible(true);
        dispose();
    }
}
