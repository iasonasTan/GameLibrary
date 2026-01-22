package lib;

import lib.data.UniqueInsertMap;
import lib.entity.AbstractEntity;
import lib.entity.AbstractPlayer;
import lib.map.AbstractTile;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Handles xml manifest in a file.
 * Manifest saves map state, entities state, and player HP.
 */
public final class ManifestManager {
    /**
     * File to store or read manifest from.
     * @see #loadManifest(AbstractGame)
     * @see #createManifest(AbstractGame)
     */
    private final File mFile;

    /**
     * Stores a key and a function that takes a point and returns an {@link AbstractTile}
     * implementation instance with x and y equal to given point's x and y.
     * @see #addTileCase(String, Function)
     */
    private final UniqueInsertMap<String, Function<Point, AbstractTile>> mTilesMap =new UniqueInsertMap<>();

    /**
     * Stores a key and a function that takes a point and returns an {@link AbstractEntity}
     * implementation instance with x and y equal to given point's x and y.
     * @see #addEntityCase(String, Function) 
     */
    private final UniqueInsertMap<String, Function<Point, AbstractEntity>> mEntitiesMap =new UniqueInsertMap<>();

    /**
     * Constructor makes a new instance of {@code ManifestManager}.
     * @param file file to store and read manifest from.
     */
    public ManifestManager(File file) {
        this.mFile =file;
    }

    /**
     * Adds given name and function to {@link #mTilesMap} so when manifest
     * loader find a tag it knows what instance and subtype to place.
     * @param className class name as string.
     * @param function function returns instance of subtype.
     */
    public void addTileCase(String className, Function<Point, AbstractTile> function) {
        mTilesMap.putPair(className, function);
    }

    /**
     * Adds given name and function to {@link #mEntitiesMap} so when manifest
     * loader find a tag it knows what instance and subtype to place.
     * @param className class name as string.
     * @param function function returns instance of subtype.
     */
    public void addEntityCase(String className, Function<Point, AbstractEntity> function) {
        mEntitiesMap.putPair(className, function);
    }

    /**
     * Loads manifest's contents into memory.
     * @param game game to place loaded things.
     * @throws ParserConfigurationException When parser fails I think.
     * @throws IOException When something happens with IO things.
     * @throws SAXException I don't know, but we don't want it.
     */
    public void loadManifest(AbstractGame game) throws ParserConfigurationException, IOException, SAXException {
        DocumentBuilderFactory factory=DocumentBuilderFactory.newInstance();
        DocumentBuilder builder=factory.newDocumentBuilder();
        Document document=builder.parse(mFile);

        Element root=document.getDocumentElement();
        NodeList nodeList= root.getChildNodes();
        for (int i = 0; i < nodeList.getLength(); i++) {
            if (!(nodeList.item(i) instanceof Element currentElement))
                continue;

            switch (currentElement.getTagName()) {
                case "player" -> loadPlayer(currentElement, game);
                case "entities" -> loadEntities(currentElement, game);
                case "tiles" -> loadTiles(currentElement, game);
            }
        }
    }

    /**
     * Loads tiles from the provided XML element and adds them to the game map.
     * <p>
     * Iterates through known tile types (from {@code mTilesMap}), looks for matching
     * XML elements inside {@code currentElement}, and uses the factory function to
     * create tile instances at the specified {@code worldX} and {@code worldY} coordinates.
     * </p>
     *
     * @param currentElement the XML element containing tile definitions
     * @param game the game instance whose map will receive the loaded tiles
     */
    private void loadTiles(Element currentElement, AbstractGame game) {
        mTilesMap.forEach((typeStr, instanceFunction) -> {
            NodeList tiles = currentElement.getElementsByTagName(typeStr);
            for (int i = 0; i < tiles.getLength(); i++) {
                Element tile = (Element) tiles.item(i);
                int worldX = Integer.parseInt(tile.getAttribute("worldX"));
                int worldY = Integer.parseInt(tile.getAttribute("worldY"));
                AbstractTile tile1 = instanceFunction.apply(new Point(worldX, worldY));
                game.map.add(tile1);
            }
        });
    }

    /**
     * Loads entities from the provided XML element and adds them to the game.
     * <p>
     * Iterates through known entity types (from {@code mEntitiesMap}), looks for matching
     * XML elements inside {@code currentElement}, and uses the factory function to
     * create entity instances at the specified {@code worldX} and {@code worldY} coordinates.
     * </p>
     *
     * @param currentElement the XML element containing entity definitions
     * @param game the game instance whose map will receive the loaded entities
     */
    private void loadEntities(Element currentElement, AbstractGame game) {
        mEntitiesMap.forEach((typeText, getEntityFunction) -> {
            NodeList enemies=currentElement.getElementsByTagName(typeText);
            for (int i = 0; i < enemies.getLength(); i++) {
                Element element=(Element)enemies.item(i);
                int worldX=Integer.parseInt(element.getAttribute("worldX"));
                int worldY=Integer.parseInt(element.getAttribute("worldY"));
                int hp=Integer.parseInt(element.getAttribute("hp"));
                AbstractEntity entity=getEntityFunction.apply(new Point(worldX, worldY-50));
                entity.setHp(hp);
                game.addEntity("enemyFromXML"+element.hashCode(), entity);
            }
        });
    }

