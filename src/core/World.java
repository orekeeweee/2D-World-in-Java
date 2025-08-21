package core;

import edu.princeton.cs.algs4.StdDraw;
import tileengine.Avatar;
import tileengine.TERenderer;
import tileengine.TETile;
import tileengine.Tileset;
import utils.FileUtils;


import java.awt.*;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;


public class World {
    private static final int WIDTH = 70;
    private static final int HEIGHT = 55;
    private TERenderer ter;
    private static final int BIGFONT = 50;
    private static final int SMALLFONT = 30;
    private static final int SMALLERFONT = 25;
    private Avatar player;
    private TETile[][] board;
    private String savedWolrd = "";
    private String filePath = "save.txt";
    private long seed;
    private boolean render;
    private String input;
    private String moves;
    private boolean lineOfSightEnabled = false;
    int visibleRadius = 8;

    public World() {
        render = true;
        ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);
        StdDraw.enableDoubleBuffering();
    }
    public World(String input) {
        render = false;
        createFile();
        int startIndex = 1;
        int saveIndex = input.indexOf('S');
        int loadIndex = input.indexOf('L');
        if (saveIndex == -1) {
            saveIndex = input.indexOf('s');
            if (saveIndex != -1) {
                seed = Long.parseLong(input.substring(startIndex, saveIndex));
                this.input = input;
                moves = input.substring(saveIndex);
            }
        } else {
            seed = Long.parseLong(input.substring(startIndex, saveIndex));
            this.input = input;
            moves = input.substring(saveIndex + 1);
        }
        if (loadIndex == -1) {
            loadIndex = input.indexOf('l');
            if (loadIndex != -1) {
                moves = input.substring(loadIndex);
            }
        } else {
            moves = input.substring(loadIndex + 1);
        }
    }

    public void gameStart() {
        if (render) {
            showMainMenu();
            while (true) {
                if (StdDraw.hasNextKeyTyped()) {
                    char choice = StdDraw.nextKeyTyped();
                    switch (choice) {
                        default:
                            break;
                        case 'N':
                        case 'n':
                            savedWolrd += "N";
                            seed = askForSeed();
                            savedWolrd += seed;
                            savedWolrd += "S";
                            board = Board.generateWorldWithSeed(seed);
                            avatarShow(board);
                            renderFrame(board);
                            avatarMovement(board);
                            return;
                        case 'L':
                        case 'l':
                            if (!FileUtils.readFile(filePath).isEmpty()) {
                                TETile[][] loadedGame = loadWorld();
                                if (loadedGame != null) {
                                    renderFrame(loadedGame);
                                    avatarMovement(loadedGame);
                                } else {
                                    System.out.println("No saved game found.");
                                }
                            } else {
                                System.exit(0);
                            }
                            break;
                        case 'Q':
                        case 'q':
                            System.exit(0);
                    }
                }
            }
        } else {
            if (input == null) {
                if (!FileUtils.readFile(filePath).isEmpty()) {
                    TETile[][] loadedGame = loadWorld();
                    if (loadedGame != null) {
                        avatarMovement(loadedGame);
                    }
                    board = loadedGame;
                }
            } else if (!(input.indexOf('N') == -1) || !(input.indexOf('n') == -1)) {
                savedWolrd += "N";
                savedWolrd += seed;
                board = Board.generateWorldWithSeed(seed);
                savedWolrd += "S";
                avatarShow(board);
                avatarMovement(board);
            }
        }
    }
    public void avatarMovement(TETile[][] game) {
        if (render) {
            while (true) {
                if (StdDraw.hasNextKeyTyped()) {
                    char choice = StdDraw.nextKeyTyped();
                    switch (choice) {
                        default:
                            break;
                        case 'W':
                        case 'w':
                        case 'A':
                        case 'a':
                        case 'S':
                        case 's':
                        case 'D':
                        case 'd':
                            moveAvatar(game, choice);
                            if (render) {
                                renderFrame(game);
                            }
                            savedWolrd += choice;
                            break;
                        case 'H':
                        case 'h':
                            toggleLineOfSight();
                            break;
                        case ':':
                            while (true) {
                                if (StdDraw.hasNextKeyTyped()) {
                                    char quitChoice = StdDraw.nextKeyTyped();
                                    if (quitChoice == 'Q' || quitChoice == 'q') {
                                        saveWorld();
                                        System.exit(0);
                                        break;
                                    }
                                }
                            }
                    }
                }
                StdDraw.clear();
                renderFrame(game);
                StdDraw.pause(1);
            }
        } else {
            char[] temp = moves.toCharArray();
            for (int i = 0; i < temp.length; i++) {
                if (temp[i] == ':') {
                    if (temp[i + 1] == 'Q' || temp[i + 1] == 'q') {
                        saveWorld();
                        break;
                    }
                }
                moveAvatar(game, temp[i]);
                savedWolrd += temp[i];
            }
        }
    }
    public void moveAvatar(TETile[][] game, char direction) {
        int newX = player.getX();
        int newY = player.getY();

        switch (direction) {
            case 'W':
            case 'w':
                newY += 1;
                break;
            case 'A':
            case 'a':
                newX -= 1;
                break;
            case 'S':
            case 's':
                newY -= 1;
                break;
            case 'D':
            case 'd':
                newX += 1;
                break;
            default:
                break;
        }

        if (isValidMove(game, newX, newY)) {
            game[player.getX()][player.getY()] = Tileset.FLOOR;
            player.setX(newX);
            player.setY(newY);
            game[newX][newY] = player.getTile();
        }
    }

    private boolean isValidMove(TETile[][] game, int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT && !game[x][y].equals(Tileset.WALL);
    }

    public void avatarShow(TETile[][] game) {
        Random random = new Random(seed);
        int x, y;
        do {
            x = random.nextInt(WIDTH - 1);
            y = random.nextInt(HEIGHT - 1);
        } while (!game[x][y].equals(Tileset.FLOOR));

        player = new Avatar(x, y, Tileset.AVATAR);
        game[x][y] = Tileset.AVATAR;
    }
    public void renderFrame(TETile[][] game) {
        ter.resetFont();

        boolean[][] lineOfSight = calculateLineOfSight(game, visibleRadius);

        TETile[][] renderedGame = new TETile[WIDTH][HEIGHT - 1];
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT - 1; y++) {
                if (lineOfSightEnabled) {
                    if (lineOfSight[x][y]) {
                        renderedGame[x][y] = game[x][y];
                    } else {
                        renderedGame[x][y] = Tileset.NOTHING;
                    }
                } else {
                    renderedGame[x][y] = game[x][y];
                }
            }
        }

        ter.renderFrame(renderedGame);
        renderHUD(game);
        StdDraw.show();
    }
    private void renderHUD(TETile[][] game) {
        int mouseX = (int) StdDraw.mouseX();
        int mouseY = (int) StdDraw.mouseY();

        if (mouseX >= 0 && mouseX < WIDTH && mouseY >= 0 && mouseY < HEIGHT - 1) {
            if (lineOfSightEnabled) {
                boolean[][] lineOfSight = calculateLineOfSight(game, visibleRadius); // Adjust the radius as needed
                if (lineOfSight[mouseX][mouseY]) {
                    TETile tile = game[mouseX][mouseY];
                    String tileName = tile.description();
                    StdDraw.setPenColor(Color.LIGHT_GRAY);
                    StdDraw.textLeft(1, HEIGHT - 0.5, "Tile: " + tileName);
                } else {
                    StdDraw.setPenColor(Color.LIGHT_GRAY);
                    StdDraw.textLeft(1, HEIGHT - 0.5, "Tile: Unknown");
                }
            } else {
                TETile tile = game[mouseX][mouseY];
                String tileName = tile.description();
                StdDraw.setPenColor(Color.LIGHT_GRAY);
                StdDraw.textLeft(1, HEIGHT - 0.5, "Tile: " + tileName);
            }
        }
    }
    public void showMainMenu() {
        StdDraw.clear(Color.BLACK);
        StdDraw.setPenColor(Color.WHITE);
        Font fontBig = new Font("Monaco", Font.BOLD, BIGFONT);
        Font fontSmall = new Font("Monaco", Font.BOLD, SMALLFONT);
        Font fontSmaller = new Font("Monaco", Font.BOLD, SMALLERFONT);
        StdDraw.setFont(fontBig);
        StdDraw.text(WIDTH / 2.0, HEIGHT / 2.0 + 8, "CS 61B: The Game");
        StdDraw.setFont(fontSmall);
        StdDraw.text(WIDTH / 2.0, HEIGHT / 2.0 + 2, "New Game (N)");
        StdDraw.text(WIDTH / 2.0, HEIGHT / 2.0 - 2, "Load Game (L)");
        StdDraw.text(WIDTH / 2.0, HEIGHT / 2.0 - 6, "Quit Game (Q)");
        StdDraw.setPenColor(Color.RED);
        StdDraw.text(WIDTH / 2.0, HEIGHT / 2.0 - 5 - 5, "Game Rules:");
        StdDraw.setPenColor(Color.WHITE);
        StdDraw.setFont(fontSmaller);
        StdDraw.text(WIDTH / 2.0, HEIGHT / 2.0 - 6 - 7, "W - UP; A - LEFT; S - DOWN; D - RIGHT");
        StdDraw.setFont(fontSmall);
        StdDraw.setPenColor(Color.RED);
        StdDraw.text(WIDTH / 2.0, HEIGHT / 2.0 - 9 - 7, "Additional Features:");
        StdDraw.setPenColor(Color.WHITE);
        StdDraw.setFont(fontSmaller);
        StdDraw.text(WIDTH / 2.0, HEIGHT / 2.0 - 9 - 9 - 1, "H - Turn On/Off the light");
        StdDraw.show();
    }
    public long askForSeed() {
        Font fontSmall = new Font("Monaco", Font.BOLD, SMALLFONT);
        StdDraw.clear(Color.BLACK);
        StdDraw.setPenColor(Color.WHITE);
        StdDraw.setFont(fontSmall);
        StdDraw.text(WIDTH / 2.0, HEIGHT / 2.0, "Enter Seed: ");
        StdDraw.text(WIDTH / 2.0, HEIGHT / 2.0 - 4, "Press (S) to start the game." + "\n" + "Good luck!");
        StdDraw.show();

        String seedInput = "";
        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                char c = StdDraw.nextKeyTyped();
                if (c == 'S' || c == 's') {
                    break;
                } else if (Character.isDigit(c)) {
                    seedInput += c;
                    StdDraw.clear(Color.BLACK);
                    StdDraw.text(WIDTH / 2.0, HEIGHT / 2.0, "Enter Seed: " + seedInput);
                    StdDraw.text(WIDTH / 2.0, HEIGHT / 2.0 - 4, "Press (S) to start the game." + "\n" + "Good luck!");
                }
                StdDraw.show();
            }
        }
        return Long.parseLong(seedInput);
    }

    public void saveWorld() {
        try {
            FileWriter fileWriter = new FileWriter(filePath, false);
            BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);
            bufferedWriter.write(savedWolrd.toUpperCase());
            bufferedWriter.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public TETile[][] loadWorld() {
        try {
            String saveData = FileUtils.readFile(filePath);
            savedWolrd += saveData;

            int seedEndIndex = saveData.indexOf("S");
            seed = Long.parseLong(saveData.substring(1, seedEndIndex));
            String myMoves = saveData.substring(seedEndIndex + 1);
            TETile[][] game = Board.generateWorldWithSeed(seed);
            avatarShow(game);
            for (char move : myMoves.toCharArray()) {
                moveAvatar(game, move);
            }
            return game;

        } catch (RuntimeException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void createFile() {
        File file = new File(filePath);
        if (!file.exists()) {
            try {
                FileWriter writer = new FileWriter(file);
                writer.write("");
                writer.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    public TETile[][] returnBoard() {
        return board;
    }
    public void toggleLineOfSight() {
        lineOfSightEnabled = !lineOfSightEnabled;
    }
    private boolean[][] calculateLineOfSight(TETile[][] game, int radius) {
        boolean[][] lineOfSight = new boolean[WIDTH][HEIGHT - 1];
        int avatarX = player.getX();
        int avatarY = player.getY();

        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT - 1; y++) {
                int distance = Math.abs(x - avatarX) + Math.abs(y - avatarY);
                if (distance <= radius) {
                    if (game[x][y].equals(Tileset.FLOOR) || game[x][y].equals(Tileset.AVATAR)
                            || game[x][y].equals(Tileset.WALL) || game[x][y].equals(Tileset.WATER)) {
                        lineOfSight[x][y] = hasLineOfSight(game, avatarX, avatarY, x, y);
                    }
                }
            }
        }

        return lineOfSight;
    }
    
    /* AI - Generated */
    private boolean hasLineOfSight(TETile[][] game, int x1, int y1, int x2, int y2) {
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        int sx = x1 < x2 ? 1 : -1;
        int sy = y1 < y2 ? 1 : -1;
        int err = dx - dy;

        while (x1 != x2 || y1 != y2) {
            if (!game[x1][y1].equals(Tileset.FLOOR) && !game[x1][y1].equals(Tileset.AVATAR)
                    && !game[x1][y1].equals(Tileset.WALL) && !game[x1][y1].equals(Tileset.WATER)) {
                return false;
            }
            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x1 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y1 += sy;
            }
        }

        return true;
    }

}
