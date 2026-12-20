package com.blooddonor.ui.seeker;

import com.blooddonor.model.User;
import com.blooddonor.service.SessionManager;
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
 * Main Blood Seeker Dashboard frame matching Reference Image 2.
 */
public class SeekerDashboardFrame extends JFrame {

    private final SidebarPanel sidebar;
    private final TopHeaderBar topBar;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardsPanel = new JPanel(cardLayout);

    private final SeekerHomePanel homePanel;
    private final SeekerProfilePanel profilePanel;
    private final FindDonorsPanel findDonorsPanel;
    private final SeekerRequestBloodPanel requestBloodPanel;
    private final MyBloodRequestsPanel myRequestsPanel;
    private final AnnouncementsPanel announcementsPanel;
    private final UpcomingCampsPanel upcomingCampsPanel;
    private final SettingsPanel settingsPanel;

    public SeekerDashboardFrame(User user) {
        setTitle("Smart Blood Donor Finder \u2014 Blood Seeker Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 760);
        setMinimumSize(new Dimension(1050, 680));
        setLocationRelativeTo(null);

        List<SidebarPanel.NavItem> navItems = Arrays.asList(
                new SidebarPanel.NavItem("Dashboard", "Dashboard", VectorIcons.Kind.HOME),
                new SidebarPanel.NavItem("My Profile", "My Profile", VectorIcons.Kind.PROFILE),
                new SidebarPanel.NavItem("Find Blood Donors", "Find Blood Donors", VectorIcons.Kind.SEARCH),
                new SidebarPanel.NavItem("Request Blood", "Request Blood", VectorIcons.Kind.BLOOD_DROP),
                new SidebarPanel.NavItem("My Blood Requests", "My Blood Requests", VectorIcons.Kind.CLOCK),
                new SidebarPanel.NavItem("Announcements", "Announcements", VectorIcons.Kind.ANNOUNCEMENT),
                new SidebarPanel.NavItem("Upcoming Camps", "Upcoming Camps", VectorIcons.Kind.CAMP),
                new SidebarPanel.NavItem("Settings", "Settings", VectorIcons.Kind.SETTINGS)
        );

        sidebar = new SidebarPanel(navItems, user, this::navigateTo, () -> LogoutConfirmDialog.showAndHandle(this));

        PinkWaveHeaderPanel contentBg = new PinkWaveHeaderPanel(new BorderLayout());
        topBar = new TopHeaderBar(VectorIcons.create(VectorIcons.Kind.HOME, 22, AppTheme.PRIMARY_RED), "Dashboard");

        homePanel = new SeekerHomePanel(this::navigateTo);
        profilePanel = new SeekerProfilePanel(() -> sidebar.updateUser(SessionManager.getCurrentUser()));
        findDonorsPanel = new FindDonorsPanel();
        requestBloodPanel = new SeekerRequestBloodPanel(() -> navigateTo("My Blood Requests"));
        myRequestsPanel = new MyBloodRequestsPanel();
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
        cardsPanel.add(requestBloodPanel, "Request Blood");
        cardsPanel.add(myRequestsPanel, "My Blood Requests");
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
            case "Request Blood" -> {
                topBar.setHeader(VectorIcons.create(VectorIcons.Kind.BLOOD_DROP, 22, AppTheme.PRIMARY_RED), "Request Blood");
                requestBloodPanel.refreshData();
            }
            case "My Blood Requests" -> {
                topBar.setHeader(VectorIcons.create(VectorIcons.Kind.CLOCK, 22, AppTheme.PRIMARY_RED), "My Blood Requests");
                myRequestsPanel.refreshData();
            }
            case "Announcements" -> {
                topBar.setHeader(VectorIcons.create(VectorIcons.Kind.ANNOUNCEMENT, 22, AppTheme.PRIMARY_RED), "Announcements");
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
