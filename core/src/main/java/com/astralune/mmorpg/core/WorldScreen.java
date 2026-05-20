package com.astralune.mmorpg.core;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Touchpad;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import java.util.Random;

public class WorldScreen extends ScreenAdapter {
    private static final int WORLD_W = 72;
    private static final int WORLD_H = 72;
    private static final int TILE = 16;
    private static final float UNIT = 1f;
    private static final float PLAYER_SPEED = 5f;
    private static final float BASE_WORLD_VIEWPORT_HEIGHT = 11f;
    private static final float A23_ASPECT_RATIO = 2408f / 1080f;
    private static final int DIR_UP = 0;
    private static final int DIR_SIDE = 1;
    private static final int DIR_DOWN = 2;
    private static final float ATTACK_RANGE = 1.75f;
    private static final float TREE_CHOP_RANGE = 1.15f;

    private final SpriteBatch batch = new SpriteBatch();
    private final OrthographicCamera camera = new OrthographicCamera();
    private final Stage uiStage = new Stage(new ScreenViewport());
    private final BitmapFont font = new BitmapFont();
    private final Random rng = new Random(6722L);
    private final int[][] world = new int[WORLD_H][WORLD_W];
    private final Array<Prop> props = new Array<>();
    private final Array<TreeProp> trees = new Array<>();
    private final Array<RockProp> rocks = new Array<>();
    private final Array<BushProp> bushes = new Array<>();
    private final Array<Enemy> enemies = new Array<>();
    private final Vector2 player = new Vector2(WORLD_W * 0.5f, WORLD_H * 0.5f);
    private final Vector2 playerVelocity = new Vector2();

    private Texture dungeon;
    private Texture playerSheetTexture;
    private Texture propTexture;
    private Texture tree1Texture;
    private Texture tree2Texture;
    private Texture tree3Texture;
    private Texture rock1Texture;
    private Texture rock2Texture;
    private Texture rock3Texture;
    private Texture bush1Texture;
    private Texture bush2Texture;
    private Texture bush3Texture;
    private TextureRegion[][] dungeonTiles;
    private TextureRegion[][] playerSheet;
    private TextureRegion playerFrame;
    private Texture joystickBgTexture;
    private Texture joystickKnobTexture;
    private Texture attackButtonTexture;
    private Texture inventoryButtonTexture;
    private Texture craftButtonTexture;
    private Texture hudPanelTexture;
    private Texture bubbleComponentTexture;
    private Texture coinIconTexture;
    private Texture axeIconTexture;
    private Texture swordIconTexture;
    private Texture armorIconTexture;
    private Texture backpackIconTexture;
    private Texture hammerIconTexture;
    private Texture potionIconTexture;
    private Touchpad touchpad;
    private ImageButton attackButton;
    private ImageButton inventoryButton;
    private ImageButton craftButton;
    private boolean inventoryOpen;
    private boolean craftingOpen;
    private int coin = 25;
    private int crystal = 0;
    private int wood = 0;
    private int stone = 0;
    private int fiber = 0;
    private int relic = 0;
    private int essence = 0;
    private int potion = 0;
    private int weapon = 0;
    private int armor = 0;
    private int playerHp = 100;
    private float animTime = 0f;
    private float attackCooldown = 0f;
    private int facingDirection = DIR_DOWN;
    private float facingSideScaleX = 1f;
    private float hudLeft = 18f;
    private float hudTop = 18f;
    private float hudLine = 18f;
    private float hudPanelWidth = 520f;
    private float hudPanelHeight = 130f;
    private final Vector3 bubbleWorldPos = new Vector3();
    private String bubbleText = "";
    private float bubbleTimer = 0f;
    private String info = "Attack, gather, and craft gear.";

