package game.main;

import game.entity.Player;
import game.map.MainMapHandler;
import lib.AbstractGame;
import lib.entity.AbstractEntity;
import lib.entity.AbstractPlayer;
import lib.event.FunctionalListener;
import lib.event.KeyListener;
import lib.map.AbstractMapHandler;
import lib.view.AbstractGameScreen;

import java.awt.*;
import java.awt.event.KeyEvent;

public class MainGame extends AbstractGame {
    public static Dimension sDefaultTileSize;

    public MainGame() {
        super();
        setFPS(70);
        // DEBUG LISTENERS
        keyHandler.addListener(KeyEvent.VK_F1, (FunctionalListener) p -> {
            if(p) AbstractEntity.Drawer.sDrawHitbox=!AbstractEntity.Drawer.sDrawHitbox;
        });
        System.out.println("[DEBUG] New game object created.");
    }

    @Override
    protected AbstractPlayer createPlayer() {
        return new Player(this);
    }

    @Override
    protected AbstractMapHandler createMapHandler() {
        return new MainMapHandler(this);
    }

    @Override
    protected KeyListener createKeyHandler() {
        return new KeyListener();
    }

    @Override
    protected AbstractGameScreen createGameScreen() {
        AbstractGameScreen ags=new MainGameScreen(this);
        final int TILES_PER_COL=13;
        int size=ags.screenSize.height/TILES_PER_COL;
        sDefaultTileSize =new Dimension(size, size);
        return ags;
    }
}
