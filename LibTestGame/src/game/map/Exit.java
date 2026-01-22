package game.map;

import game.main.Main;
import game.main.MainGame;
import lib.AbstractGame;
import lib.animation.Direction;
import lib.map.AbstractTile;

import java.awt.*;
import java.io.IOException;

public class Exit extends AbstractTile {
    public Exit(AbstractGame context, int worldX, int worldY) {
        super(context, worldX, worldY);
    }

    @Override
    public void updateHitbox(Rectangle hitbox) {
        int gapX=width/3;
        int gapY=height/3;
        hitbox.setBounds(worldX+gapX, worldY+gapY, width-gapX*2, height-gapY*2);
    }

    @Override
    public R_Config initialConfig() {
        return new R_Config(new Rectangle(new Point(), MainGame.sDefaultTileSize), true, true);
    }

    @Override
    public void kill() {
        super.kill();
        Main.instance.gameOver(false);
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
            drawer.loadSprites("/game/tiles", Direction.NONE, "exit.png");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return drawer;
    }
}