    @Override
    public void show() {
        loadAssets();
        generateWorld();
        spawnProps();
        spawnTrees();
        spawnRocks();
        spawnBushes();
        spawnEnemies();
        createUi();
        Gdx.input.setInputProcessor(uiStage);
        Gdx.input.setCatchKey(Input.Keys.BACK, true);
        applyResponsiveLayout(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
    }

    private void loadAssets() {
        dungeon = new Texture(Gdx.files.internal("open_assets/maps/mushroom_village_tiles.png"));
        playerSheetTexture = new Texture(Gdx.files.internal("open_assets/top_down_character_v4.png"));
        propTexture = new Texture(Gdx.files.internal("open_assets/jar_v2.png"));
        tree1Texture = new Texture(Gdx.files.internal("open_assets/trees/tree1.png"));
        tree2Texture = new Texture(Gdx.files.internal("open_assets/trees/tree2.png"));
        tree3Texture = new Texture(Gdx.files.internal("open_assets/trees/tree3.png"));
        rock1Texture = new Texture(Gdx.files.internal("open_assets/rocks/rock1.png"));
        rock2Texture = new Texture(Gdx.files.internal("open_assets/rocks/rock2.png"));
        rock3Texture = new Texture(Gdx.files.internal("open_assets/rocks/rock3.png"));
        bush1Texture = new Texture(Gdx.files.internal("open_assets/bushes/bush1.png"));
        bush2Texture = new Texture(Gdx.files.internal("open_assets/bushes/bush2.png"));
        bush3Texture = new Texture(Gdx.files.internal("open_assets/bushes/bush3.png"));
        dungeonTiles = TextureRegion.split(dungeon, TILE, TILE);
        playerSheet = TextureRegion.split(playerSheetTexture, 32, 32);
        playerFrame = playerSheet[0][0];
        font.getData().setScale(1.0f);
        hudPanelTexture = makeSolidTexture(new Color(0.03f, 0.04f, 0.08f, 0.72f));
        bubbleComponentTexture = buildBubbleTextureFromSheet("open_assets/ui/bubble_chat_sheet.jpg");
        coinIconTexture = new Texture(Gdx.files.internal("open_assets/icons/coin.png"));
        axeIconTexture = new Texture(Gdx.files.internal("open_assets/icons/axe.png"));
        swordIconTexture = new Texture(Gdx.files.internal("open_assets/icons/sword.png"));
        armorIconTexture = new Texture(Gdx.files.internal("open_assets/icons/armor.png"));
        backpackIconTexture = new Texture(Gdx.files.internal("open_assets/icons/backpack.png"));
        hammerIconTexture = new Texture(Gdx.files.internal("open_assets/icons/hammer.png"));
        potionIconTexture = new Texture(Gdx.files.internal("open_assets/icons/potion.png"));
        dungeon.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        playerSheetTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        propTexture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        tree1Texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        tree2Texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        tree3Texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        rock1Texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        rock2Texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        rock3Texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        bush1Texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        bush2Texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        bush3Texture.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        bubbleComponentTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        coinIconTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        axeIconTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        swordIconTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        armorIconTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        backpackIconTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        hammerIconTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        potionIconTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
    }

    private void generateWorld() {
        // Base grass.
        for (int y = 0; y < WORLD_H; y++) {
            for (int x = 0; x < WORLD_W; x++) {
                world[y][x] = 0;
            }
        }

        // Blocked border.
        for (int x = 0; x < WORLD_W; x++) {
            world[0][x] = 1;
            world[WORLD_H - 1][x] = 1;
        }
        for (int y = 0; y < WORLD_H; y++) {
            world[y][0] = 1;
            world[y][WORLD_W - 1] = 1;
        }

        // Central roads/plaza.
        fillRect(2, 34, WORLD_W - 3, 36, 2);
        fillRect(35, 2, 37, WORLD_H - 3, 2);
        fillRect(30, 30, 42, 40, 2);

        // Diagonal roads.
        for (int i = 0; i < 22; i++) {
            fillRect(8 + i, 58 - i, 9 + i, 59 - i, 2);
            fillRect(62 - i, 11 + i, 63 - i, 12 + i, 2);
        }

        // Cliffs around edges to shape a handcrafted map.
        for (int x = 4; x < WORLD_W - 4; x++) {
            int northRidge = 61 + MathUtils.floor(MathUtils.sinDeg(x * 13f) * 2f);
            int southRidge = 10 + MathUtils.floor(MathUtils.cosDeg(x * 10f) * 2f);
            fillRect(x, northRidge, x, WORLD_H - 2, 1);
            fillRect(x, 1, x, southRidge, 1);
        }

        // Ruins/obstacles.
        fillRect(11, 22, 15, 27, 1);
        fillRect(54, 43, 59, 48, 1);
        fillRect(22, 52, 25, 56, 1);
        fillRect(46, 16, 50, 20, 1);

        // Ensure start tile is clear.
        player.set(WORLD_W * 0.5f, WORLD_H * 0.5f);
        fillRect((int) player.x - 1, (int) player.y - 1, (int) player.x + 1, (int) player.y + 1, 2);
    }

    private void spawnProps() {
        props.clear();
        for (int i = 0; i < 58; i++) {
            int x = 2 + rng.nextInt(WORLD_W - 4);
            int y = 2 + rng.nextInt(WORLD_H - 4);
            if (world[y][x] != 1 && !isNearRoad(x, y, 0)) {
                props.add(new Prop(x + 0.2f, y + 0.1f));
            }
        }
    }

    private void spawnTrees() {
        trees.clear();
        for (int y = 15; y < WORLD_H - 10; y += 2) {
            for (int x = 4; x < WORLD_W - 4; x += 2) {
                boolean northForest = y > 45;
                boolean westForest = x < 18 && y > 16 && y < 48;
                boolean eastForest = x > 54 && y > 18 && y < 56;
                if (!(northForest || westForest || eastForest)) {
                    continue;
                }
                if (world[y][x] != 0 || isNearRoad(x, y, 1) || nearPlayer(x, y, 5f)) {
                    continue;
                }
                if (rng.nextInt(100) < 48) {
                    int type = rng.nextInt(3);
                    float scale = type == 0 ? 1.35f : 1.02f + rng.nextFloat() * 0.12f;
                    boolean choppable = rng.nextInt(100) < 52;
                    trees.add(new TreeProp(x + 0.12f, y - 0.05f, type, scale, choppable));
                }
            }
        }
    }

    private void spawnRocks() {
        rocks.clear();
        for (int y = 3; y < WORLD_H - 3; y++) {
            for (int x = 3; x < WORLD_W - 3; x++) {
                if (world[y][x] != 0 || nearPlayer(x, y, 4f)) {
                    continue;
                }
                boolean cliffEdge = isNearBlockedTile(x, y, 1);
                boolean roadSide = isNearRoad(x, y, 1) && !isNearRoad(x, y, 0);
                if (!(cliffEdge || roadSide)) {
                    continue;
                }
                if (rng.nextInt(100) < 14) {
                    int type = rng.nextInt(3);
                    float scale = 0.48f + rng.nextFloat() * 0.16f;
                    rocks.add(new RockProp(x + 0.5f, y + 0.14f, type, scale));
                }
            }
        }
    }

    private void spawnBushes() {
        bushes.clear();
        for (int y = 3; y < WORLD_H - 3; y++) {
            for (int x = 3; x < WORLD_W - 3; x++) {
                if (world[y][x] == 1 || nearPlayer(x, y, 3f)) {
                    continue;
                }
                boolean byRoad = isNearRoad(x, y, 1);
                boolean byTrees = isNearTreeZone(x, y);
                if (!(byRoad || byTrees)) {
                    continue;
                }
                if (rng.nextInt(100) < 18) {
                    int type = rng.nextInt(3);
                    float scale = 0.42f + rng.nextFloat() * 0.14f;
                    bushes.add(new BushProp(x + 0.5f, y + 0.12f, type, scale));
                }
            }
        }
    }

    private void spawnEnemies() {
        enemies.clear();
        for (int i = 0; i < 12; i++) {
            int x = 4 + rng.nextInt(WORLD_W - 8);
            int y = 4 + rng.nextInt(WORLD_H - 8);
            if (world[y][x] == 1 || nearPlayer(x, y, 8f)) {
                continue;
            }
            enemies.add(new Enemy(x + 0.5f, y + 0.45f));
        }
    }

    private void fillRect(int x0, int y0, int x1, int y1, int tile) {
        int minX = Math.max(0, Math.min(x0, x1));
        int minY = Math.max(0, Math.min(y0, y1));
        int maxX = Math.min(WORLD_W - 1, Math.max(x0, x1));
        int maxY = Math.min(WORLD_H - 1, Math.max(y0, y1));
        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                world[y][x] = tile;
            }
        }
    }

    private boolean nearPlayer(int x, int y, float radius) {
        return Vector2.dst2(x, y, player.x, player.y) <= radius * radius;
    }

    private boolean isNearRoad(int x, int y, int radius) {
        for (int oy = -radius; oy <= radius; oy++) {
            for (int ox = -radius; ox <= radius; ox++) {
                int tx = x + ox;
                int ty = y + oy;
                if (tx < 0 || ty < 0 || tx >= WORLD_W || ty >= WORLD_H) {
                    continue;
                }
                if (world[ty][tx] == 2) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isNearBlockedTile(int x, int y, int radius) {
        for (int oy = -radius; oy <= radius; oy++) {
            for (int ox = -radius; ox <= radius; ox++) {
                int tx = x + ox;
                int ty = y + oy;
                if (tx < 0 || ty < 0 || tx >= WORLD_W || ty >= WORLD_H) {
                    continue;
                }
                if (world[ty][tx] == 1) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isNearTreeZone(int x, int y) {
        return y > 42 || (x < 20 && y > 14 && y < 50) || (x > 52 && y > 16 && y < 58);
    }

    private void createUi() {
        joystickBgTexture = makeCircleTexture(256, new Color(0.2f, 0.2f, 0.24f, 0.58f));
        joystickKnobTexture = makeCircleTexture(120, new Color(0.95f, 0.95f, 1f, 0.9f));
        Touchpad.TouchpadStyle touchpadStyle = new Touchpad.TouchpadStyle();
        touchpadStyle.background = new TextureRegionDrawable(new TextureRegion(joystickBgTexture));
        touchpadStyle.knob = new TextureRegionDrawable(new TextureRegion(joystickKnobTexture));

        touchpad = new Touchpad(12f, touchpadStyle);
        touchpad.setTouchable(Touchable.enabled);

        attackButtonTexture = makeActionTexture(128, 128, new Color(0.73f, 0.24f, 0.26f, 0.95f), 0);
        inventoryButtonTexture = makeActionTexture(128, 128, new Color(0.23f, 0.40f, 0.76f, 0.95f), 1);
        craftButtonTexture = makeActionTexture(128, 128, new Color(0.74f, 0.50f, 0.16f, 0.95f), 2);
        attackButton = new ImageButton(new TextureRegionDrawable(new TextureRegion(attackButtonTexture)));
        inventoryButton = new ImageButton(new TextureRegionDrawable(new TextureRegion(inventoryButtonTexture)));
        craftButton = new ImageButton(new TextureRegionDrawable(new TextureRegion(craftButtonTexture)));

        attackButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                performAttack();
            }
        });
        inventoryButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                inventoryOpen = !inventoryOpen;
                if (inventoryOpen) {
                    craftingOpen = false;
                }
            }
        });
        craftButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!craftingOpen) {
                    craftingOpen = true;
                    inventoryOpen = false;
                    info = "Crafting: tap hammer lagi untuk craft potion.";
                } else {
                    craftPotion();
                }
            }
        });

        uiStage.addActor(touchpad);
        uiStage.addActor(attackButton);
        uiStage.addActor(craftButton);
        uiStage.addActor(inventoryButton);
    }

    private void applyResponsiveLayout(int width, int height) {
        camera.viewportHeight = BASE_WORLD_VIEWPORT_HEIGHT;
        camera.viewportWidth = BASE_WORLD_VIEWPORT_HEIGHT * ((float) width / (float) height);
        camera.update();
        if (touchpad == null || attackButton == null || inventoryButton == null || craftButton == null) {
            return;
        }

        float shortEdge = Math.min(width, height);
        float longEdge = Math.max(width, height);
        float uiScale = MathUtils.clamp(shortEdge / 1080f, 0.95f, 1.35f);
        float aspect = longEdge / shortEdge;
        float aspectScale = MathUtils.clamp(aspect / A23_ASPECT_RATIO, 0.92f, 1.08f);
        float controlScale = uiScale * aspectScale;

        float joystickSize = MathUtils.clamp(232f * controlScale, 210f, 340f);
        float buttonSize = MathUtils.clamp(112f * controlScale, 96f, 160f);
        float margin = MathUtils.clamp(24f * uiScale, 20f, 44f);
        float buttonGap = MathUtils.clamp(14f * uiScale, 10f, 24f);

        touchpad.setBounds(margin, margin, joystickSize, joystickSize);
        inventoryButton.setBounds(width - margin - buttonSize, margin, buttonSize, buttonSize);
        craftButton.setBounds(width - margin - (buttonSize * 2f) - buttonGap, margin, buttonSize, buttonSize);
        attackButton.setBounds(width - margin - (buttonSize * 3f) - buttonGap * 2f, margin, buttonSize, buttonSize);

        float fontScale = MathUtils.clamp(1.55f * uiScale, 1.45f, 2.1f);
        font.getData().setScale(fontScale);
        hudLeft = margin;
        hudTop = height - margin * 0.7f;
        hudLine = Math.max(34f * uiScale, font.getLineHeight() + 10f);
        hudPanelWidth = Math.min(width * 0.9f, 980f * uiScale);
        hudPanelHeight = Math.max(hudLine * 6.5f, 180f * uiScale);
    }

    private Texture makeCircleTexture(int size, Color color) {
        Pixmap p = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        p.setColor(0, 0, 0, 0);
        p.fill();
        p.setColor(color);
        p.fillCircle(size / 2, size / 2, size / 2 - 2);
        Texture t = new Texture(p);
        p.dispose();
        return t;
    }

    private Texture makeActionTexture(int w, int h, Color color, int iconType) {
        Pixmap p = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        p.setColor(0, 0, 0, 0);
        p.fill();
        p.setColor(color);
        p.fillCircle(w / 2, h / 2, Math.min(w, h) / 2 - 2);
        p.setColor(1f, 1f, 1f, 1f);
        if (iconType == 0) {
            // Attack icon (sword)
            p.fillRectangle(w / 2 - 5, h / 2 - 30, 10, 38);
            p.fillRectangle(w / 2 - 14, h / 2 + 8, 28, 8);
            p.fillTriangle(w / 2 - 5, h / 2 - 30, w / 2 + 5, h / 2 - 30, w / 2, h / 2 - 44);
        } else if (iconType == 1) {
            // Inventory icon (bag)
            p.fillRectangle(w / 2 - 22, h / 2 - 8, 44, 34);
            p.fillRectangle(w / 2 - 14, h / 2 - 18, 28, 10);
            p.setColor(color);
            p.fillRectangle(w / 2 - 7, h / 2 + 4, 14, 8);
        } else {
            // Craft icon (hammer)
            p.fillRectangle(w / 2 - 6, h / 2 - 26, 12, 40);
            p.fillRectangle(w / 2 - 24, h / 2 - 32, 34, 12);
            p.fillRectangle(w / 2 + 8, h / 2 - 29, 14, 6);
        }
        Texture t = new Texture(p);
        p.dispose();
        return t;
    }

    private Texture makeSolidTexture(Color color) {
        Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        p.setColor(color);
        p.fill();
        Texture t = new Texture(p);
        p.dispose();
        return t;
    }

    private Texture buildBubbleTextureFromSheet(String path) {
        Pixmap src = new Pixmap(Gdx.files.internal(path));
        int sheetW = src.getWidth();
        int sheetH = src.getHeight();

        // Crop top-middle bubble from the provided component sheet.
        int cropX = sheetW / 6;
        int cropY = sheetH / 28;
        int cropW = sheetW / 3;
        int cropH = sheetH / 3;

        Pixmap out = new Pixmap(cropW, cropH, Pixmap.Format.RGBA8888);
        out.drawPixmap(src, 0, 0, cropX, cropY, cropW, cropH);

        int key = src.getPixel(0, 0);
        int keyR = (key >>> 24) & 0xFF;
        int keyG = (key >>> 16) & 0xFF;
        int keyB = (key >>> 8) & 0xFF;

        // Chroma-key remove blue background from source sheet.
        for (int y = 0; y < cropH; y++) {
            for (int x = 0; x < cropW; x++) {
                int c = out.getPixel(x, y);
                int r = (c >>> 24) & 0xFF;
                int g = (c >>> 16) & 0xFF;
                int b = (c >>> 8) & 0xFF;
                boolean nearKey = Math.abs(r - keyR) <= 18
                        && Math.abs(g - keyG) <= 18
                        && Math.abs(b - keyB) <= 18;
                if (nearKey) {
                    out.drawPixel(x, y, 0x00000000);
                }
            }
        }

        Texture bubble = new Texture(out);
        src.dispose();
        out.dispose();
        return bubble;
    }

    private void performAttack() {
        if (attackCooldown > 0f) {
            return;
        }
        attackCooldown = 0.26f;

        // Priority: chopping tree if player is close to trunk area.
        TreeProp tree = findNearestTreeInChopRange();
        if (tree != null) {
            if (!tree.choppable) {
                bubbleText = "Pohon ini tidak boleh ditebang";
                bubbleTimer = 1.8f;
                info = "Pohon ini tidak boleh ditebang.";
                return;
            }
            tree.active = false; // Removed permanently; no respawn logic in runtime.
            wood += 2 + rng.nextInt(2);
            info = "Menebang berhasil. +wood";
            return;
        }

        for (Enemy enemy : enemies) {
            if (!enemy.active) {
                continue;
            }
            if (enemy.pos.dst2(player) <= ATTACK_RANGE * ATTACK_RANGE) {
                enemy.hp -= 25 + weapon * 8;
                info = "Hit slime -" + (25 + weapon * 8) + " HP";
                if (enemy.hp <= 0) {
                    enemy.active = false;
                    coin += 8 + rng.nextInt(6);
                    essence += 1 + (rng.nextInt(100) < 35 ? 1 : 0);
                    info = "Slime defeated! +coin +essence";
                }
                return;
            }
        }

        for (Prop prop : props) {
            if (!prop.active) {
                continue;
            }
            float d2 = prop.pos.dst2(player);
            if (d2 <= ATTACK_RANGE * ATTACK_RANGE) {
                prop.active = false;
                coin += 5 + rng.nextInt(7);
                relic += 1;
                crystal += rng.nextInt(100) < 30 ? 1 : 0;
                info = "Looted relic jar. +relic +coin";
                return;
            }
        }
        RockProp rock = findNearestRock();
        if (rock != null) {
            rock.active = false;
            stone += 2 + rng.nextInt(2);
            info = "Mined rock. +stone";
            return;
        }
        BushProp bush = findNearestBush();
        if (bush != null) {
            bush.active = false;
            fiber += 1 + rng.nextInt(2);
            info = "Harvested bush. +fiber";
            return;
        }
        info = "Dekat ke pohon dulu untuk menebang.";
    }

    private TreeProp findNearestTreeInChopRange() {
        TreeProp nearest = null;
        float best = Float.MAX_VALUE;
        for (TreeProp tree : trees) {
            if (!tree.active) {
                continue;
            }
            // Trunk/base point is a bit lower than tree anchor.
            float trunkX = tree.pos.x + 0.08f;
            float trunkY = tree.pos.y + 0.12f;
            float d2 = Vector2.dst2(trunkX, trunkY, player.x, player.y);
            if (d2 <= TREE_CHOP_RANGE * TREE_CHOP_RANGE && d2 < best) {
                best = d2;
                nearest = tree;
            }
        }
        return nearest;
    }

    private RockProp findNearestRock() {
        for (RockProp rock : rocks) {
            if (rock.active && rock.pos.dst2(player) <= ATTACK_RANGE * ATTACK_RANGE) {
                return rock;
            }
        }
        return null;
    }

    private BushProp findNearestBush() {
        for (BushProp bush : bushes) {
            if (bush.active && bush.pos.dst2(player) <= ATTACK_RANGE * ATTACK_RANGE) {
                return bush;
            }
        }
        return null;
    }

    private void craftPotion() {
        if (fiber >= 2 && essence >= 1) {
            fiber -= 2;
            essence -= 1;
            potion += 1;
            info = "Crafted: Potion x1";
            return;
        }
        if (wood >= 4 && stone >= 3) {
            wood -= 4;
            stone -= 3;
            weapon += 1;
            info = "Crafted: Blade upgrade +" + weapon;
            return;
        }
        if (wood >= 5 && stone >= 4 && relic >= 1) {
            wood -= 5;
            stone -= 4;
            relic -= 1;
            armor += 1;
            info = "Crafted: Armor upgrade +" + armor;
            return;
        }
        info = "Need mats: potion(2 fiber+1 essence) / blade(4 wood+3 stone) / armor(5 wood+4 stone+1 relic).";
    }

    private void update(float delta) {
        attackCooldown = Math.max(0f, attackCooldown - delta);
        bubbleTimer = Math.max(0f, bubbleTimer - delta);
        if (Gdx.input.isKeyJustPressed(Input.Keys.BACK)) {
            inventoryOpen = !inventoryOpen;
            craftingOpen = false;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            performAttack();
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.C)) {
            craftingOpen = !craftingOpen;
            inventoryOpen = false;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.I)) {
            inventoryOpen = !inventoryOpen;
            craftingOpen = false;
        }
        float dx = touchpad.getKnobPercentX();
        float dy = touchpad.getKnobPercentY();
        playerVelocity.set(dx, dy);
        if (playerVelocity.len2() > 1f) {
            playerVelocity.nor();
        }
        boolean moving = playerVelocity.len2() > 0.01f;
        if (moving) {
            animTime += delta * 10f;
            if (Math.abs(dx) > Math.abs(dy)) {
                facingDirection = DIR_SIDE;
                facingSideScaleX = dx >= 0 ? 1f : -1f;
            } else {
                facingDirection = dy >= 0 ? DIR_UP : DIR_DOWN;
            }
        }
        if (moving) {
            int row = facingDirection == DIR_UP ? 3 : (facingDirection == DIR_SIDE ? 5 : 1);
            int frame = ((int) animTime) % 4;
            playerFrame = playerSheet[row][frame];
        } else {
            int row = facingDirection == DIR_UP ? 2 : (facingDirection == DIR_SIDE ? 4 : 0);
            playerFrame = playerSheet[row][0];
        }

        float nx = player.x + playerVelocity.x * PLAYER_SPEED * delta;
        float ny = player.y + playerVelocity.y * PLAYER_SPEED * delta;
        if (!isBlocked(nx, player.y)) {
            player.x = nx;
        }
        if (!isBlocked(player.x, ny)) {
            player.y = ny;
        }

        camera.position.set(player.x, player.y, 0);
        camera.update();
        uiStage.act(delta);
    }

    private boolean isBlocked(float x, float y) {
        int tx = MathUtils.floor(x);
        int ty = MathUtils.floor(y);
        if (tx < 0 || ty < 0 || tx >= WORLD_W || ty >= WORLD_H) {
            return true;
        }
        return world[ty][tx] == 1;
    }

    @Override
    public void render(float delta) {
        update(delta);
        ScreenUtils.clear(0.03f, 0.04f, 0.07f, 1f);
        Gdx.gl.glEnable(GL20.GL_BLEND);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        drawWorld();
        drawTreesBehindPlayer();
        drawGroundPropsBehindPlayer();
        drawEnemies();
        drawProps();
        drawPlayer();
        drawGroundPropsInFrontOfPlayer();
        drawTreesInFrontOfPlayer();
        batch.end();

        batch.setProjectionMatrix(uiStage.getCamera().combined);
        batch.begin();
        float panelBottom = hudTop - hudPanelHeight + hudLine * 0.45f;
        batch.setColor(1f, 1f, 1f, 1f);
        batch.draw(hudPanelTexture, hudLeft - 10f, panelBottom, hudPanelWidth, hudPanelHeight);
        float lineY = hudTop;
        drawHudLine("Class: Char V4", hudLeft, lineY);
        lineY -= hudLine;
        drawHudLine("HP: " + playerHp + "  Coin: " + coin + "  Crystal: " + crystal, hudLeft, lineY);
        float statsLineY = lineY;
        lineY -= hudLine;
        drawHudLine("Wood:" + wood + " Stone:" + stone + " Fiber:" + fiber + " Relic:" + relic + " Essence:" + essence, hudLeft, lineY);
        float matsLineY = lineY;
        lineY -= hudLine;
        drawHudLine("Potion:" + potion + " Weapon+:" + weapon + " Armor+:" + armor + "  AttackCD:" + (attackCooldown > 0f ? "ON" : "READY"), hudLeft, lineY);
        float gearLineY = lineY;
        lineY -= hudLine;
        drawHudLine(info, hudLeft, lineY);
        if (inventoryOpen) {
            lineY -= hudLine;
            drawHudLine("[Inventory] Loot: relic x" + relic + ", potion x" + potion + ", essence x" + essence, hudLeft, lineY);
            lineY -= hudLine;
            drawHudLine("Mats: wood x" + wood + ", stone x" + stone + ", fiber x" + fiber, hudLeft, lineY);
        } else if (craftingOpen) {
            lineY -= hudLine;
            drawHudLine("[Craft] Tap hammer: Potion (2 fiber + 1 essence)", hudLeft, lineY);
            lineY -= hudLine;
            drawHudLine("[Craft] Fallback: Blade (4 wood + 3 stone) | Armor (5 wood + 4 stone + 1 relic)", hudLeft, lineY);
        }
        drawItemSummaryIcons(statsLineY, matsLineY, gearLineY);
        drawActionButtonIcons();
        drawPlayerBubbleUi();
        batch.end();

        uiStage.draw();
    }

    private void drawWorld() {
        int minX = Math.max(0, (int) (camera.position.x - camera.viewportWidth / 2) - 2);
        int maxX = Math.min(WORLD_W - 1, (int) (camera.position.x + camera.viewportWidth / 2) + 2);
        int minY = Math.max(0, (int) (camera.position.y - camera.viewportHeight / 2) - 2);
        int maxY = Math.min(WORLD_H - 1, (int) (camera.position.y + camera.viewportHeight / 2) + 2);

        for (int y = minY; y <= maxY; y++) {
            for (int x = minX; x <= maxX; x++) {
                TextureRegion region = tileForType(world[y][x]);
                batch.draw(region, x * UNIT, y * UNIT, UNIT, UNIT);
            }
        }
    }

    private TextureRegion tileForType(int type) {
        if (type == 1) {
            return dungeonTiles[3][6];
        }
        if (type == 2) {
            return dungeonTiles[10][0];
        }
        return dungeonTiles[0][0];
    }

    private void drawProps() {
        for (Prop prop : props) {
            if (!prop.active) {
                continue;
            }
            batch.draw(propTexture, prop.pos.x, prop.pos.y, 0.75f, 0.75f);
        }
    }

    private void drawTreesBehindPlayer() {
        for (TreeProp tree : trees) {
            if (tree.pos.y > player.y) {
                drawTree(tree);
            }
        }
    }

    private void drawTreesInFrontOfPlayer() {
        for (TreeProp tree : trees) {
            if (tree.pos.y <= player.y) {
                drawTree(tree);
            }
        }
    }

    private void drawTree(TreeProp tree) {
        if (!tree.active) {
            return;
        }
        Texture tex = tree.type == 0 ? tree1Texture : (tree.type == 1 ? tree2Texture : tree3Texture);
        float width = (tex.getWidth() / 64f) * tree.scale;
        float height = (tex.getHeight() / 64f) * tree.scale;
        batch.draw(tex, tree.pos.x - width * 0.35f, tree.pos.y - 0.02f, width, height);
    }

    private void drawGroundPropsBehindPlayer() {
        for (RockProp rock : rocks) {
            if (rock.pos.y > player.y) {
                drawRock(rock);
            }
        }
        for (BushProp bush : bushes) {
            if (bush.pos.y > player.y) {
                drawBush(bush);
            }
        }
    }

    private void drawGroundPropsInFrontOfPlayer() {
        for (RockProp rock : rocks) {
            if (rock.pos.y <= player.y) {
                drawRock(rock);
            }
        }
        for (BushProp bush : bushes) {
            if (bush.pos.y <= player.y) {
                drawBush(bush);
            }
        }
    }

    private void drawRock(RockProp rock) {
        if (!rock.active) {
            return;
        }
        Texture tex = rock.type == 0 ? rock1Texture : (rock.type == 1 ? rock2Texture : rock3Texture);
        float width = (tex.getWidth() / 64f) * rock.scale;
        float height = (tex.getHeight() / 64f) * rock.scale;
        batch.draw(tex, rock.pos.x - width * 0.5f, rock.pos.y - height * 0.22f, width, height);
    }

    private void drawBush(BushProp bush) {
        if (!bush.active) {
            return;
        }
        Texture tex = bush.type == 0 ? bush1Texture : (bush.type == 1 ? bush2Texture : bush3Texture);
        float width = (tex.getWidth() / 64f) * bush.scale;
        float height = (tex.getHeight() / 64f) * bush.scale;
        batch.draw(tex, bush.pos.x - width * 0.5f, bush.pos.y - height * 0.24f, width, height);
    }

    private void drawEnemies() {
        for (Enemy enemy : enemies) {
            if (!enemy.active) {
                continue;
            }
            float hpRatio = MathUtils.clamp(enemy.hp / 60f, 0f, 1f);
            Color prev = new Color(batch.getColor());
            batch.setColor(0.58f, 0.92f, 0.44f, 1f);
            batch.draw(playerSheet[6][0], enemy.pos.x - 0.44f, enemy.pos.y - 0.34f, 0.88f, 0.88f);
            batch.setColor(0f, 0f, 0f, 0.85f);
            batch.draw(hudPanelTexture, enemy.pos.x - 0.35f, enemy.pos.y + 0.58f, 0.7f, 0.08f);
            batch.setColor(0.92f, 0.2f, 0.2f, 0.95f);
            batch.draw(hudPanelTexture, enemy.pos.x - 0.35f, enemy.pos.y + 0.58f, 0.7f * hpRatio, 0.08f);
            batch.setColor(prev);
        }
    }

    private void drawPlayer() {
        float drawW = 1.80f;
        float drawX = player.x - 0.90f;
        if (facingDirection == DIR_SIDE) {
            drawW *= facingSideScaleX;
            drawX = facingSideScaleX > 0f ? player.x - 0.90f : player.x + 0.90f;
        }
        batch.draw(playerFrame, drawX, player.y - 0.45f, drawW, 1.80f);
    }

    private void drawHudLine(String text, float x, float y) {
        font.setColor(0f, 0f, 0f, 0.95f);
        font.draw(batch, text, x + 2f, y - 2f);
        font.setColor(1f, 1f, 1f, 1f);
        font.draw(batch, text, x, y);
    }

    private void drawItemSummaryIcons(float statsY, float matsY, float gearY) {
        float size = Math.max(28f, hudLine * 0.74f);
        float x = hudLeft + hudPanelWidth - size - 20f;
        drawUiIcon(coinIconTexture, x, statsY - size + 6f, size);
        drawUiIcon(axeIconTexture, x - (size + 10f), matsY - size + 6f, size);
        drawUiIcon(swordIconTexture, x, gearY - size + 6f, size);
        drawUiIcon(armorIconTexture, x - (size + 10f), gearY - size + 6f, size);
        drawUiIcon(potionIconTexture, x - (size * 2f + 20f), gearY - size + 6f, size);
    }

    private void drawActionButtonIcons() {
        if (attackButton == null || craftButton == null || inventoryButton == null) {
            return;
        }
        drawCenteredIconOnButton(axeIconTexture, attackButton);
        drawCenteredIconOnButton(hammerIconTexture, craftButton);
        drawCenteredIconOnButton(axeIconTexture, inventoryButton);
    }

    private void drawCenteredIconOnButton(Texture icon, ImageButton button) {
        float size = button.getWidth() * 0.52f;
        float x = button.getX() + (button.getWidth() - size) * 0.5f;
        float y = button.getY() + (button.getHeight() - size) * 0.5f;
        drawUiIcon(icon, x, y, size);
    }

    private void drawUiIcon(Texture icon, float x, float y, float size) {
        Color prev = batch.getColor();
        batch.setColor(1f, 1f, 1f, 0.95f);
        batch.draw(icon, x, y, size, size);
        batch.setColor(prev);
    }

    private void drawPlayerBubbleUi() {
        if (bubbleTimer <= 0f || bubbleText.isEmpty()) {
            return;
        }
        bubbleWorldPos.set(player.x, player.y + 1.9f, 0f);
        camera.project(bubbleWorldPos);
        float bubbleW = 440f;
        float bubbleH = bubbleW * ((float) bubbleComponentTexture.getHeight() / (float) bubbleComponentTexture.getWidth());
        float bx = MathUtils.clamp(bubbleWorldPos.x - bubbleW * 0.5f, 12f, Gdx.graphics.getWidth() - bubbleW - 12f);
        float by = MathUtils.clamp(bubbleWorldPos.y + 14f, 12f, Gdx.graphics.getHeight() - bubbleH - 12f);

        batch.setColor(1f, 1f, 1f, 1f);
        batch.draw(bubbleComponentTexture, bx, by, bubbleW, bubbleH);
        font.setColor(0f, 0f, 0f, 0.95f);
        font.draw(batch, bubbleText, bx + 35f, by + bubbleH * 0.63f);
        font.setColor(1f, 1f, 1f, 1f);
        font.draw(batch, bubbleText, bx + 33f, by + bubbleH * 0.65f);
    }

    @Override
    public void resize(int width, int height) {
        uiStage.getViewport().update(width, height, true);
        applyResponsiveLayout(width, height);
    }

    @Override
    public void dispose() {
        batch.dispose();
        uiStage.dispose();
        dungeon.dispose();
        playerSheetTexture.dispose();
        propTexture.dispose();
        tree1Texture.dispose();
        tree2Texture.dispose();
        tree3Texture.dispose();
        rock1Texture.dispose();
        rock2Texture.dispose();
        rock3Texture.dispose();
        bush1Texture.dispose();
        bush2Texture.dispose();
        bush3Texture.dispose();
        joystickBgTexture.dispose();
        joystickKnobTexture.dispose();
        attackButtonTexture.dispose();
        inventoryButtonTexture.dispose();
        craftButtonTexture.dispose();
        hudPanelTexture.dispose();
        bubbleComponentTexture.dispose();
        coinIconTexture.dispose();
        axeIconTexture.dispose();
        swordIconTexture.dispose();
        armorIconTexture.dispose();
        backpackIconTexture.dispose();
        hammerIconTexture.dispose();
        potionIconTexture.dispose();
        font.dispose();
    }

    private static final class Prop {
        final Vector2 pos = new Vector2();
        boolean active = true;

        Prop(float x, float y) {
            pos.set(x, y);
        }
    }

    private static final class TreeProp {
        final Vector2 pos = new Vector2();
        final int type;
        final float scale;
        final boolean choppable;
        boolean active = true;

        TreeProp(float x, float y, int type, float scale, boolean choppable) {
            pos.set(x, y);
            this.type = type;
            this.scale = scale;
            this.choppable = choppable;
        }
    }

    private static final class RockProp {
        final Vector2 pos = new Vector2();
        final int type;
        final float scale;
        boolean active = true;

        RockProp(float x, float y, int type, float scale) {
            pos.set(x, y);
            this.type = type;
            this.scale = scale;
        }
    }

    private static final class BushProp {
        final Vector2 pos = new Vector2();
        final int type;
        final float scale;
        boolean active = true;

        BushProp(float x, float y, int type, float scale) {
            pos.set(x, y);
            this.type = type;
            this.scale = scale;
        }
    }

    private static final class Enemy {
        final Vector2 pos = new Vector2();
        int hp = 60;
        boolean active = true;

        Enemy(float x, float y) {
            pos.set(x, y);
        }
    }
}
