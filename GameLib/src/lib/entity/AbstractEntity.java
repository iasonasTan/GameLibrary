package lib.entity;

import lib.animation.Animatable;
import lib.animation.Animation;
import lib.animation.Direction;
import lib.event.Listener;
import lib.AbstractGame;
import lib.map.AbstractTile;
import lib.view.AbstractGameScreen;

import javax.imageio.ImageIO;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Superclass of every entity inside the game.
 * Automatically gets Drawer instance by subclass and adds it to main screen.
 * Takes whatever implementation it needs by subclass.
 * If user don't implement some necessary things he gets compile error.
 */
@SuppressWarnings("unused")
public abstract class AbstractEntity implements Animatable {
    /**
     * Listeners that listens to dash events.
     * Method keyDown is called when event starts, and keyUp is called when event ends.
     * @see #addEventListener(EventType, Listener)
     */
    private final java.util.List<Listener> mDashListeners =new ArrayList<>();

    /**
     * Listeners that listens to jump events.
     * Method keyDown is called when event starts, and keyUp is called when event ends.
     * @see #addEventListener(EventType, Listener)
     */
    private final java.util.List<Listener> mJumpListeners =new ArrayList<>();

    /**
     * Listeners that listens to fall events.
     * Method keyDown is called when event starts, and keyUp is called when event ends.
     * @see #addEventListener(EventType, Listener)
     */
    private final java.util.List<Listener> mFallListeners =new ArrayList<>();

    /**
     * current direction of the player.
     * @see #currentDirection()
     */
    private Direction mDirection=Direction.NONE;

    /**
     * Flags if an animation is currently running...
     * True if entity does an animation, false otherwise.
     */
    private boolean mAnimating =false;

    /**
     * Currently running animation of the drawer.
     * Drawers support only one animation at time.
     */
    private Animation mAnimation;

    /**
     * Falling speed, increases while falling,
     * resets to 0 when stops falling.
     * Default value 100 so Player falls faster.
     * @see #startFalling()
     */
    private float mVelocityDown =100;

    /**
     * Entity's default speed.
     */
    private int mDefaultSpeed=2;

    /**
     * Entity's current speed.
     * Accessible to subclass via {@link #getCurrentSpeed()}.
     */
    private int mCurrentSpeed =mDefaultSpeed;

    /**
     * Speed of jump, decreases while jumping.
     * When velocityUp is 0 the entity stops going up and starts falling.
     * @see #jump()
     */
    private float mVelocityUp;

    /**
     * Is {@code true} while falling and false while not.
     */
    private boolean mFalling =true;

    /**
     * Is {@code true} while jumping and false while not.
     */
    private boolean mJumping =false;

    /**
     * Entity's dimension.
     * @see #mHitbox
     */
    protected int worldX, worldY;
    protected int width, height;

    /**
     * Entity's hitbox.
     * @see #updateHitbox(Rectangle)
     */
    private final Rectangle mHitbox;

    /**
     * Is {@code true} if entity is solid, false if not.
     */
    private final boolean mSolid;

    /**
     * Is {@code true} if entity is static, {@code false} if not.
     * Static entity means that has <bold>no physics</bold> and <bold>no animations</bold>.
     * @see #update()
     */
    private final boolean mStatic;

    /**
     * Entity's related drawer.
     * Gets this by subclass implementation.
     * @see #createDrawer()
     * @see #getDrawer(Class)
     */
    private Drawer mDrawer;

    /**
     * Abstract game instance.
     * Protected visibility and final.
     * Useful when want to access other game components.
     */
    protected final AbstractGame context;

    /**
     * Time millis that dash ends.
     * @see #dash(int, long)
     */
    private long mDashEndTime_millis;

    /**
     * Gets {@code false} when entity dies.
     * Not alive entities will be removed from
     * data structures and be garbage-collected.
     * @see #kill()
     * @see #isAlive()
     */
    private boolean alive=true;

    /**
     * Current health of player.
     * Decreases when entity is getting damage.
     * @see #damage(Direction)
     */
    protected int hp=4;