    /**
     * Loads player status from given xml element and applies them into player.
     * @param currentElement xml tag containing player status.
     * @param game game containing player.
     */
    private void loadPlayer(Element currentElement, AbstractGame game) {
        AbstractPlayer player=game.getPlayer(AbstractPlayer.class);
        player.setHp(Integer.parseInt(currentElement.getAttribute("hp")));
        player.changeY(-player.getWorldY()); // make y = 0
        player.changeY(Integer.parseInt(currentElement.getAttribute("screenY"))-50); // increase by screenY
    }

    /**
     * Creates a new manifest and stores game status.
     * @param game game to store into xml manifest.
     * @throws ParserConfigurationException I don't know, but we don't want it.
     * @throws TransformerException Also I don't know, but it sounds scary.
     */
    public void createManifest(AbstractGame game) throws ParserConfigurationException, TransformerException {
        DocumentBuilderFactory factory=DocumentBuilderFactory.newInstance();
        DocumentBuilder builder=factory.newDocumentBuilder();
        Document document=builder.newDocument();

        Element rootElement=document.createElement("manifest");
        document.appendChild(rootElement);

        try {
            defineEntities(document, rootElement, game);
            defineMap(document, rootElement, game);

            TransformerFactory transformerFactory=TransformerFactory.newInstance();
            Transformer transformer=transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");

            DOMSource source=new DOMSource(document);
            StreamResult result=new StreamResult(mFile);
            transformer.transform(source, result);

            System.out.println("XML game manifest saved!");
        } catch (NullPointerException e) {
            System.out.println("Failed to create game manifest game==null");
        }
    }

    /*
    TODO STORE PLAYER Y ON MANIFEST
    TODO ADD LOADING SCREEN AND GUI STUFF ON LIB
     */

    /**
     * Stores all tiles into given xml element.
     * @param document document.
     * @param rootElement root element to add subtag.
     * @param game game containing map.
     * @throws NullPointerException null pointer exception if a parameter is null.
     */
    private void defineMap(Document document, Element rootElement, AbstractGame game) throws NullPointerException {
        List<AbstractTile> tiles=game.map;

        Element tilesElement=document.createElement("tiles");
        System.out.println("[DEBUG] Adding tiles element in manifest...");
        rootElement.appendChild(tilesElement);

        for (AbstractTile tile: tiles) {
            String type=tile.getClass().getName();
            int worldX=tile.getWorldX();
            int worldY=tile.getWorldY();
            Element tileElement=document.createElement(type);
            tileElement.setAttribute("worldX", ""+worldX);
            tileElement.setAttribute("worldY", ""+worldY);
            System.out.print("[DEBUG] Adding tile to tiles tag");
            tilesElement.appendChild(tileElement);
        }
        System.out.println();
    }

    /**
     * Defines all entities into a subtag into given root tag.
     * @param document document to edit.
     * @param rootElement root tag to add subtag containing entity info.
     * @param game game containing entities.
     * @throws NullPointerException if something not nullable is null :)
     */
    private void defineEntities(Document document, Element rootElement, AbstractGame game) throws NullPointerException {
        Map<String, AbstractEntity> otherEntities=game.getEntitiesMap();

        Element entitiesElement=document.createElement("entities");
        rootElement.appendChild(entitiesElement);

        Element playerElement=document.createElement("player");
        AbstractPlayer player=game.getPlayer(AbstractPlayer.class);
        playerElement.setAttribute("hp", player.getHp()+"");
        playerElement.setAttribute("screenY", player.getWorldY()+"");
        System.out.println("[DEBUG] Writing player... "+playerElement);
        rootElement.appendChild(playerElement); // important

        otherEntities.forEach((_, otherEntity) -> {
            String typeText=otherEntity.getClass().getName();
            int worldX=otherEntity.getWorldX();
            int worldY= otherEntity.getWorldY();
            int hp=otherEntity.getHp();
            Element entityElement=document.createElement(typeText);
            entityElement.setAttribute("worldX", worldX+"");
            entityElement.setAttribute("worldY", worldY+"");
            entityElement.setAttribute("hp", hp+"");
            System.out.print("[DEBUG] Writing entity "+typeText+"... "+entityElement);
            entitiesElement.appendChild(entityElement);
        });
        System.out.println();
    }
}
