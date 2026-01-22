package game.map;

import game.main.MainGame;
import lib.AbstractGame;
import lib.animation.Direction;
import lib.entity.AbstractEntity;
import lib.map.AbstractTile;

import java.awt.*;

public class MainTile extends AbstractTile {

    public MainTile(AbstractGame context, int x, int y) {
        super(context, x, y);
    }

    @Override
    public void updateHitbox(Rectangle hitbox) {
        hitbox.setBounds(worldX, worldY, width, height);
    }

    @Override
    public R_Config initialConfig() {
        return new R_Config(new Rectangle(new Point(0, 0), MainGame.sDefaultTileSize),true, true);
    }

    @Override
    protected Drawer createDrawer() {
        return new TileDrawer(this);
    }

    private class TileDrawer extends AbstractEntity.Drawer {
        public TileDrawer(MainTile tile) {
            super(tile);
            try {
                loadSprites("/game/tiles", Direction.NONE, "tile1.png");
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        @Override
        protected void drawEntity(Graphics2D graphics) {
            defaultDraw(graphics);
        }
    }
}
