package game.map;

import game.main.MainGame;
import lib.AbstractGame;
import lib.animation.Direction;
import lib.map.AbstractTile;

import java.awt.*;
import java.io.IOException;

public class Plant extends AbstractTile {
    public Plant(AbstractGame context, int x, int y) {
        super(context, x, y);
    }

    @Override
    public void updateHitbox(Rectangle hitbox) {
        hitbox.setBounds(worldX, (int) (worldY+ MainGame.sDefaultTileSize.height/1.8), width, height);
    }

    @Override
    public R_Config initialConfig() {
        return new R_Config(new Rectangle(new Point(), MainGame.sDefaultTileSize), true, true);
    }

    @Override
    protected Drawer createDrawer() {
        Drawer drawer=new Drawer(this) {
            @Override
            protected void drawEntity(Graphics2D graphics) {
                defaultDraw(graphics);
            }
        };
        try {
            drawer.loadSprites("/game/tiles", Direction.NONE, "plant.png");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return drawer;
    }
}
