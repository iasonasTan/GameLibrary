package lib.map;

import lib.AbstractGame;
import lib.animation.Direction;
import lib.entity.AbstractEntity;

/**
 * Tile superclass.
 * Implements {@link #currentDirection()} with its only one right implementation.
 * Initializes default x and y.
 */
public abstract class AbstractTile extends AbstractEntity {

    /**
     * Constructor initializes x and y with given x and y.
     * @param context game context.
     * @param x tile X.
     * @param y tile Y.
     */
    public AbstractTile(AbstractGame context, int x, int y) {
        super(context);
        worldX=x;
        worldY=y;
    }

    /**
     * Final implementation of method.
     * @return current direction.
     */
    @Override
    protected final Direction currentDirection() {
        return Direction.NONE;
    }
}
