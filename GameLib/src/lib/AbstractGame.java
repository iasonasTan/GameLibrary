package lib;

import lib.data.UniqueInsertMap;
import lib.entity.AbstractEntity;
import lib.entity.AbstractPlayer;
import lib.entity.EntityManager;
import lib.event.KeyListener;
import lib.map.AbstractMapHandler;
import lib.view.AbstractGameScreen;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Abstract Game.
 * Gets implementations by using abstract methods. e.g. {@link #createGameScreen()}.
 * This class defines some instances of common classes via abstract methods.
 */
@SuppressWarnings("unused")
public abstract class AbstractGame implements Runnable {
    /**
     * Game-related timer system.
     * Timer pauses when game stops.
     * @see #run()
     */
    private static long smGameTime = 0, smFromStartTime = 0, smPauseTime = 0;

    /**
     * A {@link UniqueInsertMap} that holds {@code entities} in game.
     * @see #getEntity(String, Class)
     * @see #addEntity(String, AbstractEntity)
     */
    private final UniqueInsertMap<String, AbstractEntity> mEntities = new UniqueInsertMap<>();

    /**
     * Map that holds {@code entity managers} in game.
     * User may want to add custom entity managers except of entities.
     * Added entities will be updated and drawn.
     * You can access added entity managers using method {@link #getEntityManager(String)}
     * or {@link #getEntityManager(String, Class)} to cast before return.
     */
    private final UniqueInsertMap<String, EntityManager<? extends AbstractEntity>> mEntityManagers=new UniqueInsertMap<>();

    /**
     * Default game screen.
     * @see AbstractGameScreen
     */
    public final AbstractGameScreen screen;

    /**
     * Main key listener.
     * @see KeyListener
     */
    public final KeyListener keyHandler;

    /**
     * MapHandler related to current game.
     * @see AbstractMapHandler
     */
    public final AbstractMapHandler map;

    /**
     * Main player inside game.
     * Initialized one time with {@link #createPlayer()}
     * Accessible via {@link #getPlayer(Class)} by context wrappers.
     */
    private final AbstractPlayer mPlayer;

    /**
     * Current fps.
     * @see #setFPS(int)
     * Must restart game thread for changes to take effect.
     */
    private int mFPS = 60; // default value

    /**
     * Game thread holding loop.
     */
    private Thread mGameThread;

    /**
     * Main no-args constructor.
     * Initializes a player and common instances.
     * Adds keyListener.
     */
    public AbstractGame() {
        keyHandler = createKeyHandler();
        screen = createGameScreen();
        mPlayer = createPlayer();
        map = createMapHandler();

        screen.addKeyListener(keyHandler);
        screen.setFocusable(true);
        screen.requestFocus();
    }

    /**
     * Abstract method used to get {@link AbstractPlayer} implementation from subclass.
     * @return Subclass's {@code Player} implementation of abstract class.
     */
    protected abstract AbstractPlayer createPlayer();

    /**
     * Abstract method used to get {@link AbstractMapHandler} implementation from subclass.
     * @return Subclass's {@code MapHandler} implementation of abstract class.
     */
    protected abstract AbstractMapHandler createMapHandler();

    /**
     * Abstract method used to get {@link AbstractGameScreen} implementation from subclass.
     * @return Subclass's {@code GameScreen} implementation of abstract class.
     */
    protected abstract AbstractGameScreen createGameScreen();

    /**
     * Abstract method used to get {@link KeyListener} instance from subclass.
     * @return Subclass's {@code KeyListener} instance.
     */
    protected abstract KeyListener createKeyHandler();

    /**
     * Adds an entity to the map.
     * if name is already in use entity will not be added.
     * @param name name of entity, useful to find entity later if needed.
     * @param entity entity implementation to add.
     * @return returns this, allowing chain calls.
     */
    public AbstractGame addEntity(String name, AbstractEntity entity) {
        mEntities.putPair(name, entity);
        return this;
    }

    /**
     * Starts updating given entity manager.
     * @param id manager id.
     * @param entityManager entity manger to start updating.
     */
    public void addEntityManager(String id, EntityManager<? extends AbstractEntity> entityManager) {
        mEntityManagers.putPair(id, entityManager);
    }

    /**
     * Returns entity manager with given id.
     * @param id entity manager's id.
     * @return Optional containing EntityManager OR null.
     * @see #mEntityManagers
     */
    public final Optional<EntityManager<?>> getEntityManager(String id) {
        return Optional.ofNullable(mEntityManagers.get(id));
    }

    /**
     * Returns an {@link Optional} containing the {@link EntityManager} of the given type and ID, if it exists.
     * @param id the ID of the entity manager to retrieve
     * @param clazz the expected class of the entity manager.
     * @param <T> the type of entity manager.
     * @return an {@link Optional} containing the entity manager if found.
     * @throws ClassCastException if found {@code EntityManager} cannot be cast to given type.
     * @see #mEntityManagers
     */
    public final <T extends EntityManager<? extends AbstractEntity>> Optional<T> getEntityManager(String id, Class<T> clazz) throws ClassCastException {
        return Optional.ofNullable(clazz.cast(mEntityManagers.get(id)));
    }

    /**
     * Updates all entities in game and removed dead ones.
     */
    private void updateEverything() {
        AbstractEntity[] entities=mEntities.values().toArray(new AbstractEntity[0]);
        for (AbstractEntity entity : entities) {
            entity.update();
        }
        forEachEntityManager(EntityManager::update);
        mPlayer.update();
        map.update();

        // removed dead entities
        mEntities.values().removeIf(entity -> !entity.isAlive());
    }

    /**
     * Starts game thread.
     * runs {@link #run()} on a new thread.
     * renders and updates {@link #mFPS} times per second.
     */
    public void startGameThread() {
        System.out.println("[DEBUG] Game started...");
        mGameThread = new Thread(this);
        mGameThread.start();
    }

    /**
     * Stops rendering and updating.
     */
    public void stopGameThread() {
        System.out.println("[DEBUG] Game stopped...");
        mGameThread = null;
    }

    /**
     * game loop.
     * updates and renders {@link #mFPS} times per second.
     *
     * @see #startGameThread()
     */
    @Override
    public void run() {
        long currentTime;
        long previousTime;
        long elapsedTime;
        long delay;
        final long FRAME_RATE = 1000 / mFPS;
        smFromStartTime += System.currentTimeMillis() - smPauseTime;

        while (mGameThread != null) {
            previousTime = System.currentTimeMillis();

            updateEverything();
            screen.renderEverything();

            smGameTime = System.currentTimeMillis() - smFromStartTime;

            currentTime = System.currentTimeMillis();
            elapsedTime = currentTime - previousTime;
            delay = elapsedTime - FRAME_RATE;

            try {
                Thread.sleep(Math.max(Math.abs(delay), 0));
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
        smPauseTime = System.currentTimeMillis();
    }

    /**
     * Returns game time.
     * @return time since begin of the game. except
     * @see #smGameTime
     */
    public static long gameTimeMillis() {
        return smGameTime;
    }

    /**
     * Returns player and automatically casts it to given type.
     * @param clazz actual type of player.
     * @return player cast to given type.
     * @param <T> actual type of player.
     * @throws ClassCastException if player isn't instance of given class.
     */
    public <T extends AbstractPlayer> T getPlayer(Class<T> clazz) throws ClassCastException {
        return clazz.cast(mPlayer);
    }

    /**
     * Sets game fps to given fps.
     * Must restart game loop for changes to take effect.
     * @param fps new game fps.
     */
    public void setFPS(int fps) {
        mFPS = fps;
    }

    /**
     * Returns Entity with given id wrapped in an {@link Optional}.
     * @param name entity's id.
     * @return optional containing entity or null.
     */
    public final Optional<AbstractEntity> getEntity(String name) {
        return Optional.ofNullable(mEntities.get(name));
    }

    /**
     * Returns entity from game and casts into given type.
     * @param name id of the entity.
     * @param clazz class to cast the entity while passing.
     * @return returns entity cast to given type wrapped in an optional.
     * @param <T> type to cast entity.
     * @throws ClassCastException if entity cannot be cast to given type.
     */
    public final <T extends AbstractEntity> Optional<T> getEntity(String name, Class<T> clazz) throws ClassCastException {
        return Optional.ofNullable(clazz.cast(mEntities.get(name)));
    }

    /**
     * Moves all entities horizontal and vertical depending on the given steps.
     * @param stepsV steps to move entities vertical.
     * @param stepsH steps to move entities horizontal.
     */
    public void moveEntities(int stepsV, int stepsH) {
        mEntities.forEach((_, v) -> v.unsafeMove(stepsV, stepsH));
    }

    /**
     * Iterates through all {@link EntityManager} instances and applies the given action.
     * @param entityManagerConsumer the action to perform on each {@code EntityManager}.
     */
    public final synchronized void forEachEntityManager(Consumer<EntityManager<? extends AbstractEntity>> entityManagerConsumer) {
        EntityManager<?>[] entityManagers=mEntityManagers.values().toArray(new EntityManager[0]);
        for (EntityManager<?> entityManager: entityManagers) {
            entityManagerConsumer.accept(entityManager);
        }
    }

    /**
     * Iterates through all {@link AbstractEntity} instances and applies the given action.
     * @param consumer the action to perform on each {@code AbstractEntity}.
     */
    public final synchronized void forEachEntity(Consumer<AbstractEntity> consumer) {
        AbstractEntity[] entities=mEntities.values().toArray(new AbstractEntity[0]);
        for (AbstractEntity entity: entities) {
            consumer.accept(entity);
        }
    }

    /**
     * Iterates through all {@link AbstractEntity} instances,
     * if is instanceof given type given action gets applied to it.
     * @param consumer the action to perform on each cast instance.
     * @param type     required type to apply given action on instances.
     * @param <T>      required type to cast and apply.
     */
    public final synchronized <T extends AbstractEntity> void forEachEntity(Consumer<T> consumer, Class<T> type) {
        forEachEntity(e -> {
            if (type.isInstance(e))
                consumer.accept(type.cast(e));
        });
    }

    /**
     * Counts the number of entities that are instances of the given class.
     * @param clazz the class to match against entity types.
     * @return the number of entities that are instances of the given class.
     */
    public int countEntitiesOfType(Class<?> clazz) {
        Collection<AbstractEntity> entities=mEntities.values();
        int counter=0;
        for (AbstractEntity entity: entities) {
            if(clazz.isInstance(entity)) {
                counter++;
            }
        }
        return counter;
    }

    /**
     * Returns entities.
     * @return entities map as {@link Map}.
     */
    public Map<String, AbstractEntity> getEntitiesMap() {
        return mEntities;
    }
}
