package game.map;

import game.entity.Enemy;
import game.main.MainGame;
import lib.AbstractGame;
import lib.entity.AbstractEntity;
import lib.map.AbstractMapHandler;
import lib.map.AbstractTile;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.List;

public class MainMapHandler extends AbstractMapHandler {
    public MainMapHandler(AbstractGame context) {
        super(context);
    }

    @Override
    public void createTerrain(List<AbstractTile> tiles) {
        InputStream stream=getClass().getResourceAsStream("/game/maps/map1.txt");
        BufferedReader reader=new BufferedReader(new InputStreamReader(stream));
        String line;
        int x=0;
        int y=0;
        try {
            while ((line = reader.readLine()) != null) {
                for (char c : line.toCharArray()) {
                    placeTile(c, x, y);
                    x += MainGame.sDefaultTileSize.width;
                }
                y += MainGame.sDefaultTileSize.height;
                x = 0;
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void placeTile(char c, int x, int y) {
        AbstractTile tile=null;
        switch(c) {
            case '1' -> tile=new MainTile(context, x, y);
            case '2' -> tile=new Rock(context, x, y);
            case '3' -> tile=new Plant(context, x, y);
            case '9' -> tile=new Exit(context, x, y);
            case 'E' -> {
                AbstractEntity entity=new Enemy(context, x, y);
                context.addEntity("ENEMY"+entity.hashCode(), entity);
            }
        }
        if(tile!=null) {
            add(tile);
        }
    }
}