    /**
     * Context constructor.
     * Creates new AbstractEntity and adds it's drawer to main screen.
     * @param context abstract game context.
     */
    public AbstractEntity(AbstractGame context) {
        this.context=context;
        mHitbox =new Rectangle();
        R_Config config= initialConfig();
        if(config==null) throw new NullPointerException();
        mSolid =config.isSolid();
        mStatic=config.isStatic();
        configVars(config.hitbox());
        updateHitbox(mHitbox);

        context.screen.addEntitiesToDraw(this);
    }

    /**
     * Gets distance between this and a point.
     * @param point other point.
     * @return Returns the distance between this entity and the given point.
     */
    public int distance(Point point) {
        int diffX=point.x-getWorldX();
        int diffY=point.y-getWorldY();
        return (int)Math.sqrt(diffX*diffX+diffY*diffY);
    }

    /**
     * Sets default speed and current speed to given speed.
     * @param s new default speed.
     */
    public void setDefaultSpeed(int s) {
        mDefaultSpeed =s;
        mCurrentSpeed =s;
    }

    /**
     * Returns the current speed value.
     * @return current speed as an integer.
     */
    public int getCurrentSpeed() {
        return mCurrentSpeed;
    }

    /**
     * Increases the width of animatable by diff.
     * if diff is negative, decrease the width of animatable by diff.
     *
     * @param diff difference from regular size.
     */
    @Override
    public void changeWidth(int diff) {
        width+=diff;
    }

    /**
     * Increases the height of animatable by diff.
     * if diff is negative, decrease the height of animatable by diff.
     *
     * @param diff difference from regular size.
     */
    @Override
    public void changeHeight(int diff) {
        height+=diff;
    }

    /**
     * Increases Animatable's X by given diff.
     * if diff is negative, decrease X by given diff.
     *
     * @param diff difference from old X to new X.
     */
    @Override
    public void changeX(int diff) {
        worldX+=diff;
    }

    /**
     * Increases Animatable's Y by given diff.
     * if diff is negative, decrease Y by given diff.
     *
     * @param diff difference from old Y to new Y.
     */
    @Override
    public void changeY(int diff) {
        worldY+=diff;
    }

    /**
     * Checks whether the entity is currently alive.
     * @return {@code true} if the entity is alive; {@code false} otherwise.
     */
    public boolean isAlive() {
        return alive;
    }

    /**
     * Checks the distance between another entity and this.
     * @param entity other entity to calculate distance from.
     * @return returns distance between this and given entity as integer.
     */
    public final int distance(AbstractEntity entity) {
        int diffX=Math.abs(entity.worldX-worldX);
        int diffY=Math.abs(entity.worldY-worldY);
        return (int)Math.sqrt(diffX*diffX+diffY*diffY);
    }

    /**
     * Returns current entity position packaged in a {@link Point}.
     * @return returns point includes current worldX and worldY.
     */
    public Point getPosition() {
        return new Point(worldX, worldY);
    }

    /**
     * Sets current position to given position.
     * @param newPosition new position as a {@link Point}
     */
    public void setPosition(Point newPosition) {
        worldX=newPosition.x;
        worldY=newPosition.y;
        updateHitbox(mHitbox);
    }

    /**
     * Damages entity, decreases {@link #hp}.
     * If {@link #hp} is less or equal to zero, the entity is being killed.
     * Applies knockback (2 times width) to this to the given direction.
     * @see #kill()
     * @param direction direction to apply knockback to.
     */
    public void damage(Direction direction) {
        hp--;
        if(hp<=0) kill();

        int knockback=width*2;
        moveAndCheck(knockback*(direction==Direction.LEFT?-1:1), 0);
    }

    /**
     * Returns current hitbox.
     * @return current hitbox as {@link java.awt.Rectangle}
     */
    public Rectangle getHitbox() {
        return mHitbox;
    }

    /**
     * Event to listen type.
     * @see #addEventListener(EventType, Listener)
     */
    public enum EventType {
        DASH,
        JUMP,
        FALL
    }

    /**
     * Adds {@link Listener} for specific actions.
     * the {@code keyDown} method gets called when action starts,
     * while the {@code keyUp} method gets called when actions ends.
     * @see Listener
     * @param type the type of event type to listen for.
     * @param listener listener that listens to event with given type.
     */
    public void addEventListener(EventType type, Listener listener) {
        switch (type) {
            case DASH -> mDashListeners.add(listener);
            case FALL -> mFallListeners.add(listener);
            case JUMP -> mJumpListeners.add(listener);
        }
    }

