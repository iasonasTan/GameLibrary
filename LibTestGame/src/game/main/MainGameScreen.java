package game.main;

import game.map.MainTile;
import lib.event.Listener;
import lib.AbstractGame;
import lib.view.AbstractGameScreen;
import lib.view.VerticalFlowLayout;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.util.Objects;

public class MainGameScreen extends AbstractGameScreen {
    private final Image mGameBackground;
    private final InnerMenu innerMenu=new InnerMenu(context);

    protected MainGameScreen(AbstractGame context) {
        super(context, "Untitled_Game_2");
        setSize(screenSize());
        setLayout(new GridBagLayout());
        getFrame().setResizable(false);
        mGameBackground=new ImageIcon(Objects.requireNonNull(
                getClass().getResource("/game/game_background.png"))).getImage();
        innerMenu.setVisible(false);
        add(innerMenu);

        context.keyHandler.addListener(KeyEvent.VK_ESCAPE, new Listener(){
            @Override
            public void keyDown() {
                if(innerMenu.isVisible()) {
                    context.startGameThread();
                    innerMenu.setVisible(false);
                } else {
                    context.stopGameThread();
                    innerMenu.setVisible(true);
                }
            }
            @Override public void keyUp() {}
        });
        addMouseListener(new MouseListener() {
            @Override
            public void mousePressed(MouseEvent e) {
                if(SwingUtilities.isLeftMouseButton(e))
                    context.map.removeTile(e.getX(), e.getY());
                else if (SwingUtilities.isRightMouseButton(e)) {
                    try {
                        context.map.placeTile(e.getX(), e.getY(), MainGame.sDefaultTileSize.width, MainGame.sDefaultTileSize.height, MainTile.class);
                    } catch (InvocationTargetException | InstantiationException | IllegalAccessException |
                             NoSuchMethodException ex) {
                        throw new RuntimeException(ex);
                    }
                }
            }

            @Override public void mouseClicked(MouseEvent e) {}
            @Override public void mouseReleased(MouseEvent e) {}
            @Override public void mouseEntered(MouseEvent e) {}
            @Override public void mouseExited(MouseEvent e) {}
        });
    }

    @Override
    protected URL getBackgroundUri() {
        return getClass().getResource("/game/game_background.png");
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(mGameBackground, 0, 0, getWidth(), getHeight(), null);
    }

    @Override
    public Dimension screenSize() {
        return new Dimension(1500, 1000);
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
        frame.setResizable(false);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setContentPane(this);
        frame.setSize(screenSize);
        frame.setTitle(getName());
        return frame;
    }

    @Override
    public void setVisible(boolean v) {
        super.setVisible(v);
        if(v)
            innerMenu.setVisible(false);
    }

    private static final class InnerMenu extends JPanel {
        public InnerMenu(AbstractGame context) {
            setLayout(new VerticalFlowLayout(10, 10));
            setPreferredSize(new Dimension(200, 270));

            JLabel label=new JLabel("Paused");
            label.setBackground(new Color(0, 0, 0, 200));
            label.setForeground(Color.WHITE);
            add(label);
            JButton resumeGame_button = new JButton("Resume");
            add(resumeGame_button);
            JButton backToMenu_button = new JButton("Menu");
            add(backToMenu_button);
            JButton saveGame_button=new JButton("Save");
            add(saveGame_button);

            for (Component component : getComponents()) {
                if(component instanceof JButton button) {
                    button.setBackground(new Color(48, 89, 63));
                    button.setPreferredSize(new Dimension(170, 50));
                }
                component.setFont(new Font("Arial", Font.BOLD, 24));
            }
            setBackground(new Color(0, 0, 0, 142));

            backToMenu_button.addActionListener(_ -> {
                // Show menu.
                // Delete game from memory.
                Main.instance.showGame(false);
            });
            resumeGame_button.addActionListener(_ -> {
                context.startGameThread();
                setVisible(false);
            });
            saveGame_button.addActionListener(_ -> {
                // Save game into xml file.
                Main.instance.saveGame();
            });
        }

        @Override
        public void setVisible(boolean visible) {
            super.setVisible(visible);
            for (Component component : getComponents()) {
                component.setVisible(visible);
            }
        }
    }
}
