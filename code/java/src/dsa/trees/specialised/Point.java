package dsa.trees.specialised;

/** A 2D point for the spatial trees. */
public record Point(double x, double y) {
    public double dist2(Point o) {
        double dx = x - o.x, dy = y - o.y;
        return dx * dx + dy * dy;
    }
}
