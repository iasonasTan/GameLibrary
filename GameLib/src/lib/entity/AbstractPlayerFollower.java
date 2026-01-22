package lib.entity;

import lib.AbstractGame;
import lib.animation.Direction;
import lib.data.NoRepeatList;

import java.awt.*;

/**
 * Entity that follows player.
 * Takes the same path player took.
 */
public abstract class AbstractPlayerFollower extends AbstractEntity {
    /**
     * Next target to follow.
     * @see #putStep(Point)
     */
    protected int targetX;

    /**
     * Path to player.
     * Following one target at a time.
     * Motified version to make path sorter.
     */
    protected final java.util.List<Point> mPathToPlayer = new NoRepeatList<>() {
        @Override
        public boolean add(Point point) {
            boolean out = super.add(point);
            check();
            return out;
        }

        /**
         * Methods that checks all indexes one-by-one
         */
        private void check() {
            for (int i = 0; i < size(); i++) {
                check(i);
            }
        }

        /**
         * Check if data return to the exact point of the one store in the given index.
         * @param i index to point to check.
         */
        private void check(int i) {
            Point ip = get(i);
            int start = i;
            int end = i;
            for (Point point : this) {
                int diff=5;
                int xL=ip.x-diff, xR=ip.x+diff;
                int yL=ip.y-diff, yR=ip.y+diff;
                if (point.x>xL&&point.x<xR&&yL<point.y&&yR>point.y) {
                    end = indexOf(point);
                }
            }
            if (end > start) {
                for (; start < end; start++) {
                    remove(i);
                }
            }
        }
    };

    /**
     * Context constructor.
     * @param context context as an AbstractGame.
     */
    public AbstractPlayerFollower(AbstractGame context) {
        super(context);
        targetX=initialTarget();
    }

    /**
     * Initial target x coordinate.
     * @return returns x coordinate of target as integer.
     */
    public abstract int initialTarget();


    /**
     * Updates entity to the next frame.
     * If entity is not static physics, animation, direction e.t.c. gets updated,
     * if not, nothing gets updated except hitbox.
     * Follows current {@link #targetX}.
     * If targetX reached then follows next taget from {@link #mPathToPlayer}.
     * If it finds any block method {@link #jump()} is being called.
     */
    @Override
    public void update() {
        super.update();
        if(!mPathToPlayer.isEmpty()) {
            int posL=worldX-width;
            int posR=worldX+width;
            if(targetX>posL&&targetX<posR) {
                int diff=width/2;
                targetX= mPathToPlayer.removeFirst().x;
                if(getDirection()==Direction.LEFT)
                    targetX-=diff;
                else
                    targetX+=diff;
            }
        }
        int steps=getCurrentSpeed()*(worldX<targetX?1:-1);
        worldX+=steps;
        unsafeMove(0, 0); // update hitbox
        if(context.map.collides(this)) {
            worldX-=steps;
            jump();
            // update rect
            unsafeMove(0, 0);
        }
    }

    /**
     * Moves the entity based on given steps.
     * If collision occurs entity does nothing.
     * In this implementation also targetX and playerPath gets moved.
     * @param stepsH horizontal movement.
     * @param stepsV vertical movement.
     */
    @Override
    public void unsafeMove(int stepsH, int stepsV) {
        super.unsafeMove(stepsH, stepsV);
        mPathToPlayer.replaceAll(point -> {
            Point point1=new Point(point);
            point1.x+=stepsH;
            return point1;
        });
        targetX+=stepsH;
    }

    /**
     * Returns current direction of this.
     * @return direction entity has.
     */
    @Override
    protected final Direction currentDirection() {
        if(targetX>worldX)
            return Direction.RIGHT;
        else
            return Direction.LEFT;
    }

    /**
     * Adds a step to {@link #mPathToPlayer}.
     * @param point point to follow later to reach player.
     */
    public final void putStep(Point point) {
        mPathToPlayer.add(point);
    }

}
