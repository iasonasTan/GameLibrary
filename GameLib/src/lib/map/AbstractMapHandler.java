package lib.map;

import lib.entity.EntityManager;
import lib.AbstractGame;

import java.awt.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.List;

/**
 * Abstract map handler.
 * Manages the map.
 */
public abstract class AbstractMapHandler extends EntityManager<AbstractTile> {

    /**
     * Context constructor.
     * @param context game containing all useful stuff.
     */
    public AbstractMapHandler(AbstractGame context) {
        super(context);
        context.screen.addEntitiesToDraw(this.toArray(new AbstractTile[size()]));
    }

    /**
     * Initializes tiles.
     * Method can be called outside of class.
     */
    public final void createTerrain() {
        createTerrain(this);
    }

    /**
     * Forces the user to create some tiles and add them into the given {@link java.util.List}
     * @param tiles list to add the tiles.
     */
    public abstract void createTerrain(List<AbstractTile> tiles);

    /**
     * Returns the position of the map.
     * If map has no tiles, empty point gets returned.
     * @return point containing x and y of first tile.
     */
    public Point position() {
        if(!isEmpty())
            return getFirst().getPosition();
        return new Point();
    }

    /**
     * Removes one tile that intersects given x and y.
     * @param x x to remove tiles from.
     * @param y y to remove tiles from.
     */
    public void removeTile(int x, int y) {
        Rectangle rectangle=new Rectangle(x-5, y-5, 10, 10);
        for (AbstractTile tile : this) {
            if (tile.getHitbox().intersects(rectangle)) {
                tile.kill();
                break;
            }
        }
    }

    /**
     * Placing a tile of given type in the grid.
     * @param x x to place tile.
     * @param y y to place tile.
     * @param tileClass type of class(must have a constructor of type context, int, int)
     * @throws InvocationTargetException I don't really know... you can avoid it by doing the above thing.
     * @throws InstantiationException I don't really know... you can avoid it by doing the above thing.
     * @throws IllegalAccessException I don't really know... you can avoid it by doing the above thing.
     * @throws NoSuchMethodException I don't really know... you can avoid it by doing the above thing.
     */
    public void placeTile(int x, int y, int tileW, int tileH, Class<? extends AbstractTile> tileClass)
            throws InvocationTargetException, InstantiationException, IllegalAccessException, NoSuchMethodException {
        Constructor<? extends AbstractTile> tileConstructor=tileClass.getConstructor(AbstractGame.class, int.class, int.class);
        Point position=getBlockPosition(x, y, tileW, tileH);
        AbstractTile tile=tileConstructor.newInstance(context, position.x, position.y);
        add(tile);
        System.out.println("Added new tile.");
    }

    /**
     * Calculates the top-left position of the tile block that contains the given screen coordinates.
     * <p>
     * This method maps the screen coordinates ({@code x}, {@code y}) to the corresponding tile-aligned
     * world position based on the current map offset and tile size.
     * </p>
     *
     * @param x the x-coordinate in screen space
     * @param y the y-coordinate in screen space
     * @param tileW the width of a single tile
     * @param tileH the height of a single tile
     * @return a {@link Point} representing the world-space position (top-left corner) of the tile block
     */
    private Point getBlockPosition(int x, int y, int tileW, int tileH) {
        Point worldPos = context.map.position();

        // My logic simplified by ChatGPT
        int blockY = ((y - worldPos.y) / tileH) * tileH + worldPos.y;
        int blockX = ((x - worldPos.x) / tileW) * tileW + worldPos.x;

        return new Point(blockX, blockY);
    }

    // ORIGINAL METHOD
//    private Point getBlockPosition(int mouseX, int mouseY) {
//        int tileW = MainTile.sDefaultTileSize.width;
//        int tileH = MainTile.sDefaultTileSize.height;
//        Point worldPos=context.map.position();
//
//        int blockY=mouseY/tileH*tileH;
//        int blockX=worldPos.x;
//        while(blockX<mouseX) {
//            blockX+=tileW;
//        }
//        blockX-=tileW;
//
//        return new Point(blockX, blockY);
//    }
}
