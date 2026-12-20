package com.blooddonor.ui.donor;

import com.blooddonor.model.User;
import com.blooddonor.ui.auth.LoginFrame;
import com.blooddonor.ui.components.PinkWaveHeaderPanel;
import com.blooddonor.ui.components.SidebarPanel;
import com.blooddonor.ui.components.TopHeaderBar;
import com.blooddonor.ui.components.VectorIcons;
import com.blooddonor.ui.shared.AnnouncementsPanel;
import com.blooddonor.ui.shared.FindDonorsPanel;
import com.blooddonor.ui.shared.LogoutConfirmDialog;
import com.blooddonor.ui.shared.SettingsPanel;
import com.blooddonor.ui.shared.UpcomingCampsPanel;
import com.blooddonor.ui.theme.AppTheme;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.Arrays;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Main Blood Donor Dashboard frame matching Reference Image 1.
 */
public class DonorDashboardFrame extends JFrame {

    private final SidebarPanel sidebar;
    private final TopHeaderBar topBar;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardsPanel = new JPanel(cardLayout);

    private final DonorHomePanel homePanel;
    private final DonorProfilePanel profilePanel;
    private final FindDonorsPanel findDonorsPanel;
    private final DonorBloodRequestsPanel bloodRequestsPanel;
    private final AnnouncementsPanel announcementsPanel;
    private final UpcomingCampsPanel upcomingCampsPanel;
    private final SettingsPanel settingsPanel;

    public DonorDashboardFrame(User user) {
        setTitle("Smart Blood Donor Finder \u2014 Donor Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 760);
        setMinimumSize(new Dimension(1050, 680));
        setLocationRelativeTo(null);

        List<SidebarPanel.NavItem> navItems = Arrays.asList(
                new SidebarPanel.NavItem("Dashboard", "Dashboard", VectorIcons.Kind.HOME),
                new SidebarPanel.NavItem("My Profile", "My Profile", VectorIcons.Kind.PROFILE),
                new SidebarPanel.NavItem("Find Blood Donors", "Find Blood Donors", VectorIcons.Kind.SEARCH),
                new SidebarPanel.NavItem("Blood Requests", "Blood Requests", VectorIcons.Kind.BLOOD_DROP),
                new SidebarPanel.NavItem("Announcements", "Announcements", VectorIcons.Kind.ANNOUNCEMENT),
                new SidebarPanel.NavItem("Upcoming Camps", "Upcoming Camps", VectorIcons.Kind.CAMP),
                new SidebarPanel.NavItem("Settings", "Settings", VectorIcons.Kind.SETTINGS)
        );

        sidebar = new SidebarPanel(navItems, user, this::navigateTo, () -> LogoutConfirmDialog.showAndHandle(this));

        PinkWaveHeaderPanel contentBg = new PinkWaveHeaderPanel(new BorderLayout());
        topBar = new TopHeaderBar(VectorIcons.create(VectorIcons.Kind.HOME, 22, AppTheme.PRIMARY_RED), "Dashboard");

        homePanel = new DonorHomePanel(this::navigateTo);
        profilePanel = new DonorProfilePanel(() -> sidebar.updateUser(com.blooddonor.service.SessionManager.getCurrentUser()));
        findDonorsPanel = new FindDonorsPanel();
        bloodRequestsPanel = new DonorBloodRequestsPanel();
        announcementsPanel = new AnnouncementsPanel(() -> navigateTo("Upcoming Camps"));
        upcomingCampsPanel = new UpcomingCampsPanel();
        settingsPanel = new SettingsPanel(false, () -> LogoutConfirmDialog.showAndHandle(this), () -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        cardsPanel.setOpaque(false);
        cardsPanel.add(homePanel, "Dashboard");
        cardsPanel.add(profilePanel, "My Profile");
        cardsPanel.add(findDonorsPanel, "Find Blood Donors");
        cardsPanel.add(bloodRequestsPanel, "Blood Requests");
        cardsPanel.add(announcementsPanel, "Announcements");
        cardsPanel.add(upcomingCampsPanel, "Upcoming Camps");
        cardsPanel.add(settingsPanel, "Settings");

        contentBg.add(topBar, BorderLayout.NORTH);
        contentBg.add(cardsPanel, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(sidebar, BorderLayout.WEST);
        add(contentBg, BorderLayout.CENTER);

        navigateTo("Dashboard");
    }

    public void navigateTo(String key) {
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
            case "Find Blood Donors" -> {
                topBar.setHeader(VectorIcons.create(VectorIcons.Kind.SEARCH, 22, AppTheme.PRIMARY_RED), "Find Blood Donors");
                findDonorsPanel.refreshData();
            }
            case "Blood Requests" -> {
                topBar.setHeader(VectorIcons.create(VectorIcons.Kind.BLOOD_DROP, 22, AppTheme.PRIMARY_RED), "Blood Requests");
                bloodRequestsPanel.refreshData();
            }
            case "Announcements" -> {
                topBar.setHeader(VectorIcons.create(VectorIcons.Kind.ANNOUNCEMENT, 22, AppTheme.PRIMARY_RED), "Important Announcements");
                announcementsPanel.refreshData();
            }
            case "Upcoming Camps" -> {
                topBar.setHeader(VectorIcons.create(VectorIcons.Kind.CAMP, 22, AppTheme.PRIMARY_RED), "Upcoming Donation Camps");
                upcomingCampsPanel.refreshData();
            }
            case "Settings" -> topBar.setHeader(VectorIcons.create(VectorIcons.Kind.SETTINGS, 22, AppTheme.PRIMARY_RED), "Settings");
        }
    }
}
