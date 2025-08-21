package core;
import tileengine.TETile;
import tileengine.Tileset;
import utils.RandomUtils;

import java.util.HashMap;
import java.util.Random;

public class Board {

    private static final int WIDTH = 70;
    private static final int HEIGHT = 54;
    private static final int MAX_CELL_HEIGHT = 12;
    private static final int MAX_CELL_WIDTH =  12;
    private static final int MIN_CELL_HEIGHT = 7;
    private static final int MIN_CELL_WIDTH = 7;
    private static final int MIN_ROOM_SPACING = 1;

    public static TETile[][] emptyWorld() {
        TETile[][] empty = new TETile[WIDTH][HEIGHT];
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                empty[x][y] = Tileset.WATER;
            }
        }
        return empty;
    }

    public static TETile[][] generateWorldWithSeed(long seed) {
        HashMap<Integer, MyPoint> rooms = new HashMap<>();
        Random rand = new Random(seed);
        TETile[][] world = emptyWorld();
        int numRooms = 0;

        for (int lCornerY = 1; lCornerY < HEIGHT - MAX_CELL_HEIGHT - 2;) {
            int cellHeight = RandomUtils.uniform(rand, MIN_CELL_HEIGHT, MAX_CELL_HEIGHT);
            for (int lCornerX = 1; lCornerX < WIDTH - MAX_CELL_WIDTH - 2;) {
                int cellWidth = RandomUtils.uniform(rand, MIN_CELL_WIDTH, MAX_CELL_WIDTH);
                int currHeight = RandomUtils.uniform(rand, 1, cellHeight);
                int currWidth = RandomUtils.uniform(rand, 1, cellWidth);
                int roomOffsetX = RandomUtils.uniform(rand, 1, Math.max(2, cellWidth - currWidth - 1));
                int roomOffsetY = RandomUtils.uniform(rand, 1, Math.max(2, cellHeight - currHeight - 1));

                int roomX = lCornerX + roomOffsetX;
                int roomY = lCornerY + roomOffsetY;

                if (roomX + currWidth >= WIDTH - 1) {
                    currWidth = WIDTH - roomX - 2;
                }
                if (roomY + currHeight >= HEIGHT - 1) {
                    currHeight = HEIGHT - roomY - 2;
                }

                MyPoint curr = createRoom(world, roomX, roomY, currWidth, currHeight);
                if (curr != null) {
                    numRooms++;
                    rooms.put(numRooms, curr);

                    if (numRooms > 1) {
                        connectNearRoom(world, curr, rooms, numRooms);
                    }
                }

                lCornerX += cellWidth;
            }
            lCornerY += cellHeight;
        }

        buildWalls(world);
        return world;
    }


    private static void connectNearRoom(TETile[][] world, MyPoint curr, HashMap<Integer, MyPoint> rooms, int numRooms) {
        int nearestRoom = -1;
        int minDistance = Integer.MAX_VALUE;

        for (int i = 1; i < numRooms; i++) {
            MyPoint otherRoom = rooms.get(i);
            int distance = Math.abs(curr.x() - otherRoom.x()) + Math.abs(curr.y() - otherRoom.y());
            if (distance < minDistance) {
                minDistance = distance;
                nearestRoom = i;
            }
        }

        if (nearestRoom != -1) {
            connectRooms(world, curr, rooms.get(nearestRoom));
        }
    }

    public static MyPoint createRoom(TETile[][] world, int lCornerX, int lCornerY, int width, int height) {
        if (!isSpaceAvailable(world, lCornerX, lCornerY, width, height)) {
            return null;
        }

        for (int x = lCornerX; x < lCornerX + width + 2; x++) {
            for (int y = lCornerY; y < lCornerY + height + 2; y++) {
                world[x][y] = Tileset.FLOOR;
            }
        }
        return new MyPoint(lCornerX, lCornerY);
    }

    private static boolean isSpaceAvailable(TETile[][] world, int x, int y, int width, int height) {
        for (int i = x - MIN_ROOM_SPACING; i <= x + width + MIN_ROOM_SPACING; i++) {
            for (int j = y - MIN_ROOM_SPACING; j <= y + height + MIN_ROOM_SPACING; j++) {
                if (i >= 0 && i < WIDTH && j >= 0 && j < HEIGHT && world[i][j] != Tileset.WATER) {
                    return false;
                }
            }
        }
        return true;
    }

    public static class MyPoint {
        private int x;
        private int y;

        public MyPoint(int x, int y) {
            this.x = x;
            this.y = y;
        }

        public int x() {
            return this.x;
        }

        public int y() {
            return this.y;
        }
    }

    public static void connectRooms(TETile[][] world, MyPoint start, MyPoint end) {
        int midX = (start.x + end.x) / 2;
        int midY = (start.y + end.y) / 2;

        // Connect start to mid point
        if (start.x < midX) {
            for (int i = start.x; i < midX; i++) {
                world[i][start.y] = Tileset.FLOOR;
            }
        } else {
            for (int i = start.x; i > midX; i--) {
                world[i][start.y] = Tileset.FLOOR;
            }
        }
        if (start.y < midY) {
            for (int i = start.y; i < midY; i++) {
                world[midX][i] = Tileset.FLOOR;
            }
        } else {
            for (int i = start.y; i > midY; i--) {
                world[midX][i] = Tileset.FLOOR;
            }
        }

        // Connect mid point to end
        if (midX < end.x) {
            for (int i = midX; i < end.x; i++) {
                world[i][midY] = Tileset.FLOOR;
            }
        } else {
            for (int i = midX; i > end.x; i--) {
                world[i][midY] = Tileset.FLOOR;
            }
        }
        if (midY < end.y) {
            for (int i = midY; i < end.y; i++) {
                world[end.x][i] = Tileset.FLOOR;
            }
        } else {
            for (int i = midY; i > end.y; i--) {
                world[end.x][i] = Tileset.FLOOR;
            }
        }
    }

    public static void buildWalls(TETile[][] world) {
        for (int x = 1; x < WIDTH - 1; x++) {
            for (int y = 1; y < HEIGHT - 1; y++) {
                if (world[x][y] == Tileset.FLOOR) {
                    for (int i = -1; i <= 1; i++) {
                        for (int j = -1; j <= 1; j++) {
                            if (world[x + i][y + j] == Tileset.WATER) {
                                world[x + i][y + j] = Tileset.WALL;
                            }
                        }
                    }
                }
            }
        }
    }
}
