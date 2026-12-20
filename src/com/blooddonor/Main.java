package com.blooddonor;

import com.blooddonor.ui.auth.WelcomeFrame;
import com.blooddonor.ui.theme.AppTheme;
import com.blooddonor.util.AssetManager;
import javax.swing.SwingUtilities;

/**
 * Application entry point for Smart Blood Donor Finder.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        AppTheme.installLookAndFeel();
        // Pre-generate cartoon avatar PNGs so they are available on the first paint
        // (runs quickly on background thread to not delay the splash)
        Thread avatarInit = new Thread(() -> {
            AssetManager.getAvatar(null, "Female");
            AssetManager.getAvatar(null, "Male");
        }, "avatar-init");
        avatarInit.setDaemon(true);
        avatarInit.start();
        SwingUtilities.invokeLater(() -> new WelcomeFrame().setVisible(true));
    }
}


