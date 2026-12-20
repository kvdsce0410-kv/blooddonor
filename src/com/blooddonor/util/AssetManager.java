package com.blooddonor.util;

import com.blooddonor.ui.theme.AppTheme;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Loads, caches, and scales image assets. Renders cartoon-style profile avatars
 * and crisp high-quality vector illustrations using Java2D.
 */
public final class AssetManager {

    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    private AssetManager() {
    }

    // ─── Illustration getters ────────────────────────────────────────────────

    public static BufferedImage getBloodDrop(int w, int h) {
        BufferedImage raw = loadTransparent("illustrations/blood_drop_raw.jpg");
        if (raw != null) {
            return scaleImageHQ(raw, w, h);
        }
        return drawGlossyBloodDrop(w, h);
    }

    public static BufferedImage getBloodBagAndHeart(int w, int h) {
        BufferedImage raw = loadTransparent("illustrations/blood_bag_heart_raw.jpg");
        if (raw != null) {
            return scaleImageHQ(raw, w, h);
        }
        return drawGlossyBloodDrop(w, h);
    }

    public static BufferedImage getCampTent3D(int w, int h) {
        BufferedImage raw = loadTransparent("illustrations/camp_tent_raw.jpg");
        if (raw != null) {
            return scaleImageHQ(raw, w, h);
        }
        return drawGlossyBloodDrop(w, h);
    }

    public static BufferedImage getCampPhoto(String customPath, int w, int h) {
        BufferedImage raw = null;
        if (customPath != null && !customPath.isBlank()) {
            File f = new File(customPath);
            if (f.exists()) {
                raw = loadImageFile(f.getAbsolutePath());
            } else {
                raw = loadAsset("illustrations/" + customPath);
            }
        }
        if (raw == null) {
            raw = loadAsset("illustrations/camp_photo.jpg");
        }
        if (raw == null) {
            return drawGlossyBloodDrop(w, h);
        }
        return coverCropAndRound(raw, w, h, 16);
    }

    // ─── Avatar getter ───────────────────────────────────────────────────────

    /**
     * Returns the avatar image for a user. Priority:
     *   1. Custom uploaded image (absolute file path stored in DB)
     *   2. Gender-matched cartoon avatar PNG from resources/assets/avatars/
     *   3. Programmatically drawn fallback cartoon avatar
     */
    public static Image getAvatar(String customPath, String gender) {
        // 1. Custom uploaded image
        if (customPath != null && !customPath.isBlank()) {
            File f = new File(customPath);
            if (f.exists()) {
                BufferedImage img = loadImageFile(f.getAbsolutePath());
                if (img != null) {
                    return img;
                }
            }
        }

        // 2. Gender-matched cartoon PNG
        boolean isMale = "Male".equalsIgnoreCase(gender);
        String assetName = isMale ? "avatars/avatar_male.png" : "avatars/avatar_female.png";
        String cacheKey = "avatar_png_" + assetName;

        if (CACHE.containsKey(cacheKey)) {
            return CACHE.get(cacheKey);
        }

        // Try to load from disk (resources or bin)
        BufferedImage fromDisk = loadAsset(assetName);
        if (fromDisk != null) {
            CACHE.put(cacheKey, fromDisk);
            return fromDisk;
        }

        // 3. Programmatic fallback – also save to disk for next run
        BufferedImage generated = isMale ? drawCartoonMaleAvatar(400) : drawCartoonFemaleAvatar(400);
        CACHE.put(cacheKey, generated);
        saveAvatarToDisk(generated, isMale ? "avatar_male.png" : "avatar_female.png");
        return generated;
    }

    /** Saves a generated avatar PNG to both resources and bin folders. */
    private static void saveAvatarToDisk(BufferedImage img, String filename) {
        String[] dirs = {"resources/assets/avatars/", "bin/assets/avatars/"};
        for (String dir : dirs) {
            File folder = new File(dir);
            if (!folder.exists()) {
                folder.mkdirs();
            }
            File out = new File(folder, filename);
            try {
                ImageIO.write(img, "PNG", out);
            } catch (IOException ignored) {
            }
        }
    }

    // ─── Cartoon Female Avatar ───────────────────────────────────────────────

