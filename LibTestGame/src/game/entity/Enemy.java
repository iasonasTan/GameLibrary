package game.entity;

import game.main.MainGame;
import lib.entity.AbstractEntity;
import lib.AbstractGame;
import lib.animation.Direction;

import java.awt.*;
import java.io.IOException;

public class Enemy extends AbstractEntity {

    public Enemy(AbstractGame context, int x, int y) {
        super(context);
        worldX=x;
        worldY=y;
    }

    @Override
    public void update() {
        super.update();
        Player player=context.getPlayer(Player.class);
        int stepsH=getCurrentSpeed()*(player.getWorldX()>worldX?1:-1);
        boolean jump = !moveAndCheck(stepsH, 0);
        if(jump)
            jump();
        if (collides(player))
            player.damage(getDirection());
        if(worldY>context.screen.screenSize.height)
            kill();
    }

    @Override
    protected Direction currentDirection() {
        return context.getPlayer(Player.class).getWorldX()<worldX?Direction.LEFT:Direction.NONE;
    }

    @Override
    public void updateHitbox(Rectangle hitbox) {
        hitbox.setBounds(worldX, worldY, width, height);
    }

    @Override
    public R_Config initialConfig() {
        return new R_Config(new Rectangle(new Point(), MainGame.sDefaultTileSize), true, false);
    }

    @Override
    protected Drawer createDrawer() {
        Drawer drawer= new Drawer(this) {
            @Override
            protected void drawEntity(Graphics2D graphics) {
                defaultDraw(graphics);
            }
        };
        try {
            drawer.loadSprites("/game/entities/enemy", Direction.RIGHT, "walking1.png", "walking2.png", "walking3.png");
            drawer.loadSprites("/game/entities/enemy", Direction.LEFT, "walking1_left.png", "walking2_left.png", "walking3_left.png");
            drawer.loadSprites("/game/entities/enemy", Direction.NONE, "standing.png");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return drawer;
    }

}
