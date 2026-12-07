package dsa.trees.specialised;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/**
 * A 2-d tree: a BST over points that splits on x at even depths and on y at odd depths.
 * Built balanced by splitting at the median, so the height is about log2 n.
 */
public final class KdTree {
    // region build
    private static final class Node {
        final Point p;
        final boolean byX;                            // split on x (vertical line) or on y
        Node left, right;                             // left: smaller coordinate, right: larger or equal
        Node(Point p, boolean byX) { this.p = p; this.byX = byX; }
    }

    private final Node root;
    private final int size;
    /** Nodes examined by the last query. */
    public int lastVisited;

    public KdTree(List<Point> points) {
        size = points.size();
        root = build(points.toArray(new Point[0]), 0, points.size(), true);
    }

    private static Node build(Point[] pts, int lo, int hi, boolean byX) {
        if (lo >= hi) return null;
        Arrays.sort(pts, lo, hi, byX ? Comparator.comparingDouble(Point::x) : Comparator.comparingDouble(Point::y));
        int mid = (lo + hi) >>> 1;
        while (mid > lo && coord(pts[mid - 1], byX) == coord(pts[mid], byX)) mid--;   // equal keys go right
        Node x = new Node(pts[mid], byX);
        x.left = build(pts, lo, mid, !byX);
        x.right = build(pts, mid + 1, hi, !byX);
        return x;
    }

    private static double coord(Point p, boolean byX) { return byX ? p.x() : p.y(); }
    // endregion build

    // region nearest
    /** The stored point closest to q. Expected O(log n) for well-spread points. */
    public Point nearest(Point q) {
        lastVisited = 0;
        Point[] best = {null};
        nearest(root, q, best);
        return best[0];
    }

    private void nearest(Node x, Point q, Point[] best) {
        if (x == null) return;
        lastVisited++;
        if (best[0] == null || x.p.dist2(q) < best[0].dist2(q)) best[0] = x.p;
        double diff = coord(q, x.byX) - coord(x.p, x.byX);
        Node near = diff < 0 ? x.left : x.right, far = diff < 0 ? x.right : x.left;
        nearest(near, q, best);                       // search q's side first
        if (diff * diff < best[0].dist2(q)) nearest(far, q, best);   // the other side may still be closer
    }
    // endregion nearest

    // region range
    /** All stored points inside r. */
    public List<Point> range(Rect r) {
        lastVisited = 0;
        List<Point> out = new ArrayList<>();
        range(root, r, out);
        return out;
    }

    private void range(Node x, Rect r, List<Point> out) {
        if (x == null) return;
        lastVisited++;
        if (r.contains(x.p)) out.add(x.p);
        double c = coord(x.p, x.byX);
        double lo = x.byX ? r.minX() : r.minY(), hi = x.byX ? r.maxX() : r.maxY();
        if (lo < c) range(x.left, r, out);            // the rectangle reaches the left side
        if (hi >= c) range(x.right, r, out);
    }
    // endregion range

    public int size() { return size; }

    public int height() { return height(root); }

    private int height(Node x) { return x == null ? -1 : 1 + Math.max(height(x.left), height(x.right)); }
}