    /**
     * Draws a beautiful cartoon-style female face avatar.
     * Warm skin tone, flowing dark hair with reddish highlights, warm brown eyes,
     * subtle blush, friendly smile, clean white background.
     */
    private static BufferedImage drawCartoonFemaleAvatar(int size) {
        String key = "cartoon_female_" + size;
        if (CACHE.containsKey(key)) return CACHE.get(key);

        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        applyQualityHints(g);
        double s = size;

        // ── Background gradient (soft lavender-pink) ──
        g.setPaint(new GradientPaint(0, 0, new Color(0xFF, 0xED, 0xF5), 0, size, new Color(0xFF, 0xD6, 0xE9)));
        g.fillOval(0, 0, size, size);

        // ── Shoulder / torso (dusty rose blouse) ──
        g.setPaint(new GradientPaint(0, (float)(s*0.72), new Color(0xE8, 0x85, 0xAA), 0, size, new Color(0xC8, 0x5A, 0x82)));
        g.fill(new Arc2D.Double(s*0.08, s*0.68, s*0.84, s*0.70, 0, 180, Arc2D.PIE));

        // ── Collar highlight ──
        g.setColor(new Color(0xFF, 0xFF, 0xFF, 180));
        g.fill(new Arc2D.Double(s*0.34, s*0.70, s*0.32, s*0.22, 0, 180, Arc2D.OPEN));

        // ── Neck ──
        g.setPaint(new GradientPaint((float)(s*0.44), (float)(s*0.56), new Color(0xF4, 0xC5, 0xA8), (float)(s*0.56), (float)(s*0.72), new Color(0xE8, 0xAA, 0x88)));
        g.fill(new RoundRectangle2D.Double(s*0.42, s*0.57, s*0.16, s*0.17, s*0.06, s*0.06));

        // ── Long flowing hair – back layer ──
        Color hairDark = new Color(0x2C, 0x1A, 0x0E);
        Color hairMid  = new Color(0x4A, 0x2C, 0x14);
        g.setPaint(new GradientPaint((float)(s*0.15), (float)(s*0.18), hairMid, (float)(s*0.85), (float)(s*0.92), hairDark));
        // Left flowing side
        GeneralPath leftHair = new GeneralPath();
        leftHair.moveTo(s*0.17, s*0.42);
        leftHair.curveTo(s*0.08, s*0.55, s*0.10, s*0.72, s*0.14, s*0.86);
        leftHair.curveTo(s*0.18, s*0.90, s*0.22, s*0.88, s*0.26, s*0.84);
        leftHair.curveTo(s*0.22, s*0.70, s*0.20, s*0.56, s*0.24, s*0.42);
        leftHair.closePath();
        g.fill(leftHair);
        // Right flowing side
        GeneralPath rightHair = new GeneralPath();
        rightHair.moveTo(s*0.83, s*0.42);
        rightHair.curveTo(s*0.92, s*0.55, s*0.90, s*0.72, s*0.86, s*0.86);
        rightHair.curveTo(s*0.82, s*0.90, s*0.78, s*0.88, s*0.74, s*0.84);
        rightHair.curveTo(s*0.78, s*0.70, s*0.80, s*0.56, s*0.76, s*0.42);
        rightHair.closePath();
        g.fill(rightHair);

        // ── Face / head ──
        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(s*0.50, s*0.42),
                (float)(s*0.30),
                new float[]{0f, 0.6f, 1f},
                new Color[]{new Color(0xFC, 0xDC, 0xC2), new Color(0xF4, 0xBE, 0x9A), new Color(0xE8, 0xA0, 0x78)}));
        g.fill(new Ellipse2D.Double(s*0.22, s*0.15, s*0.56, s*0.60));

        // ── Top hair / crown ──
        g.setPaint(new GradientPaint((float)(s*0.25), (float)(s*0.10), hairMid, (float)(s*0.75), (float)(s*0.30), hairDark));
        GeneralPath topHair = new GeneralPath();
        topHair.moveTo(s*0.22, s*0.42);
        topHair.curveTo(s*0.18, s*0.26, s*0.22, s*0.10, s*0.38, s*0.08);
        topHair.curveTo(s*0.46, s*0.06, s*0.54, s*0.06, s*0.62, s*0.08);
        topHair.curveTo(s*0.78, s*0.10, s*0.82, s*0.26, s*0.78, s*0.42);
        topHair.curveTo(s*0.70, s*0.32, s*0.56, s*0.28, s*0.50, s*0.28);
        topHair.curveTo(s*0.44, s*0.28, s*0.30, s*0.32, s*0.22, s*0.42);
        topHair.closePath();
        g.fill(topHair);

        // Hair sheen highlight
        g.setColor(new Color(0xC0, 0x72, 0x38, 60));
        g.setStroke(new BasicStroke(3f));
        g.draw(new Arc2D.Double(s*0.30, s*0.09, s*0.26, s*0.20, 10, 150, Arc2D.OPEN));

        // ── Ears ──
        g.setPaint(new GradientPaint((float)(s*0.19), (float)(s*0.37), new Color(0xF0, 0xB8, 0x94), (float)(s*0.24), (float)(s*0.46), new Color(0xE0, 0xA0, 0x7A)));
        g.fill(new Ellipse2D.Double(s*0.19, s*0.37, s*0.07, s*0.10));
        g.fill(new Ellipse2D.Double(s*0.74, s*0.37, s*0.07, s*0.10));
        // Small earring dot
        g.setColor(new Color(0xFF, 0xD7, 0x00));
        g.fill(new Ellipse2D.Double(s*0.21, s*0.44, s*0.025, s*0.025));
        g.fill(new Ellipse2D.Double(s*0.765, s*0.44, s*0.025, s*0.025));

        // ── Eyebrows ──
        g.setColor(new Color(0x3A, 0x22, 0x10));
        g.setStroke(new BasicStroke((float)(s*0.022), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(s*0.31, s*0.33, s*0.14, s*0.06, 15, 150, Arc2D.OPEN));
        g.draw(new Arc2D.Double(s*0.55, s*0.33, s*0.14, s*0.06, 15, 150, Arc2D.OPEN));

        // ── Eyes – whites ──
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(s*0.31, s*0.38, s*0.16, s*0.11));
        g.fill(new Ellipse2D.Double(s*0.53, s*0.38, s*0.16, s*0.11));

        // ── Irises (warm brown) ──
        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(s*0.395, s*0.435), (float)(s*0.052),
                new float[]{0f, 0.5f, 1f},
                new Color[]{new Color(0x6B, 0x3A, 0x1F), new Color(0x4A, 0x28, 0x10), new Color(0x1A, 0x0C, 0x04)}));
        g.fill(new Ellipse2D.Double(s*0.345, s*0.385, s*0.10, s*0.10));
        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(s*0.615, s*0.435), (float)(s*0.052),
                new float[]{0f, 0.5f, 1f},
                new Color[]{new Color(0x6B, 0x3A, 0x1F), new Color(0x4A, 0x28, 0x10), new Color(0x1A, 0x0C, 0x04)}));
        g.fill(new Ellipse2D.Double(s*0.555, s*0.385, s*0.10, s*0.10));

        // ── Pupils ──
        g.setColor(new Color(0x0A, 0x05, 0x02));
        g.fill(new Ellipse2D.Double(s*0.364, s*0.398, s*0.072, s*0.072));
        g.fill(new Ellipse2D.Double(s*0.564, s*0.398, s*0.072, s*0.072));

        // ── Eye shine ──
        g.setColor(new Color(255, 255, 255, 220));
        g.fill(new Ellipse2D.Double(s*0.372, s*0.401, s*0.026, s*0.026));
        g.fill(new Ellipse2D.Double(s*0.572, s*0.401, s*0.026, s*0.026));
        g.fill(new Ellipse2D.Double(s*0.390, s*0.418, s*0.016, s*0.016));
        g.fill(new Ellipse2D.Double(s*0.590, s*0.418, s*0.016, s*0.016));

        // ── Upper eyelashes ──
        g.setColor(new Color(0x2A, 0x14, 0x08));
        g.setStroke(new BasicStroke((float)(s*0.016), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(s*0.316, s*0.374, s*0.148, s*0.090, 15, 150, Arc2D.OPEN));
        g.draw(new Arc2D.Double(s*0.536, s*0.374, s*0.148, s*0.090, 15, 150, Arc2D.OPEN));

        // ── Nose (subtle) ──
        g.setColor(new Color(0xC8, 0x82, 0x62, 160));
        g.setStroke(new BasicStroke((float)(s*0.018), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        GeneralPath nose = new GeneralPath();
        nose.moveTo(s*0.47, s*0.48);
        nose.curveTo(s*0.46, s*0.52, s*0.44, s*0.54, s*0.46, s*0.55);
        nose.curveTo(s*0.48, s*0.56, s*0.52, s*0.56, s*0.54, s*0.55);
        nose.curveTo(s*0.56, s*0.54, s*0.54, s*0.52, s*0.53, s*0.48);
        g.draw(nose);

        // ── Blush cheeks ──
        applyBlush(g, (float)(s*0.28), (float)(s*0.49), (float)(s*0.09), (float)(s*0.05));
        applyBlush(g, (float)(s*0.72), (float)(s*0.49), (float)(s*0.09), (float)(s*0.05));

        // ── Smile ──
        g.setColor(new Color(0xC0, 0x52, 0x62));
        g.setStroke(new BasicStroke((float)(s*0.022), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(s*0.38, s*0.56, s*0.24, s*0.10, 200, 140, Arc2D.OPEN));

        // Lip highlights
        g.setPaint(new GradientPaint((float)(s*0.39), (float)(s*0.57), new Color(0xE8, 0x70, 0x82), (float)(s*0.61), (float)(s*0.63), new Color(0xB0, 0x38, 0x50)));
        g.setStroke(new BasicStroke((float)(s*0.028), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(s*0.38, s*0.56, s*0.24, s*0.11, 200, 140, Arc2D.OPEN));

        g.dispose();
        CACHE.put(key, img);
        return img;
    }

    // ─── Cartoon Male Avatar ─────────────────────────────────────────────────

    /**
     * Draws a smart cartoon-style male face avatar.
     * Medium skin tone, neat short dark hair with side part, blue eyes,
     * light stubble, friendly confident smile, blue-grey professional shirt.
     */
    private static BufferedImage drawCartoonMaleAvatar(int size) {
        String key = "cartoon_male_" + size;
        if (CACHE.containsKey(key)) return CACHE.get(key);

        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        applyQualityHints(g);
        double s = size;

        // ── Background (light blue-grey gradient) ──
        g.setPaint(new GradientPaint(0, 0, new Color(0xE8, 0xF2, 0xFF), 0, size, new Color(0xD0, 0xE4, 0xF8)));
        g.fillOval(0, 0, size, size);

        // ── Shirt / shoulders (professional navy-blue) ──
        g.setPaint(new GradientPaint(0, (float)(s*0.72), new Color(0x2C, 0x4A, 0x7A), 0, size, new Color(0x1A, 0x2E, 0x52)));
        g.fill(new Arc2D.Double(s*0.08, s*0.67, s*0.84, s*0.70, 0, 180, Arc2D.PIE));

        // ── Shirt collar (white) ──
        g.setColor(Color.WHITE);
        GeneralPath collar = new GeneralPath();
        collar.moveTo(s*0.36, s*0.68);
        collar.lineTo(s*0.50, s*0.84);
        collar.lineTo(s*0.64, s*0.68);
        collar.lineTo(s*0.56, s*0.72);
        collar.lineTo(s*0.50, s*0.78);
        collar.lineTo(s*0.44, s*0.72);
        collar.closePath();
        g.fill(collar);

        // ── Tie (deep red) ──
        g.setPaint(new GradientPaint((float)(s*0.47), (float)(s*0.72), AppTheme.PRIMARY_RED, (float)(s*0.53), (float)(s*0.86), AppTheme.DARK_RED));
        GeneralPath tie = new GeneralPath();
        tie.moveTo(s*0.47, s*0.72);
        tie.lineTo(s*0.44, s*0.78);
        tie.lineTo(s*0.50, s*0.86);
        tie.lineTo(s*0.56, s*0.78);
        tie.lineTo(s*0.53, s*0.72);
        tie.closePath();
        g.fill(tie);

        // ── Neck ──
        g.setPaint(new GradientPaint((float)(s*0.43), (float)(s*0.56), new Color(0xE8, 0xBE, 0x9C), (float)(s*0.57), (float)(s*0.72), new Color(0xD8, 0xA4, 0x80)));
        g.fill(new RoundRectangle2D.Double(s*0.42, s*0.57, s*0.16, s*0.16, s*0.06, s*0.06));

        // ── Ears ──
        g.setPaint(new GradientPaint((float)(s*0.19), (float)(s*0.38), new Color(0xE8, 0xBE, 0x9C), (float)(s*0.24), (float)(s*0.46), new Color(0xD4, 0xA0, 0x7A)));
        g.fill(new Ellipse2D.Double(s*0.19, s*0.37, s*0.075, s*0.11));
        g.fill(new Ellipse2D.Double(s*0.735, s*0.37, s*0.075, s*0.11));
        // Ear canal hint
        g.setColor(new Color(0xC0, 0x85, 0x60, 120));
        g.fill(new Ellipse2D.Double(s*0.207, s*0.40, s*0.038, s*0.056));
        g.fill(new Ellipse2D.Double(s*0.753, s*0.40, s*0.038, s*0.056));

        // ── Face ──
        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(s*0.50, s*0.43),
                (float)(s*0.32),
                new float[]{0f, 0.55f, 1f},
                new Color[]{new Color(0xF4, 0xC8, 0xA4), new Color(0xE8, 0xB0, 0x88), new Color(0xD8, 0x96, 0x6C)}));
        g.fill(new Ellipse2D.Double(s*0.21, s*0.14, s*0.58, s*0.62));

        // ── Hair – back/sides ──
        Color hairColor = new Color(0x1C, 0x14, 0x0A);
        Color hairHighlight = new Color(0x4A, 0x34, 0x1C);
        g.setColor(hairColor);
        g.fill(new Arc2D.Double(s*0.21, s*0.14, s*0.58, s*0.42, 0, 180, Arc2D.PIE));

        // ── Hair – top with side part ──
        g.setPaint(new GradientPaint((float)(s*0.22), (float)(s*0.12), hairHighlight, (float)(s*0.78), (float)(s*0.28), hairColor));
        GeneralPath topHair = new GeneralPath();
        topHair.moveTo(s*0.21, s*0.40);
        topHair.curveTo(s*0.18, s*0.24, s*0.22, s*0.10, s*0.38, s*0.08);
        topHair.curveTo(s*0.46, s*0.06, s*0.54, s*0.06, s*0.62, s*0.08);
        topHair.curveTo(s*0.78, s*0.10, s*0.82, s*0.24, s*0.79, s*0.40);
        topHair.curveTo(s*0.72, s*0.30, s*0.60, s*0.26, s*0.50, s*0.26);
        topHair.curveTo(s*0.42, s*0.26, s*0.34, s*0.26, s*0.21, s*0.40);
        topHair.closePath();
        g.fill(topHair);

        // Side-part parting line
        g.setColor(new Color(0x0A, 0x08, 0x04, 160));
        g.setStroke(new BasicStroke((float)(s*0.012)));
        g.draw(new Arc2D.Double(s*0.34, s*0.08, s*0.08, s*0.22, 70, 90, Arc2D.OPEN));

        // Hair sheen
        g.setColor(new Color(0xFF, 0xE0, 0x80, 40));
        g.setStroke(new BasicStroke((float)(s*0.018)));
        g.draw(new Arc2D.Double(s*0.28, s*0.08, s*0.22, s*0.18, 20, 130, Arc2D.OPEN));

        // ── Eyebrows (thicker, masculine) ──
        g.setColor(new Color(0x28, 0x1A, 0x0C));
        g.setStroke(new BasicStroke((float)(s*0.028), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(s*0.30, s*0.33, s*0.16, s*0.065, 15, 155, Arc2D.OPEN));
        g.draw(new Arc2D.Double(s*0.54, s*0.33, s*0.16, s*0.065, 15, 155, Arc2D.OPEN));

        // ── Eye whites ──
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(s*0.30, s*0.39, s*0.17, s*0.11));
        g.fill(new Ellipse2D.Double(s*0.53, s*0.39, s*0.17, s*0.11));

        // ── Irises (steel blue) ──
        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(s*0.392, s*0.44), (float)(s*0.052),
                new float[]{0f, 0.5f, 1f},
                new Color[]{new Color(0x52, 0x8A, 0xC8), new Color(0x28, 0x60, 0xA8), new Color(0x0C, 0x3C, 0x78)}));
        g.fill(new Ellipse2D.Double(s*0.343, s*0.390, s*0.10, s*0.10));
        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(s*0.612, s*0.44), (float)(s*0.052),
                new float[]{0f, 0.5f, 1f},
                new Color[]{new Color(0x52, 0x8A, 0xC8), new Color(0x28, 0x60, 0xA8), new Color(0x0C, 0x3C, 0x78)}));
        g.fill(new Ellipse2D.Double(s*0.557, s*0.390, s*0.10, s*0.10));

        // ── Pupils ──
        g.setColor(new Color(0x08, 0x08, 0x0C));
        g.fill(new Ellipse2D.Double(s*0.362, s*0.402, s*0.064, s*0.064));
        g.fill(new Ellipse2D.Double(s*0.577, s*0.402, s*0.064, s*0.064));

        // ── Eye shine ──
        g.setColor(new Color(255, 255, 255, 230));
        g.fill(new Ellipse2D.Double(s*0.368, s*0.405, s*0.024, s*0.024));
        g.fill(new Ellipse2D.Double(s*0.583, s*0.405, s*0.024, s*0.024));

        // ── Eyelids ──
        g.setColor(new Color(0x1C, 0x10, 0x06));
        g.setStroke(new BasicStroke((float)(s*0.016), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(s*0.306, s*0.378, s*0.158, s*0.092, 15, 150, Arc2D.OPEN));
        g.draw(new Arc2D.Double(s*0.526, s*0.378, s*0.158, s*0.092, 15, 150, Arc2D.OPEN));

        // ── Nose ──
        g.setColor(new Color(0xC0, 0x82, 0x58, 180));
        g.setStroke(new BasicStroke((float)(s*0.020), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        GeneralPath nose = new GeneralPath();
        nose.moveTo(s*0.48, s*0.48);
        nose.curveTo(s*0.47, s*0.52, s*0.44, s*0.54, s*0.46, s*0.555);
        nose.curveTo(s*0.48, s*0.565, s*0.52, s*0.565, s*0.54, s*0.555);
        nose.curveTo(s*0.56, s*0.54, s*0.53, s*0.52, s*0.52, s*0.48);
        g.draw(nose);

        // ── Light stubble hint ──
        g.setColor(new Color(0x50, 0x38, 0x22, 50));
        g.fill(new Ellipse2D.Double(s*0.28, s*0.57, s*0.44, s*0.14));

        // ── Confident smile ──
        g.setColor(new Color(0xA8, 0x52, 0x40));
        g.setStroke(new BasicStroke((float)(s*0.024), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(s*0.37, s*0.56, s*0.26, s*0.11, 200, 140, Arc2D.OPEN));

        // Mouth line
        g.setColor(new Color(0xC0, 0x60, 0x48, 200));
        g.setStroke(new BasicStroke((float)(s*0.030), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(s*0.37, s*0.56, s*0.26, s*0.115, 200, 140, Arc2D.OPEN));

        // Teeth hint
        g.setColor(new Color(0xFF, 0xFF, 0xFE, 200));
        g.fill(new RoundRectangle2D.Double(s*0.42, s*0.593, s*0.16, s*0.028, s*0.014, s*0.014));

        g.dispose();
        CACHE.put(key, img);
        return img;
    }

    // ─── Helper: apply blush ─────────────────────────────────────────────────

    private static void applyBlush(Graphics2D g, float cx, float cy, float rw, float rh) {
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.28f));
        g.setPaint(new RadialGradientPaint(
                new Point2D.Double(cx, cy), Math.max(rw, rh),
                new float[]{0f, 1f},
                new Color[]{new Color(0xF0, 0x60, 0x80), new Color(0xF0, 0x60, 0x80, 0)}));
        g.fill(new Ellipse2D.Double(cx - rw, cy - rh, rw * 2, rh * 2));
        g.setComposite(AlphaComposite.SrcOver);
    }

    // ─── Other 3D icons ──────────────────────────────────────────────────────

    public static BufferedImage getHeart3D(int size) {
        String key = "heart_" + size;
        if (CACHE.containsKey(key)) return CACHE.get(key);
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        applyQualityHints(g2);
        double s = size;

        GeneralPath heart = new GeneralPath();
        heart.moveTo(s * 0.50, s * 0.86);
        heart.curveTo(s * 0.10, s * 0.58, s * 0.08, s * 0.22, s * 0.32, s * 0.18);
        heart.curveTo(s * 0.44, s * 0.16, s * 0.50, s * 0.29, s * 0.50, s * 0.29);
        heart.curveTo(s * 0.50, s * 0.29, s * 0.56, s * 0.16, s * 0.68, s * 0.18);
        heart.curveTo(s * 0.92, s * 0.22, s * 0.90, s * 0.58, s * 0.50, s * 0.86);
        heart.closePath();

        g2.setPaint(new RadialGradientPaint(
                new Point2D.Double(s * 0.36, s * 0.32), (float) (s * 0.65),
                new float[]{0f, 0.45f, 1f},
                new Color[]{new Color(0xFF, 0x64, 0x72), AppTheme.PRIMARY_RED, AppTheme.DARK_RED}));
        g2.fill(heart);
        g2.setColor(new Color(255, 255, 255, 130));
        g2.fill(new Ellipse2D.Double(s * 0.22, s * 0.25, s * 0.14, s * 0.08));
        g2.dispose();
        CACHE.put(key, img);
        return img;
    }

    public static BufferedImage getNotificationBell3D(int size, int badgeCount) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        applyQualityHints(g2);
        double s = size;

        g2.setColor(new Color(190, 60, 75, 30));
        g2.fill(new Ellipse2D.Double(s * 0.20, s * 0.84, s * 0.60, s * 0.10));
        g2.setPaint(new GradientPaint(0, (float) (s * 0.72), AppTheme.DARK_RED, 0, (float) (s * 0.88), new Color(0x7A, 0x00, 0x0E)));
        g2.fill(new Ellipse2D.Double(s * 0.41, s * 0.70, s * 0.18, s * 0.18));
        g2.setColor(AppTheme.DARK_RED);
        g2.setStroke(new BasicStroke((float) (s * 0.05)));
        g2.draw(new Ellipse2D.Double(s * 0.44, s * 0.11, s * 0.12, s * 0.12));

        GeneralPath bell = new GeneralPath();
        bell.moveTo(s * 0.18, s * 0.72);
        bell.curveTo(s * 0.24, s * 0.58, s * 0.25, s * 0.22, s * 0.50, s * 0.20);
        bell.curveTo(s * 0.75, s * 0.22, s * 0.76, s * 0.58, s * 0.82, s * 0.72);
        bell.closePath();
        g2.setPaint(new GradientPaint((float) (s * 0.20), (float) (s * 0.20), new Color(0xFF, 0x4E, 0x5C),
                (float) (s * 0.80), (float) (s * 0.74), AppTheme.DARK_RED));
        g2.fill(bell);
        g2.setPaint(new GradientPaint(0, (float) (s * 0.68), new Color(0xFF, 0x5D, 0x6B), 0, (float) (s * 0.78), AppTheme.DARK_RED));
        g2.fill(new RoundRectangle2D.Double(s * 0.14, s * 0.68, s * 0.72, s * 0.10, s * 0.10, s * 0.10));
        g2.setColor(new Color(255, 255, 255, 110));
        g2.fill(new Ellipse2D.Double(s * 0.33, s * 0.29, s * 0.10, s * 0.26));

        if (badgeCount > 0) {
            double bx = s * 0.62, by = s * 0.12, bs = s * 0.26;
            g2.setColor(Color.WHITE);
            g2.fill(new Ellipse2D.Double(bx - 2, by - 2, bs + 4, bs + 4));
            g2.setPaint(new GradientPaint((float) bx, (float) by, new Color(0xFF, 0x3D, 0x4D), (float) (bx + bs), (float) (by + bs), AppTheme.DARK_RED));
            g2.fill(new Ellipse2D.Double(bx, by, bs, bs));
            g2.setColor(Color.WHITE);
            g2.setFont(AppTheme.FONT_BODY_BOLD);
            String txt = badgeCount > 9 ? "9+" : String.valueOf(badgeCount);
            int sw = g2.getFontMetrics().stringWidth(txt);
            int sh = g2.getFontMetrics().getAscent();
            g2.drawString(txt, (float) (bx + (bs - sw) / 2), (float) (by + (bs + sh) / 2 - 2));
        }
        g2.dispose();
        return img;
    }

    public static BufferedImage getSettingsGear3D(int size) {
        String key = "gear_" + size;
        if (CACHE.containsKey(key)) return CACHE.get(key);
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        applyQualityHints(g2);
        double s = size;

        drawGearShape(g2, s * 0.73, s * 0.71, s * 0.17, 8, new Color(0xE2, 0xE5, 0xEC), new Color(0x9C, 0xA3, 0xAF));
        g2.setColor(AppTheme.LIGHT_PINK_BG);
        g2.fill(new Ellipse2D.Double(s * 0.66, s * 0.64, s * 0.14, s * 0.14));
        drawGearShape(g2, s * 0.45, s * 0.48, s * 0.34, 8, new Color(0xFF, 0x49, 0x5A), AppTheme.DARK_RED);
        g2.setColor(Color.WHITE);
        g2.fill(new Ellipse2D.Double(s * 0.27, s * 0.30, s * 0.36, s * 0.36));
        BufferedImage drop = drawGlossyBloodDrop((int) (s * 0.24), (int) (s * 0.24));
        g2.drawImage(drop, (int) (s * 0.33), (int) (s * 0.36), null);
        g2.dispose();
        CACHE.put(key, img);
        return img;
    }

    public static BufferedImage getExitDoor3D(int size) {
        String key = "exit_" + size;
        if (CACHE.containsKey(key)) return CACHE.get(key);
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        applyQualityHints(g2);
        double s = size;

        g2.setPaint(new GradientPaint((float) (s * 0.16), (float) (s * 0.12), new Color(0xFF, 0x4A, 0x5B),
                (float) (s * 0.64), (float) (s * 0.88), AppTheme.DARK_RED));
        g2.fill(new RoundRectangle2D.Double(s * 0.18, s * 0.12, s * 0.48, s * 0.76, s * 0.10, s * 0.10));
        g2.setPaint(new GradientPaint((float) (s * 0.24), (float) (s * 0.20), new Color(0xE5, 0x09, 0x20),
                (float) (s * 0.56), (float) (s * 0.80), new Color(0x9A, 0x00, 0x12)));
        g2.fill(new RoundRectangle2D.Double(s * 0.24, s * 0.18, s * 0.32, s * 0.64, s * 0.06, s * 0.06));
        g2.setColor(Color.WHITE);
        g2.fill(new Ellipse2D.Double(s * 0.46, s * 0.48, s * 0.06, s * 0.06));

        GeneralPath arrow = new GeneralPath();
        arrow.moveTo(s * 0.48, s * 0.44);
        arrow.lineTo(s * 0.72, s * 0.44);
        arrow.lineTo(s * 0.72, s * 0.34);
        arrow.lineTo(s * 0.90, s * 0.50);
        arrow.lineTo(s * 0.72, s * 0.66);
        arrow.lineTo(s * 0.72, s * 0.56);
        arrow.lineTo(s * 0.48, s * 0.56);
        arrow.closePath();
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(4f));
        g2.draw(arrow);
        g2.setPaint(new GradientPaint((float) (s * 0.48), (float) (s * 0.34), new Color(0xFF, 0x45, 0x57),
                (float) (s * 0.90), (float) (s * 0.66), AppTheme.DARK_RED));
        g2.fill(arrow);
        g2.dispose();
        CACHE.put(key, img);
        return img;
    }

    // ─── Internal helpers ────────────────────────────────────────────────────

    private static void applyQualityHints(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,       RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,          RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,      RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING,    RenderingHints.VALUE_COLOR_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,     RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,  RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    private static void drawGearShape(Graphics2D g2, double cx, double cy, double r, int teeth, Color top, Color bottom) {
        GeneralPath gear = new GeneralPath();
        int steps = teeth * 4;
        for (int i = 0; i < steps; i++) {
            double angle = (2 * Math.PI * i) / steps;
            double rad = (i % 4 == 1 || i % 4 == 2) ? r : r * 0.76;
            double x = cx + Math.cos(angle) * rad;
            double y = cy + Math.sin(angle) * rad;
            if (i == 0) gear.moveTo(x, y); else gear.lineTo(x, y);
        }
        gear.closePath();
        g2.setPaint(new GradientPaint((float) (cx - r), (float) (cy - r), top, (float) (cx + r), (float) (cy + r), bottom));
        g2.fill(gear);
    }

    private static BufferedImage drawGlossyBloodDrop(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        applyQualityHints(g2);
        double sw = w, sh = h;
        GeneralPath drop = new GeneralPath();
        drop.moveTo(sw * 0.50, sh * 0.08);
        drop.curveTo(sw * 0.80, sh * 0.44, sw * 0.86, sh * 0.58, sw * 0.86, sh * 0.68);
        drop.curveTo(sw * 0.86, sh * 0.86, sw * 0.70, sh * 0.94, sw * 0.50, sh * 0.94);
        drop.curveTo(sw * 0.30, sh * 0.94, sw * 0.14, sh * 0.86, sw * 0.14, sh * 0.68);
        drop.curveTo(sw * 0.14, sh * 0.58, sw * 0.20, sh * 0.44, sw * 0.50, sh * 0.08);
        drop.closePath();
        g2.setPaint(new RadialGradientPaint(
                new Point2D.Double(sw * 0.36, sh * 0.55), (float) (Math.max(sw, sh) * 0.6),
                new float[]{0f, 0.45f, 1f},
                new Color[]{new Color(0xFF, 0x5E, 0x6C), AppTheme.PRIMARY_RED, AppTheme.DARK_RED}));
        g2.fill(drop);
        g2.setColor(new Color(255, 255, 255, 130));
        g2.fill(new Ellipse2D.Double(sw * 0.28, sh * 0.52, sw * 0.12, sh * 0.22));
        g2.dispose();
        return img;
    }

    private static BufferedImage loadAsset(String relativePath) {
        String key = "raw_" + relativePath;
        if (CACHE.containsKey(key)) return CACHE.get(key);
        File file = new File("resources/assets/" + relativePath);
        if (!file.exists()) file = new File("bin/assets/" + relativePath);
        BufferedImage img = file.exists() ? loadImageFile(file.getAbsolutePath()) : null;
        if (img != null) CACHE.put(key, img);
        return img;
    }

    private static BufferedImage loadTransparent(String relativePath) {
        String key = "trans_" + relativePath;
        if (CACHE.containsKey(key)) return CACHE.get(key);
        BufferedImage raw = loadAsset(relativePath);
        if (raw == null) return null;
        BufferedImage out = removeOuterWhiteBackground(raw);
        CACHE.put(key, out);
        return out;
    }

    /**
     * Flood-fills near-white pixels starting from the outer edges so interior white details
     * remain crisp while the exterior background becomes transparent.
     */
    private static BufferedImage removeOuterWhiteBackground(BufferedImage src) {
        int w = src.getWidth(), h = src.getHeight();
        BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = dst.createGraphics();
        g.drawImage(src, 0, 0, null);
        g.dispose();

        boolean[] visited = new boolean[w * h];
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        for (int x = 0; x < w; x++) {
            enqueueIfWhite(dst, x, 0, w, visited, queue);
            enqueueIfWhite(dst, x, h - 1, w, visited, queue);
        }
        for (int y = 0; y < h; y++) {
            enqueueIfWhite(dst, 0, y, w, visited, queue);
            enqueueIfWhite(dst, w - 1, y, w, visited, queue);
        }
        while (!queue.isEmpty()) {
            int pos = queue.poll();
            int px = pos % w, py = pos / w;
            dst.setRGB(px, py, 0x00FFFFFF);
            if (px > 0)       enqueueIfWhite(dst, px - 1, py, w, visited, queue);
            if (px + 1 < w)   enqueueIfWhite(dst, px + 1, py, w, visited, queue);
            if (py > 0)       enqueueIfWhite(dst, px, py - 1, w, visited, queue);
            if (py + 1 < h)   enqueueIfWhite(dst, px, py + 1, w, visited, queue);
        }
        return dst;
    }

    private static void enqueueIfWhite(BufferedImage img, int x, int y, int w, boolean[] visited, ArrayDeque<Integer> queue) {
        int idx = y * w + x;
        if (visited[idx]) return;
        int rgb = img.getRGB(x, y);
        int r = (rgb >> 16) & 0xFF, gv = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
        if (r >= 238 && gv >= 238 && b >= 238) {
            visited[idx] = true;
            queue.add(idx);
        }
    }

    private static BufferedImage loadImageFile(String path) {
        try {
            return ImageIO.read(new File(path));
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * High-quality scale preserving aspect ratio (fits within w×h, letterboxed with transparency).
     */
    public static BufferedImage scaleImage(BufferedImage src, int targetW, int targetH) {
        double ratio = Math.min((double) targetW / src.getWidth(), (double) targetH / src.getHeight());
        int w = Math.max(1, (int) Math.round(src.getWidth() * ratio));
        int h = Math.max(1, (int) Math.round(src.getHeight() * ratio));
        return scaleImageHQ(src, w, h);
    }

    /**
     * Scale to exact w×h using multi-step downscaling for maximum quality.
     */
    public static BufferedImage scaleImageHQ(BufferedImage src, int targetW, int targetH) {
        if (src == null) return null;
        // Multi-step downscale: each step halves until close to target
        BufferedImage current = src;
        int cw = src.getWidth(), ch = src.getHeight();
        while (cw > targetW * 2 || ch > targetH * 2) {
            int nw = Math.max(targetW, cw / 2);
            int nh = Math.max(targetH, ch / 2);
            BufferedImage step = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = step.createGraphics();
            applyQualityHints(g2);
            g2.drawImage(current, 0, 0, nw, nh, null);
            g2.dispose();
            current = step;
            cw = nw; ch = nh;
        }
        // Final step
        BufferedImage out = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        applyQualityHints(g2);
        g2.drawImage(current, 0, 0, targetW, targetH, null);
        g2.dispose();
        return out;
    }

    private static BufferedImage coverCropAndRound(BufferedImage src, int w, int h, int radius) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = out.createGraphics();
        applyQualityHints(g2);
        g2.setClip(new RoundRectangle2D.Double(0, 0, w, h, radius, radius));
        double scale = Math.max((double) w / src.getWidth(), (double) h / src.getHeight());
        int sw = (int) Math.round(src.getWidth() * scale);
        int sh = (int) Math.round(src.getHeight() * scale);
        g2.drawImage(src, (w - sw) / 2, (h - sh) / 2, sw, sh, null);
        g2.dispose();
        return out;
    }
}
