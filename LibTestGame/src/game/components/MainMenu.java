package game.components;

import game.main.Main;
import lib.view.AbstractScreen;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;

public class MainMenu extends AbstractScreen {
    private final Image mBackgroundImage;
    private static final Dimension mDimension=new Dimension(1028, 800);

    public MainMenu() {
        super("Untitled_Game_2");
        setLayout(null);
        setPreferredSize(mDimension);
        setSize(mDimension);
        // noinspection all
        mBackgroundImage =new ImageIcon(getClass().getResource("/menu/menu_background.png")).getImage();
        setName("Untitled_Game_2");
        ActionListener[] listeners={
                _ -> {
                    // start
                    Main.instance.startGame(false);
                }, _ -> {
                    // load
                    Main.instance.startGame(true);
                }, _ -> {
                    // settings
                    JOptionPane.showMessageDialog(this, "In progress...");
                }, _ -> {
                    // exit
                    Main.instance.exit();
                }
        };
        MenuButton.ButtonType[] types=MenuButton.ButtonType.values();
        for (int i = 0; i < types.length; i++) {
            MenuButton button=new MenuButton(types[i], new Dimension(mDimension.width/4, mDimension.height/9));
            button.addActionListener(listeners[i]);
            add(button);
        }
        addComponentListener(new ComponentListener() {
            @Override
            public void componentResized(ComponentEvent e) {
                alignButtons();
            }
            @Override public void componentMoved(ComponentEvent e) {}
            @Override public void componentShown(ComponentEvent e) {}
            @Override public void componentHidden(ComponentEvent e) {}
        });
        alignButtons();
        System.out.println("[DEBUG] New menu object created.");
    }

    @Override
    public Dimension screenSize() {
        return mDimension;
    }

    /**
     * Method that creates a new {@link JFrame} and sets this as content pane.
     * Sets container's name as the window title.
     *
     * @return the frame.
     */
    @Override
    protected JFrame startOnFrame() {
        JFrame frame=new JFrame();
        frame.setContentPane(this);
        frame.setSize(mDimension);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setTitle(getName());
        return frame;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if(mBackgroundImage!=null)
            g.drawImage(mBackgroundImage, 0, 0, getWidth(), getHeight(), null);
    }

    private void alignButtons() {
        for(Component component: getComponents()) {
            if(component instanceof MenuButton button) {
                Dimension size=button.getPreferredSize();
                Dimension thisSize=getSize();

                button.setBounds((int)(button.xPercent * thisSize.width), (int) (button.yPercent * thisSize.height), size.width, size.height);
                button.setPreferredSize(new Dimension((int)(thisSize.width/4.042105), (int)(thisSize.height/9.1428)));
            }
        }
    }
}
