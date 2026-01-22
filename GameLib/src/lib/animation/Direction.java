package lib.animation;

/**
 * Direction of an entity.
 * Used in entity and animation.
 */
public enum Direction {
    LEFT,
    RIGHT,
    NONE;

    /**
     * Gives the opposite direction of this.
     * @return returns the opposite direction of this.
     */
    public Direction opposite() {
        return switch(this) {
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
            case NONE -> NONE;
        };
    }
}
