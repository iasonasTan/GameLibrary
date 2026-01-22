package lib.entity;

import lib.AbstractGame;

import java.util.*;

/**
 * Class manages entities of type T.
 * @param <T> type of entities that will be managed.
 */
public class EntityManager<T extends AbstractEntity> extends ArrayList<T> {
    /**
     * Context as AbstractGame.
     */
    protected final AbstractGame context;

    /**
     * Context constructor.
     * @param context this context.
     */
    public EntityManager (AbstractGame context) {
        this.context = context;
    }

    /**
     * Checks if the given {@code entity} collides with one of the containing entities.
     * @param abstractEntity entity to check.
     * @return {@code true} if given entity collides with one of the containing entities, {@code false} otherwise.
     */
    public final boolean collides(AbstractEntity abstractEntity) {
        for(T entity: this) {
            if(entity.collides(abstractEntity))
                return true;
        }
        return false;
    }

    /**
     * Returns an {@link java.util.Optional} containing the entity that collides with the given entity.
     * @param abstractEntity entity to check.
     * @return Entity that collides the given entity inside an {@link java.util.Optional}, {@code Optional.empty()} otherwise.
     */
    public final Optional<T> collider(AbstractEntity abstractEntity) {
        for(T entity: this) {
            if(entity.collides(abstractEntity))
                return Optional.of(entity);
        }
        return Optional.empty();
    }

    /**
     * Updates all containing entities and removes dead ones.
     */
    public void update() {
        Iterator<T> iter=iterator();
        while(iter.hasNext()) {
            T t=iter.next();
            t.update();
            if(!t.isAlive()) {
                iter.remove();
            }
        }
    }

    /**
     * Moving all entities.
     * @param stepsH steps to move each entity horizontally.
     * @param stepsV steps to move each entity vertically.
     */
    public void move(int stepsH, int stepsV) {
        forEach(e -> e.unsafeMove(stepsH, stepsV));
    }

    /**
     * Returns the number of entities collides the given entity at the same time.
     * @param abstractEntity entity to check.
     * @return number of colliders.
     */
    public int colliders_n(AbstractEntity abstractEntity) {
        int out=0;
        for (T t: this) {
            if(t.collides(abstractEntity))
                out++;
        }
        return out;
    }

    /**
     * Returns the closest entity to the given entity.
     * And casts it to given class.
     * @param entity entity to find the closest entity.
     * @param clazz class to cast before return.
     * @return returns the closes entity to the given entity cast to given type.
     * @param <C> class to cast the output.
     */
    public final <C extends T> C nearest(AbstractEntity entity, Class<C> clazz) {
        T nearest=null;
        int minDistance=Integer.MAX_VALUE;
        for (T e: this) {
            int distance = e.distance(entity);
            if (distance < minDistance) {
                minDistance = distance;
                nearest = e;
            }
        }
        return clazz.cast(nearest);
    }

}
