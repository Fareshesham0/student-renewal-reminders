package rr;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

/** The app logo, drawn in code so it is always sharp at any size. */
public final class Images {
    private Images() {}

    private static final Map<Integer, BufferedImage> CACHE = new HashMap<>();

    public static BufferedImage logo(int size) {
        return CACHE.computeIfAbsent(size, Images::draw);
    }

    private static BufferedImage draw(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.scale(size / 256.0, size / 256.0);
        g.setPaint(new GradientPaint(0, 0, Color.decode("#58a0b4"), 256, 256, Color.decode("#27586a")));
        g.fill(new RoundRectangle2D.Double(4, 4, 248, 248, 60, 60));
        // calendar sheet
        g.setColor(new Color(0, 0, 0, 40));
        g.fill(new RoundRectangle2D.Double(46, 66, 164, 156, 24, 24));
        g.setColor(Color.WHITE);
        g.fill(new RoundRectangle2D.Double(46, 58, 164, 156, 24, 24));
        g.setColor(Color.decode("#1f4655"));
        Area band = new Area(new RoundRectangle2D.Double(46, 58, 164, 52, 24, 24));
        band.add(new Area(new Rectangle2D.Double(46, 84, 164, 26)));
        g.fill(band);
        // binder rings
        for (int x : new int[]{82, 158}) {
            g.setColor(Color.decode("#27586a"));
            g.fill(new RoundRectangle2D.Double(x - 3, 36, 28, 48, 14, 14));
            g.setColor(Color.WHITE);
            g.fill(new RoundRectangle2D.Double(x, 40, 22, 40, 11, 11));
        }
        // check mark
        g.setColor(Color.decode("#3f9c66"));
        g.setStroke(new BasicStroke(21f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D check = new Path2D.Double();
        check.moveTo(90, 160);
        check.lineTo(118, 188);
        check.lineTo(172, 128);
        g.draw(check);
        g.dispose();
        return img;
    }

    public static List<Image> icons() { return List.of(logo(16), logo(24), logo(32), logo(48), logo(64), logo(128), logo(256)); }

    public static void apply(Window w) { w.setIconImages(icons()); }
}
