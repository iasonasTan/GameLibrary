package game.entity;

import lib.AbstractGame;
import lib.animation.Direction;
import lib.entity.AbstractEntity;

import java.awt.*;
import java.io.IOException;

public class Projectile extends AbstractEntity {
    public Projectile(AbstractGame context, Direction direction, AbstractEntity parent) {
        super(context);
        if(direction==Direction.NONE)
            throw new IllegalArgumentException("Cannot create a not movable entity");
        setDirection(direction);
        worldX=parent.getWorldX()+parent.getWidth()/2;
        worldY=parent.getWorldY()+parent.getHeight()/2;
        setDefaultSpeed(15);
    }

    @Override
    public void update() {
        super.update();
        // move right or left, depending on the current direction.
        unsafeMove(getCurrentSpeed()*(getDirection()==Direction.LEFT?-1:1), 0);
        // check if collides with any tile. if yes, remove tile and self.
        context.map.collider(this).ifPresent(c -> {
            kill();
            c.kill();
        });
        // check if collides with any entity, if yes damage entity and kill self.
        context.forEachEntity(e -> {
            if(e.collides(this)) {
                kill();
                e.damage(getDirection());
            }
        });
        // if projectile is outside of view, remove it.
        if(worldX<0||worldX>context.screen.screenSize.width) {
            kill();
        }
    }

    @Override
    protected Direction currentDirection() {
        return getDirection();
    }

    @Override
    public void updateHitbox(Rectangle hitbox) {
        hitbox.setBounds(worldX, worldY, width, height);
    }

    @Override
    public R_Config initialConfig() {
        return new R_Config(new Rectangle(0, 0, 20, 10), true, true);
    }

    @Override
    protected Drawer createDrawer() {
        return new ProjectileDrawer(this);
    }

    class ProjectileDrawer extends Drawer {
        public ProjectileDrawer (Projectile p) {
            super(p);
            try {
                loadSprites("/game/entities/projectile", Direction.RIGHT, "projectile.png");
                loadSprites("/game/entities/projectile", Direction.LEFT, "projectile_left.png");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        @Override
        protected void drawEntity(Graphics2D graphics) {
            defaultDraw(graphics);
        }
    }
}