    /**
     * When called entity will start falling and
     * {@link #mVelocityDown} will increase.
     * When entity touch another solid <code>Entity</code> it will stop.
     */
    public void startFalling() {
        if(!mFalling) {
            mFallListeners.forEach(Listener::keyDown);
            mVelocityDown = 0;
            mFalling = true;
        }
    }

    /**
     * Makes the entity jump.
     * Entity goes UP, {@link #mVelocityUp} decreases and entity moves faster.
     * @throws IllegalStateException if the entity is static.
     * @see #mStatic
     * @see #handleJump()
     */
    public void jump() throws IllegalStateException {
        if(mStatic)
            throw new IllegalStateException("Attempting to call jump on a static entity: "+this);
        if(!mJumping &&!mFalling) {
            mJumpListeners.forEach(Listener::keyDown);
            mCurrentSpeed++;
            mVelocityUp =height/7f;
            mJumping =true;
        }
    }

     /**
     * Called on each frame and updates jump.
     * Decreases {@link #mVelocityUp}.
     * If entity collides with another solid entity or reaches top of {@link AbstractGameScreen},
     * then entity stops jumping.
     * @see #handleFall()
     * If entity stops jumping then it starts falling.
     */
    public void handleJump() {
        if(mJumping) {
            mVelocityUp-=0.4f;
            unsafeMove(0, (int)-mVelocityUp);
            context.map.collider(this).ifPresent(c -> {
                mVelocityUp=0;
                worldY=c.worldY+c.height;
            });
            if(worldY<=0) {
                mVelocityUp=0;
                worldY=0;
            }
            // stops jumping
            if(mVelocityUp <=0) {
                mJumping = false;
                mCurrentSpeed=mDefaultSpeed;
                mJumpListeners.forEach(Listener::keyUp);
                startFalling();
            }
        }
    }

    /**
     * Handles falling physics of entity.
     * When entity (if solid) reaches another solid entity the process
     * stops and the entity stands in the top of this solid entity.
     */
    public void handleFall() {
        if(mFalling) {
            mVelocityDown+=0.35f;
            unsafeMove(0, (int)mVelocityDown);
            Optional<AbstractTile> coll_opt=context.map.collider(this);
            coll_opt.ifPresent((AbstractEntity tile) -> {
                mFalling =false;
                worldY=tile.mHitbox.y-height;
                mFallListeners.forEach(Listener::keyUp);
            });
        }
    }

    /**
     * Checks if there's some solid blocks below this.
     * If not {@link #startFalling()} method is being called.
     * Checks if entity is somehow inside some solid blocks,
     * if yes, this teleports to the top of its collider.
     */
    public void checkGround() {
        context.map.collider(this).ifPresent((AbstractEntity e) -> {
            if(!mJumping&&!mFalling) {
                worldY=e.mHitbox.y-height;
            }
        });
        if(!mJumping&&!mFalling) {
            int diff=5;
            worldY+=diff;
            updateHitbox(mHitbox);
            if (!context.map.collides(this)) {
                startFalling();
            }
            worldY-=diff;
            updateHitbox(mHitbox);
        }
    }

    /**
     * Handle collisions between entities.
     * If this collides with another entity
     * moves this one pixel per update until no collision is happening.
     */
    public void handleCollisions() {
        Iterable<AbstractEntity> entities=context.getEntitiesMap().values();
        for (AbstractEntity entity : entities) {
            if(collides(entity)) {
                if(entity.worldX>worldX) {
                    moveAndCheck(-1, 0);
                } else {
                    moveAndCheck(1, 0);
                }
            }
        }
    }

    /**
     * Moves and checks current position.
     * If after movement collision happens with a solid block or entity,
     * it moves back to its original position.
     * @param stepsX steps to try to move horizontal
     * @param stepsY steps to try to move vertically
     * @return {@code true} if entity moved; {@code false} if entity returned
     * because collision detected.
     */
    public boolean moveAndCheck(int stepsX, int stepsY) {
        unsafeMove(stepsX, stepsY);
        if(context.map.collides(this)) {
            unsafeMove(-stepsX, -stepsY);
            return false;
        }
        return true;
    }

