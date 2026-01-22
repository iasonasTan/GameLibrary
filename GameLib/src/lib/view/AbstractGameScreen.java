package lib.view;

import jdk.swing.interop.SwingInterOpUtils;
import lib.AbstractGame;
import lib.entity.AbstractEntity;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyListener;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * This class represents a window that displays the game.
 * You can create multiple instances of this class but all instances
 * use the same KeyEventHandler.
 * @see #addKeyListener(KeyListener)
 * This automatically displays itself into a panel and gets it's 
 * size by the subclass.
 * @see #screenSize()
 */
@SuppressWarnings("unused")
public abstract class AbstractGameScreen extends AbstractScreen {
    /**
     * List that holds all {@link AbstractEntity.Drawer}s
     * @see AbstractEntity.Drawer
     */
    private final List<AbstractEntity.Drawer> mDrawers= new ArrayList<>();

    /**
     * Context is used to access everything inside the app easily.
     * @see AbstractGame
     */
    protected final AbstractGame context;

    /**
     * Background image displaying.
     */
    private final Image mBackgroundImage;

    /**
     * Creates a new instance of GameScreen with a context.
     * @see AbstractGame
     * initializes keyListener, launches a frame and sets the size.
     * @param context context.
     */
    protected AbstractGameScreen(AbstractGame context, String initialTitle) {
        super("Untitled_Game_2");
        this.context = context;
        URL uri=getBackgroundUri();
        if(uri==null)
            mBackgroundImage =null;
        else
            mBackgroundImage =new ImageIcon(uri).getImage();
        setSize(screenSize);
        setName(initialTitle);
    }

    /**
     * Method used to get a url to the background image of the screen.
     * @return url to background image, null for no background image.
     */
    protected abstract URL getBackgroundUri();

    /**
     * PaintComponent method used to feed all drawers.
     * @param g the {@code Graphics} object to protect.
     */
    @Override
    protected synchronized void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D graphics=(Graphics2D)g;
        graphics.drawImage(mBackgroundImage, 0, 0, getWidth(), getHeight(), null);
        AbstractEntity.Drawer[] drawers=mDrawers.toArray(new AbstractEntity.Drawer[0]);
        for (AbstractEntity.Drawer drawer: drawers) {
            AbstractEntity entity = drawer.getEntity();
            if (entity.getWorldX() + entity.getWidth() > 0 && entity.getWorldX() < context.screen.screenSize.width) {
                drawer.drawAll(graphics);
            }
        }
        g.dispose();
    }

    /**
     * Renders everything in the screen.
     * @see #paintComponent(Graphics)
     */
    public void renderEverything() {
        repaint();
        paintImmediately(0, 0, getWidth(), getHeight());
    }

    /**
     * Adds Entity's drawer to {@link #mDrawers} implementation
     * @see AbstractEntity.Drawer
     * @param entities entities to include in drawing process.
     */
    public synchronized void addEntitiesToDraw(AbstractEntity... entities) {
        for (AbstractEntity entity : entities) {
            mDrawers.add(entity.getDrawer(AbstractEntity.Drawer.class));
        }
    }

    /**
     * Removes a given entity's drawer from screen.
     * @param entity entity to remove its drawer.
     */
    public void removeDrawer(AbstractEntity entity) {
        mDrawers.remove(entity.getDrawer(AbstractEntity.Drawer.class));
    }

    /**
     * Returns all drawers of this screen.
     * @return drawers of this screen as List<> impl.
     */
    public List<? extends AbstractEntity.Drawer> getDrawers() {
        return mDrawers;
    }
}
