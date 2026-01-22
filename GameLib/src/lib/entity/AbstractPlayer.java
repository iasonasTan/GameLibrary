package lib.entity;

import lib.animation.Animation;
import lib.AbstractGame;
import lib.animation.Direction;
import lib.event.Listener;
import lib.map.AbstractMapHandler;

import java.awt.event.KeyEvent;

/**
 * Some Implementation of a Player.
 * Side scroller player.
 */
public abstract class AbstractPlayer extends AbstractEntity {
    // KeyListener handles all events.
    private final MainListener mainKeyListener = new MainListener();

    /**
     * This gets {@code false} when detect collision, and back {@code true} after moving some pixels.
     * @see #update()
     */
    private boolean mFistMoveTry=true;

    /**
     * Constructor with context.
     * Adds some keyListeners by default.
     * @param context context to pass to super
     */
    public AbstractPlayer(AbstractGame context) {
        super(context);

        context.keyHandler.addListener(KeyEvent.VK_SPACE, mainKeyListener)
                .addListener(KeyEvent.VK_W, mainKeyListener)
                .addListener(KeyEvent.VK_UP, mainKeyListener)
                .addListener(KeyEvent.VK_KP_UP, mainKeyListener)
                // LEFT
                .addListener(KeyEvent.VK_A, mainKeyListener)
                .addListener(KeyEvent.VK_LEFT, mainKeyListener)
                .addListener(KeyEvent.VK_KP_LEFT, mainKeyListener)
                // RIGHT
                .addListener(KeyEvent.VK_D, mainKeyListener)
                .addListener(KeyEvent.VK_RIGHT, mainKeyListener)
                .addListener(KeyEvent.VK_KP_RIGHT, mainKeyListener)
        ;
    }

    /**
     * Returns current direction of this.
     *
     * @return direction entity has.
     */
    @Override
    protected Direction currentDirection() {
        if(mainKeyListener.left==mainKeyListener.right)
            return Direction.NONE;
        if(mainKeyListener.right)
            return Direction.RIGHT;
        else
            return Direction.LEFT;
    }

    /**
     * Updates entity to the next frame.
     * If entity is not static physics, animation, direction e.t.c. gets updated,
     * if not, nothing gets updated except hitbox.
     * Moves entity according to pressed keys.
     */
    @Override
    public void update() {
        super.update();
        if(mainKeyListener.left)
            moveGame(getCurrentSpeed());
        else if(mainKeyListener.right)
            moveGame(-getCurrentSpeed());
    }

    /**
     * Moves entire map and entities left or right according to stepsH.
     * @param stepsH steps to move entities and tiles.
     */
    public void moveGame(int stepsH) {
        AbstractMapHandler map=context.map;
        map.move(stepsH, 0);
        context.moveEntities(stepsH, 0);
        if(map.collides(this)) {
            map.move(-stepsH, 0);
            context.moveEntities(-stepsH, 0);
            if(mFistMoveTry) {
                mFistMoveTry = false;
                animate(createCollisionAnimation());
            }
        } else {
            mFistMoveTry =true;
        }
    }

    /**
     * Animation to apply when collision is detected.
     * @return {@link Animation} implementation to apply.
     */
    protected abstract Animation createCollisionAnimation();

    /**
     * KeyListener listens to key so movement is available.
     * @see Listener
     * @see java.awt.event.KeyListener
     */
    private final class MainListener implements Listener {
        /**
         * Variables gets {@code true} when the player moves the map {@code right} or {@code left}.
         */
        boolean left, right;

        /**
         * Method gets called when the event starts.
         */
        @Override
        public void keyDown() {
            switch (context.keyHandler.getKeyCode()) {
                case KeyEvent.VK_A:
                case KeyEvent.VK_LEFT:
                case KeyEvent.VK_KP_LEFT:
                    left=true;
                    break;
                case KeyEvent.VK_D:
                case KeyEvent.VK_RIGHT:
                case KeyEvent.VK_KP_RIGHT:
                    right=true;
                    break;
                case KeyEvent.VK_SPACE:
                case KeyEvent.VK_W:
                case KeyEvent.VK_UP:
                case KeyEvent.VK_KP_UP:
                    jump();
            }
        }

        /**
         * Method gets called when the event ends.
         */
        @Override
        public void keyUp() {
            switch (context.keyHandler.getKeyCode()) {
                case KeyEvent.VK_A:
                case KeyEvent.VK_LEFT:
                case KeyEvent.VK_KP_LEFT:
                    left=false;
                    break;
                case KeyEvent.VK_D:
                case KeyEvent.VK_RIGHT:
                case KeyEvent.VK_KP_RIGHT:
                    right=false;
                    break;
            }
        }
    }


}