    /**
     * Updates entity to the next frame.
     * If entity is not static physics, animation, direction e.t.c. gets updated,
     * if not, nothing gets updated except hitbox.
     */
    public void update() {
        if(!mStatic) {
            updateAnimation();
            handleFall();
            handleJump();
            mDirection=currentDirection();
            checkGround();
            handleCollisions();
            
            if(mDashEndTime_millis <AbstractGame.gameTimeMillis()&&mCurrentSpeed>mDefaultSpeed) {
                mCurrentSpeed--;
                mDashListeners.forEach(Listener::keyUp);
            }
        }
        updateHitbox(mHitbox);
    }

    /**
     * If an animation is currently running, animation shows next step.
     * If animations ended, it gets removed.
     */
    public void updateAnimation() {
        if(mAnimation!=null) {
            mAnimation.update();
            if(!mAnimation.alive()) {
                mAnimating=false;
                mAnimation=null;
            }
        }
    }

    /**
     * Animates this entity.
     * Hitbox will be affected.
     * @param anim animation to do.
     */
    public void animate(Animation anim) {
        if(!mAnimating&&anim!=null) {
            mAnimating = true;
            anim.setAnimatable(this);
            mAnimation = anim;
        }
    }

    /**
     * Increases the speed of player by diff
     * and slowly resets it to {@link #mDefaultSpeed} after given millis.
     * @param diff speed to add to {@link #mCurrentSpeed}
     * @param millis speed will be reset to default speed after
     */
    public void dash(int diff, long millis) {
        if(mDashEndTime_millis <AbstractGame.gameTimeMillis()) { // if last dash has ended.
            mDashListeners.forEach(Listener::keyDown);
            mCurrentSpeed += diff;
            mDashEndTime_millis = AbstractGame.gameTimeMillis() + millis;
        }
    }

    /**
     * Returns related drawer cast to given class.
     * @param clazz class to cast drawer.
     * @return Returns {@code drawer} as given class object.
     * @param <T> Type to cast {@code drawer}.
     * @throws ClassCastException if {@code drawer} is not an instance of given class.
     */
    public final <T extends Drawer> T getDrawer(Class<T> clazz) throws ClassCastException {
        if(mDrawer ==null) mDrawer =createDrawer();
        return clazz.cast(mDrawer);
    }

    /**
     * Initializes the global fields based on the given {@link java.awt.Rectangle}.
     * @param hitbox given values with by rectangle.
     */
    private void configVars(Rectangle hitbox) {
        worldX=hitbox.x;
        worldY=hitbox.y;
        width=hitbox.width;
        height=hitbox.height;
        updateHitbox(hitbox);
    }

    /**
     * **NOT RECOMMENDED TO USE**
     * Sets current direction to be equal to given direction.
     * @param direction direction to set {@code mDirection} equal to.
     */
    protected void setDirection(Direction direction) {
        this.mDirection=direction;
    }

    /**
     * Returns entity's current hp.
     * @return entity's hp as integer.
     */
    public int getHp() {
        return hp;
    }

    /**
     * Sets entity's hp.
     * @param hp new entity's hp.
     */
    public void setHp(int hp) {
        this.hp=hp;
    }

    /**
     * Kills this.
     * It's manager haves to wipe it from memory.
     */
    public void kill() {
        System.out.println("[DEBUG] Entity "+this+" killed!");
        alive=false;
        context.screen.removeDrawer(this);
    }

    public final int getWidth() { return width; }
    public final int getHeight() { return height; }
    public final int getWorldX() { return worldX; }
    public final int getWorldY() { return worldY; }
    public final Direction getDirection() { return mDirection; }

    /**
     * Moves the entity based on given steps.
     * If collision occurs entity does nothing.
     * @param stepsH horizontal movement.
     * @param stepsV vertical movement.
     */
    public void unsafeMove(int stepsH, int stepsV) {
        worldX += stepsH;
        worldY += stepsV;
        updateHitbox(mHitbox);
    }

    /**
     * Checking if the entity collides with another entity (hitbox based).
     * @param other possible collider.
     * @return returns true if other collides this.
     * @see #updateHitbox(Rectangle)
     */
    public final boolean collides(AbstractEntity other) {
        if(equals(other)||other==null)
            return false;
        return mSolid &&other.mSolid && mHitbox.intersects(other.mHitbox);
    }

    /**
     * Returns current direction of this.
     * @return direction entity has.
     */
    protected abstract Direction currentDirection();

