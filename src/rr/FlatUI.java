package rr;

import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Flat, quiet scroll bars and tabs that match the rest of the app. */
public final class FlatUI {
    private FlatUI() {}

    public static final class Scroll extends BasicScrollBarUI {
        public static ComponentUI createUI(JComponent c) { return new Scroll(); }

        private JButton none() {
            JButton b = new JButton();
            Dimension z = new Dimension(0, 0);
            b.setPreferredSize(z); b.setMinimumSize(z); b.setMaximumSize(z);
            return b;
        }
        @Override protected JButton createDecreaseButton(int o) { return none(); }
        @Override protected JButton createIncreaseButton(int o) { return none(); }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { g.setColor(Theme.c("#e6edf1")); g.fillRect(r.x, r.y, r.width, r.height); }
        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isThumbRollover() ? Theme.c("#7f98a8") : Theme.c("#9db3c0"));
            g2.fill(new RoundRectangle2D.Double(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8));
            g2.dispose();
        }
        @Override public Dimension getPreferredSize(JComponent c) { return new Dimension(13, 13); }
    }

    public static final class Tabs extends BasicTabbedPaneUI {
        public static ComponentUI createUI(JComponent c) { return new Tabs(); }
        @Override protected void installDefaults() {
            super.installDefaults();
            tabInsets = new Insets(9, 26, 9, 26);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
            tabAreaInsets = new Insets(8, 0, 0, 0);
            contentBorderInsets = new Insets(0, 0, 0, 0);
        }
        @Override protected void paintTabBackground(Graphics g, int tp, int i, int x, int y, int w, int h, boolean sel) {
            g.setColor(sel ? Theme.BG : Theme.c("#e1e9ee"));
            g.fillRect(x, y, w, h);
        }
        @Override protected void paintTabBorder(Graphics g, int tp, int i, int x, int y, int w, int h, boolean sel) {
            if (sel) { g.setColor(Theme.PRIMARY); g.fillRect(x, y + h - 3, w, 3); }
        }
        @Override protected void paintContentBorder(Graphics g, int tp, int sel) { }
        @Override protected void paintFocusIndicator(Graphics g, int tp, Rectangle[] r, int i, Rectangle ir, Rectangle tr, boolean sel) { }
    }
}
