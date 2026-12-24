package net.thebrokenscript.brokencore.impl.alert;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;

public class AlertWindowInner {
    public static void main(String[] args) throws IOException {
        var title = args[0];
        var message = args[1];

        var iconStream = AlertWindowInner.class.getClassLoader().getResourceAsStream("lwjgl.png");

        assert iconStream != null;

        var icon = ImageIO.read(iconStream);
        int negativeX;
        int negativeY;

        if (Math.random() <= 0.5) {
            negativeX = -1;
        } else {
            negativeX = 1;
        }

        if (Math.random() <= 0.5) {
            negativeY = -1;
        } else {
            negativeY = 1;
        }

        var win = new JFrame(title);
        var width = 300;
        var height = 75;
        PointerInfo pi = MouseInfo.getPointerInfo();
        GraphicsDevice gd = pi.getDevice();
        Rectangle bounds = gd.getDefaultConfiguration().getBounds();
        int windowX = (int) ((bounds.x + (double) (bounds.width - width) / 2) + Math.random() * 350 * negativeX);
        int windowY = (int) ((bounds.y + ((double) (bounds.height - height) / 2)) + (Math.random() * 350 * negativeY));
        // should make the pop-up be at the same screen as minecraft on any OS (was mad that the pop-up was on my left screen)

        win.setVisible(false);
        win.setMinimumSize(new Dimension(width, height));
        win.setLocationByPlatform(true);
        win.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        win.setResizable(false);
        win.setLocation(new Point(windowX, windowY));
        win.setIconImage(icon);

        var text = new JLabel(message);

        text.setFont(text.getFont().deriveFont(text.getFont().getSize() * 1.25f));
        text.setHorizontalTextPosition(SwingConstants.LEFT);
        text.setBorder(new EmptyBorder(10, 10, 10, 10));
        win.getContentPane().add(text, BorderLayout.CENTER);

        Toolkit.getDefaultToolkit().beep();

        win.pack();
        win.setVisible(true);
        win.requestFocus();
    }
}