    /**
     * Updates hitbox.
     * Subclass must set new bounds to given hitbox.
     * @param hitbox hitbox to update.
     */
    public abstract void updateHitbox(Rectangle hitbox);

    /**
     * Asks for initial config by subclass.
     * @return {@link R_Config} instance that contains configuration for entity.
     */
    public abstract R_Config initialConfig();

    /**
     * Subclass must return a {@link Drawer} implementation.
     * Method gets called to get new drawer when {@link #mDrawer} is null.
     * @see Drawer
     * @return implementation of drawer for drawing this entity.
     */
    protected abstract Drawer createDrawer();

    /**
     * Config for creating an Entity.
     * @param hitbox the location and dimension of the Entity.
     * @param isSolid is the entity solid.
     * @param isStatic is the entity static.
     */
    public record R_Config(Rectangle hitbox, boolean isSolid, boolean isStatic) {}

    /**
     * Responsible to draw the entity.
     * @see AbstractGameScreen
     */
    public abstract class Drawer {
        /**
         * The delay on sprite change
         * @see #nextSprite()  {@link #drawAll(Graphics2D)}
         */
        private long mChangeSpriteDelay_millis =400; // default value

        /**
         * Stores the last time a sprite has changed
         * @see #nextSprite()  {@link #drawAll(Graphics2D)}
         */
        private long mLastSpriteChangeTime_millis =AbstractGame.gameTimeMillis();

        /**
         * Sprites showing when moving left
         */
        private Image[] mSpritesLeft =null;

        /**
         * Sprites showing when moving right
         */
        private Image[] mSpritesRight=null;

        /**
         * Sprites showing when not moving
         */
        private Image[] mSpritesNone=null;

        /**
         * Store the index of the current sprite
         * @see #nextSprite()
         */
        private int mCurrentSprite_idx =0;

        /**
         * If true, hitbox will be drawn after {@link #drawEntity(Graphics2D)}.
         * @see #drawAll(Graphics2D)
         */
        public static boolean sDrawHitbox =false;

        /**
         * Current custom sprite
         */
        private Image mCustomSprite =null;

        /**
         * While greater than current time or game time, drawer will always use {@link #mCustomSprite}
         * If it's equal to -1 drawer will always draw {@link #mCustomSprite} until it's removed.
         */
        private long mCustomSpriteEndTime_millis;

        /**
         * Entity related to this drawer.
         */
        private AbstractEntity mEntity;

        /**
         * Constructor that automatically loads sprites
         * @see #loadSprites(String, Direction, String...)
         */
        @Deprecated
        public Drawer(String resourcesRoot, String... resources) throws IOException {
            loadSprites(resourcesRoot, Direction.NONE, resources);
        }

        /**
         * You must call {@link #loadSprites(String, Direction, String...)} after.
         */
        public Drawer(AbstractEntity parent) {
            this.mEntity=parent;
        }

        /**
         * Uses this custom sprite until removed.
         * @param sprite sprite to use.
         * @see #removeCustomSprite()
         */
        public void useOnlyCustomSprite(Image sprite) {
            mCustomSprite=sprite;
            mCustomSpriteEndTime_millis=-1;
        }

        /**
         * Makes drawer use given sprite for given millis.
         * @param sprite sprite to use.
         * @param millis expiration time.
         */
        public void useCustomSprite(Image sprite, long millis) {
            mCustomSprite=sprite;
            mCustomSpriteEndTime_millis=AbstractGame.gameTimeMillis()+millis;
        }

        /**
         * Sets how long will the gap between sprite changes be.
         * @param millis sets how long it will take to change sprites.
         * @see #nextSprite()
         */
        public void setSpriteDelay(long millis) { mChangeSpriteDelay_millis=millis; }

        /**
         * Returns current sprite.
         * @return returns current sprite.
         * @throws ArrayIndexOutOfBoundsException if no sprites are loaded.
         */
        protected Image getCurrentSprite() throws ArrayIndexOutOfBoundsException {
            if(mCustomSprite!=null)
                return mCustomSprite;
            else if(getDirection()==Direction.LEFT)
                return mSpritesLeft[mCurrentSprite_idx];
            else if (getDirection()==Direction.RIGHT)
                return mSpritesRight[mCurrentSprite_idx];
            else if (getDirection()==Direction.NONE)
                return mSpritesNone[mCurrentSprite_idx];
            return null;
        }

