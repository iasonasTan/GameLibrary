package game.entity;

import game.main.Main;
import game.main.MainGame;
import game.map.Exit;
import lib.animation.Animation;
import lib.animation.Direction;
import lib.entity.AbstractPlayer;
import lib.event.FunctionalListener;
import lib.event.Listener;
import lib.AbstractGame;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.Objects;
import java.util.function.Function;

public class Player extends AbstractPlayer {
    private final Image mShootSpriteLeft, mShootSpriteRight;
    private final Image mRunningSpriteLeft, mRunningSpriteRight;
    private final Image mHeartImage;

    public Player(AbstractGame context) {
        super(context);
        Function<String, Image> service = param -> new ImageIcon(Objects.requireNonNull(getClass().getResource(param))).getImage();
        mShootSpriteLeft=service.apply("/game/entities/player/shooting_left.png");
        mShootSpriteRight=service.apply("/game/entities/player/shooting.png");
        mRunningSpriteLeft=service.apply("/game/entities/player/running1_left.png");
        mRunningSpriteRight=service.apply("/game/entities/player/running1.png");
        mHeartImage=service.apply("/game/heart.png");
        FunctionalListener defaultDash = pressed -> {
            if (pressed)
                dash(3, 500);
        };
        context.keyHandler.addListener(KeyEvent.VK_SHIFT, defaultDash)
                .addListener(KeyEvent.VK_NUMPAD1, defaultDash)
                .addListener(KeyEvent.VK_E, (FunctionalListener) p -> {
                    if(p) attack();
                })
                .addListener(KeyEvent.VK_PAGE_DOWN, (FunctionalListener) p -> {
                    if (p) attack();
                })
        ;
        addEventListener(EventType.DASH, new Listener() {
            @Override
            public void keyDown() {
                // make smaller
                height-=10;
                worldY+=10;
                getDrawer(PlayerDrawer.class).useCustomSprite(getDirection()==Direction.LEFT?
                        mRunningSpriteLeft: mRunningSpriteRight, 500);
            }
            @Override
            public void keyUp() {
                // make bigger
                height=80;
                getDrawer(PlayerDrawer.class).removeCustomSprite();
                context.map.collider(context.getPlayer(Player.class)).ifPresent(
                        c -> worldY=c.getWorldY()-height);
            }
        });
    }

    @Override
    public void updateHitbox(Rectangle hitbox) {
        hitbox.setBounds(worldX+4, worldY+5, width-4*2, height-5);
    }

    @Override
    public void update() {
        super.update();
        if (worldY > context.screen.screenSize.height) {
            kill();
        }
        checkForExit(width/3);
        checkForExit(-width/3);
    }

    @Override
    public void kill() {
        super.kill();
        Main.instance.gameOver(false);
    }

    @Override
    protected Animation createCollisionAnimation() {
        // no animations are supported.
        return null;
    }

    private void checkForExit(int range) {
        unsafeMove(range, 0);
        context.map.collider(this).ifPresent(e -> {
            if (e instanceof Exit) {
                Main.instance.gameOver(true);
            }
        });
        unsafeMove(-range, 0);
    }

    @Override
    public R_Config initialConfig() {
        Dimension screenSize=context.screen.screenSize;
        Dimension size=new Dimension(MainGame.sDefaultTileSize);
        size.height/=3;
        size.height*=4;
        Point cords=new Point(screenSize.width/2-size.width/2, screenSize.height/2-size.height/2);
        return new R_Config(new Rectangle(cords, size), true, false);
    }

    public void attack() {
        Direction direction=getDirection()==Direction.NONE?Direction.RIGHT:getDirection();
        Projectile projectile=new Projectile(context, direction, this);
        getDrawer(PlayerDrawer.class).useCustomSprite(getDirection()==Direction.LEFT?mShootSpriteLeft:mShootSpriteRight, 300);
        context.addEntity("PROJECTILE"+projectile.hashCode(), projectile);
    }

    @Override
    protected Drawer createDrawer() {
        return new PlayerDrawer(this);
    }

    private class PlayerDrawer extends Drawer {
        public PlayerDrawer(Player p) {
            super(p);
            try {
                loadSprites("/game/entities/player", Direction.RIGHT, "walking1.png", "walking2.png", "walking3.png");
                loadSprites("/game/entities/player", Direction.LEFT, "walking1_left.png", "walking2_left.png", "walking3_left.png");
                loadSprites("/game/entities/player", Direction.NONE, "standing.png");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        @Override
        protected void drawEntity(Graphics2D graphics) {
            defaultDraw(graphics);
            int heartWidth=20;
            int heartHeight=20;
            for (int i = 0; i < hp; i++) {
                graphics.drawImage(mHeartImage, worldX+i*heartWidth+2, worldY-heartHeight, heartWidth, heartHeight, null);
            }
        }
    }
}
