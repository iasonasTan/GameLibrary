package game.main;

import game.entity.Enemy;
import game.entity.Player;
import game.entity.Projectile;
import game.map.Exit;
import game.map.MainTile;
import game.map.Plant;
import game.map.Rock;
import lib.AbstractGame;
import lib.ManifestManager;
import game.components.MainMenu;
import lib.view.LoadingScreen;
import org.xml.sax.SAXException;

import javax.swing.*;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import java.awt.*;
import java.io.File;
import java.io.IOException;

// #realcontext
public class Main {
    public static final Main instance=new Main();
    public final MainMenu menu;
    public final JFrame menuScreen;
    public MainGame game;
    public JFrame gameScreen;

    public Main() {
        menu=new MainMenu();
        menuScreen=menu.getFrame();
        menuScreen.setVisible(true);
    }

    public void saveGame() {
        final AbstractGame game=Main.instance.game;
        if(game!=null&&game.getPlayer(Player.class).isAlive()) {
            try {
                System.out.println("Creating manifest...");
                ManifestManager manifest = new ManifestManager(new File(System.getProperty("user.home") + "/.config/GameManifest.xml"));
                manifest.createManifest(Main.instance.game);
            } catch (ParserConfigurationException | TransformerException ex) {
                throw new RuntimeException(ex);
            }
        } else {
            System.out.println("Manifest didn't saved because game is null or lost.");
        }
    }

    public void exit() {
        menuScreen.dispose();
        if(gameScreen!=null)
            gameScreen.dispose();
        System.exit(0);
    }

    public void showGame(boolean visible) {
        System.out.println("[DEBUG] Setting game as "+(visible?"visible":"hidden"));
        if(!visible) {
            game.stopGameThread();
            game=null;
        }
        menuScreen.setVisible(!visible);
        gameScreen.setVisible(visible);
    }

    public void gameOver(boolean win) {
        JOptionPane.showMessageDialog(gameScreen, "Game Over! "+(win?"you won.":"you lose"));
        showGame(false);
    }

    public static void main(String[] args) {}

    public void startGame(final boolean load) {
        allocateNewGame();
        LoadingScreen loadingScreen=new LoadingScreen("Loading terrain", new Color(48, 89, 63));
        loadingScreen.getFrame().setTitle("Untitled_Game_2");
        loadingScreen.showScreen();
        menuScreen.setVisible(false);
        new Thread(() -> {
            loadMap(load);
            loadingScreen.disposeScreen();
            showGame(true);
            game.startGameThread();
        }).start();
    }

    private void loadMap(boolean load) {
        System.out.println("Loading terrain...");
        if(load) {
            try {
                ManifestManager manifestManager = new ManifestManager(new File(System.getProperty("user.home") + "/.config/GameManifest.xml"));
                manifestManager.addTileCase(MainTile.class.getName(), p -> new MainTile(game, p.x, p.y));
                manifestManager.addTileCase(Rock.class.getName(), p -> new Rock(game, p.x, p.y));
                manifestManager.addTileCase(Exit.class.getName(), p -> new Exit(game, p.x, p.y));
                manifestManager.addTileCase(Plant.class.getName(), p -> new Plant(game, p.x, p.y));
                manifestManager.addEntityCase(Enemy.class.getName(), p -> new Enemy(game, p.x, p.y));
                manifestManager.addEntityCase(Projectile.class.getName(), p -> new Enemy(game, p.x, p.y));
                manifestManager.loadManifest(Main.instance.game);
            } catch (ParserConfigurationException | IOException | SAXException ex) {
                throw new RuntimeException(ex);
            }
        } else {
            game.map.createTerrain();
        }
        System.out.println("Terrain loaded.");
    }

    public void allocateNewGame() {
        System.out.println("[DEBUG] Reallocating new game object into memory...");
        game=new MainGame();
        gameScreen=game.screen.getFrame();
        System.out.println("[DEBUG] Game initialized successfully.");
    }
}

/*
<?xml version="1.0" encoding="UTF-8"?>
<module type="JAVA_MODULE" version="4">
  <component name="NewModuleRootManager" inherit-compiler-output="true">
    <exclude-output />
    <content url="file://$MODULE_DIR$">
      <sourceFolder url="file://$MODULE_DIR$/resources" type="java-resource" />
      <sourceFolder url="file://$MODULE_DIR$/src" isTestSource="false" />
      <sourceFolder url="file://$MODULE_DIR$/game" isTestSource="false" />
      <sourceFolder url="file://$MODULE_DIR$/lib" isTestSource="false" />
    </content>
    <orderEntry type="inheritedJdk" />
    <orderEntry type="sourceFolder" forTests="false" />
    <orderEntry type="module" module-name="GameLib" />
  </component>
</module>
 */