        /**
         * Loads the next sprite if change sprite delay has ended.
         * if array ends, first sprite is loaded.
         */
        protected final void nextSprite() {
            if(mCustomSpriteEndTime_millis==-1)
                return;
            if(System.currentTimeMillis()>=mLastSpriteChangeTime_millis +mChangeSpriteDelay_millis) {
                mLastSpriteChangeTime_millis=System.currentTimeMillis();
                mCurrentSprite_idx++;
            }
            checkSprite_idx();
        }

        /**
         * Check the current sprite dix.
         * if it's bigger or equal to the current direction related sprites array,
         * it will set to 0.
         * If using custom sprite forever, check will be ignored.
         * @see #nextSprite()
         * @see #mCurrentSprite_idx
         * @see #mCustomSprite
         */
        private void checkSprite_idx() {
            if(mCustomSpriteEndTime_millis==-1)
                // using custom sprite forever.
                return;
            int len=Integer.MAX_VALUE;
            if(getDirection()==Direction.NONE&&mSpritesNone!=null)
                len=mSpritesNone.length;
            if(getDirection()==Direction.RIGHT&&mSpritesRight!=null)
                len=mSpritesRight.length;
            if(getDirection()==Direction.LEFT&&mSpritesLeft!=null)
                len=mSpritesLeft.length;
            if(mCurrentSprite_idx >= len)
                mCurrentSprite_idx =0;
        }

        /**
         * Erases old sprites and loads new.
         * @param resourcesRoot directory which contains all the sprites.
         * @param resources names of files.
         * @throws IOException when ImageIO.read() fails.
         * @throws IllegalArgumentException when ImageIO.read() fails.
         */
        public final void loadSprites(String resourcesRoot, Direction direction, String... resources) throws IOException, IllegalArgumentException {
            Function<Integer, Image> load= integer -> {
                try {
                    return ImageIO.read(Objects.requireNonNull(getClass().getResource(resourcesRoot + "/" + resources[integer])));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            };

            if(direction==Direction.LEFT) {
                mSpritesLeft = new Image[resources.length];
                for (int i = 0; i < resources.length; i++)
                    mSpritesLeft[i]=load.apply(i);
            } else if (direction==Direction.RIGHT) {
                mSpritesRight = new Image[resources.length];
                for (int i = 0; i < resources.length; i++)
                    mSpritesRight[i] = load.apply(i);
            } else if (direction==Direction.NONE) {
                mSpritesNone = new Image[resources.length];
                for (int i = 0; i < resources.length; i++)
                    mSpritesNone[i] = load.apply(i);
            }
        }

        /**
         * Draws Entity to given graphics.
         * @param graphics graphics to draw the entity.
         */
        protected abstract void drawEntity(Graphics2D graphics);

        /**
         * Draws everything about related entity ({@link #mEntity}).
         * @param graphics graphics to draw stuff.
         */
        public final void drawAll(Graphics2D graphics) {
            nextSprite();
            drawEntity(graphics);
            if(mCustomSprite!=null&&mCustomSpriteEndTime_millis!=-1&&
                    mCustomSpriteEndTime_millis<AbstractGame.gameTimeMillis()) {
                mCustomSprite=null;
            }
            if(sDrawHitbox) {
                graphics.setColor(Color.ORANGE);
                graphics.drawRect(worldX, worldY, width, height);
                graphics.setColor(Color.GREEN);
                graphics.drawRect(mHitbox.x, mHitbox.y, mHitbox.width, mHitbox.height);
                graphics.fillOval(worldX+width/2, worldY+height+5, 10, 10);
            }
        }

        /**
         * Draws with default configuration in given graphics.
         * @param graphics graphics to draw the entity.
         */
        protected final void defaultDraw(Graphics2D graphics) {
            checkSprite_idx();
            graphics.drawImage(getCurrentSprite(), worldX, worldY, width, height, null);
        }

        /**
         * Removes custom sprite.
         * Sprite and current sprite index check will continue.
         * @see #checkSprite_idx()
         */
        public void removeCustomSprite() {
            mCustomSprite=null;
            mCustomSpriteEndTime_millis=0;
        }

        public AbstractEntity getEntity() {
            return mEntity;
        }
    }
}
