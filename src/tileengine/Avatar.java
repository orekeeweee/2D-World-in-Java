package tileengine;

public class Avatar {
    private int x;
    private int y;
    private TETile avatar;
    public Avatar(int x, int y, TETile pos) {
        this.x = x;
        this.y = y;
        this.avatar = pos;
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }
    public TETile getTile() {
        return avatar;
    }
}

