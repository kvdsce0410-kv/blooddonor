package com.blooddonor.ui.admin;

import com.blooddonor.model.User;
import com.blooddonor.service.SessionManager;
import com.blooddonor.ui.auth.LoginFrame;
import com.blooddonor.ui.components.PinkWaveHeaderPanel;
import com.blooddonor.ui.components.SidebarPanel;
import com.blooddonor.ui.components.TopHeaderBar;
import com.blooddonor.ui.components.VectorIcons;
import com.blooddonor.ui.shared.LogoutConfirmDialog;
import com.blooddonor.ui.shared.SettingsPanel;
import com.blooddonor.ui.theme.AppTheme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.Arrays;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Main Admin Dashboard frame matching Reference Image 3 with the exact 10 sidebar items.
 */
public class AdminDashboardFrame extends JFrame {

    private final SidebarPanel sidebar;
    private final TopHeaderBar topBar;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardsPanel = new JPanel(cardLayout);

    private final AdminHomePanel homePanel;
    private final AdminProfilePanel profilePanel;
    private final ManageDonorsPanel manageDonorsPanel;
    private final ManageSeekersPanel manageSeekersPanel;
    private final BloodStockPanel bloodStockPanel;
    private final DonationCampsPanel donationCampsPanel;
    private final NotificationsPanel notificationsPanel;
    private final ReportsPanel reportsPanel;
    private final SettingsPanel settingsPanel;

    public AdminDashboardFrame(User user) {
        setTitle("Smart Blood Donor Finder \u2014 Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1260, 780);
        setMinimumSize(new Dimension(1080, 700));
        setLocationRelativeTo(null);

        // Exact 10 items required in the Admin sidebar
        List<SidebarPanel.NavItem> navItems = Arrays.asList(
                new SidebarPanel.NavItem("Dashboard", "Dashboard", VectorIcons.Kind.HOME),
                new SidebarPanel.NavItem("My Profile", "My Profile", VectorIcons.Kind.PROFILE),
                new SidebarPanel.NavItem("Manage Donors", "Manage Donors", VectorIcons.Kind.DONORS),
                new SidebarPanel.NavItem("Manage Seekers", "Manage Seekers", VectorIcons.Kind.SEARCH),
                new SidebarPanel.NavItem("Bloodstock", "Bloodstock", VectorIcons.Kind.STOCK),
                new SidebarPanel.NavItem("Donation Camps", "Donation Camps", VectorIcons.Kind.CAMP),
                new SidebarPanel.NavItem("Notifications", "Notifications", VectorIcons.Kind.BELL),
                new SidebarPanel.NavItem("Report", "Report", VectorIcons.Kind.REPORT),
                new SidebarPanel.NavItem("Settings", "Settings", VectorIcons.Kind.SETTINGS),
                new SidebarPanel.NavItem("Logout", "Logout", VectorIcons.Kind.LOGOUT)
        );

        sidebar = new SidebarPanel(navItems, user, this::navigateTo, () -> LogoutConfirmDialog.showAndHandle(this));

        PinkWaveHeaderPanel contentBg = new PinkWaveHeaderPanel(new BorderLayout());
        topBar = new TopHeaderBar(VectorIcons.create(VectorIcons.Kind.HOME, 22, AppTheme.PRIMARY_RED), "Dashboard");

        homePanel = new AdminHomePanel(this::navigateTo);
        profilePanel = new AdminProfilePanel(() -> sidebar.updateUser(SessionManager.getCurrentUser()));
        manageDonorsPanel = new ManageDonorsPanel();
        manageSeekersPanel = new ManageSeekersPanel();
        bloodStockPanel = new BloodStockPanel();
        donationCampsPanel = new DonationCampsPanel();
        notificationsPanel = new NotificationsPanel();
        reportsPanel = new ReportsPanel();
        settingsPanel = new SettingsPanel(true, () -> LogoutConfirmDialog.showAndHandle(this), () -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        cardsPanel.setOpaque(false);
        cardsPanel.add(homePanel, "Dashboard");
        cardsPanel.add(profilePanel, "My Profile");
        cardsPanel.add(manageDonorsPanel, "Manage Donors");
        cardsPanel.add(manageSeekersPanel, "Manage Seekers");
        cardsPanel.add(bloodStockPanel, "Bloodstock");
        cardsPanel.add(donationCampsPanel, "Donation Camps");
        cardsPanel.add(notificationsPanel, "Notifications");
        cardsPanel.add(reportsPanel, "Report");
        cardsPanel.add(settingsPanel, "Settings");

        contentBg.add(topBar, BorderLayout.NORTH);
        contentBg.add(cardsPanel, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(sidebar, BorderLayout.WEST);
        add(contentBg, BorderLayout.CENTER);

        navigateTo("Dashboard");
    }

    public void navigateTo(String key) {
        if ("Logout".equals(key)) {
            LogoutConfirmDialog.showAndHandle(this);
            return;
        }
        sidebar.setActiveItem(key);
        cardLayout.show(cardsPanel, key);
        switch (key) {
            case "Dashboard" -> {
                topBar.setHeader(VectorIcons.create(VectorIcons.Kind.HOME, 22, AppTheme.PRIMARY_RED), "Dashboard");
                homePanel.refreshData();
            }
            case "My Profile" -> {
                topBar.setHeader(VectorIcons.create(VectorIcons.Kind.PROFILE, 22, AppTheme.PRIMARY_RED), "My Profile");
                profilePanel.refreshData();
            }
            case "Manage Donors" -> {
                topBar.setHeader(VectorIcons.create(VectorIcons.Kind.DONORS, 22, AppTheme.PRIMARY_RED), "Manage Donors");
                manageDonorsPanel.refreshData();
            }
            case "Manage Seekers" -> {
                topBar.setHeader(VectorIcons.create(VectorIcons.Kind.SEARCH, 22, AppTheme.PRIMARY_RED), "Manage Seekers");
                manageSeekersPanel.refreshData();
            }
            case "Bloodstock" -> {
                topBar.setHeader(VectorIcons.create(VectorIcons.Kind.STOCK, 22, AppTheme.PRIMARY_RED), "Blood Stock");
                bloodStockPanel.refreshData();
            }
            case "Donation Camps" -> {
                topBar.setHeader(VectorIcons.create(VectorIcons.Kind.CAMP, 22, AppTheme.PRIMARY_RED), "Donation Camps");
                donationCampsPanel.refreshData();
            }
            case "Notifications" -> {
                topBar.setHeader(VectorIcons.create(VectorIcons.Kind.BELL, 22, AppTheme.PRIMARY_RED), "Notifications");
                notificationsPanel.refreshData();
            }
            case "Report" -> {
                topBar.setHeader(VectorIcons.create(VectorIcons.Kind.REPORT, 22, AppTheme.PRIMARY_RED), "Report");
                reportsPanel.refreshData();
            }
            case "Settings" -> topBar.setHeader(VectorIcons.create(VectorIcons.Kind.SETTINGS, 22, AppTheme.PRIMARY_RED), "Settings");
        }
    }
}
