package dsa.trees.specialised;

/** An axis-aligned rectangle [minX, maxX] x [minY, maxY]. */
public record Rect(double minX, double minY, double maxX, double maxY) {
    public boolean contains(Point p) {
        return p.x() >= minX && p.x() <= maxX && p.y() >= minY && p.y() <= maxY;
    }

    public boolean intersects(Rect o) {
        return minX <= o.maxX && o.minX <= maxX && minY <= o.maxY && o.minY <= maxY;
    }
}
