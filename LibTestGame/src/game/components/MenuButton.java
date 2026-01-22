package game.components;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;

public class MenuButton extends JButton {
    public final float xPercent, yPercent;
    private final Image mImage;
    private final Border focusedBorder=BorderFactory.createLineBorder(new Color(48, 89, 63), 3);

    public MenuButton(ButtonType type, Dimension size) {
        mImage = new ImageIcon(getClass().getResource(type.path)).getImage();
        setPreferredSize(size);
        xPercent =type.percent[0];
        yPercent =type.percent[1];
        setMargin(new Insets(0, 0, 0, 0));
        //setBorderPainted(false);
        setFocusPainted(false);
        addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                setBorder(focusedBorder);
            }

            @Override
            public void focusLost(FocusEvent e) {
                setBorder(null);
            }
        });
    }

    @Override
    public void setPreferredSize(Dimension preferredSize) {
        super.setPreferredSize(preferredSize);
        Image image2=mImage.getScaledInstance(preferredSize.width, preferredSize.height, Image.SCALE_SMOOTH);
        ImageIcon ii2=new ImageIcon(image2);
        setIcon(ii2);
    }

    public enum ButtonType {
        START("/menu/buttons/button_start.png", new float[]{0.03f, 0.43f}),
        LOAD("/menu/buttons/button_load.png", new float[]{0.03f, 0.561f}),
        SETTINGS("/menu/buttons/button_settings.png", new float[]{0.03f, 0.7f}),
        EXIT("/menu/buttons/button_exit.png", new float[]{0.03f, 0.83f});

        public final String path;
        public final float[] percent;
        ButtonType(String path, float[] percent) {
            this.path=path;
            this.percent = percent;
        }
    }
}
