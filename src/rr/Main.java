// Student Renewal Reminders - version 3.0
package rr;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;

/** Start of the program. */
public final class Main {
    public static void main(String[] args) {
        Store store = new Store(Store.defaultDir());
        if (args.length > 0 && args[0].equals("--notify-check")) {
            Notifier.runCheck(store);
            System.exit(0);
        }
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            App app = new App(store);
            try {
                if (Taskbar.isTaskbarSupported() && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) Taskbar.getTaskbar().setIconImage(Images.logo(256));
            } catch (Exception ignored) { }
            app.show();
        });
    }
}
