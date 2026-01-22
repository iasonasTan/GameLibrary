package game.map;

import game.main.MainGame;
import lib.AbstractGame;
import lib.animation.Direction;
import lib.map.AbstractTile;

import java.awt.*;
import java.io.IOException;

public class Rock extends AbstractTile {
    public Rock(AbstractGame context, int x, int y) {
        super(context, x, y);
    }

    @Override
    public void updateHitbox(Rectangle hitbox) {
        hitbox.setBounds(worldX, worldY+20, width, height-20);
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
            drawer.loadSprites("/game/tiles", Direction.NONE, "rock.png");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return drawer;
    }
}
