package dsa.trees.specialised;

import java.util.ArrayList;
import java.util.List;

/**
 * Point-region quadtree: each node covers a square; once it holds more than CAPACITY points
 * it splits into four equal quadrants. Dense areas get deep, empty areas stay shallow.
 */
public final class QuadTree {
    // region quad
    private static final int CAPACITY = 4;
    private static final int MAX_DEPTH = 24;          // stops endless splitting on duplicate points

    private final class Node {
        final Rect box;
        final int depth;
        List<Point> points = new ArrayList<>();      // only in leaves
        Node[] kids;                                  // NW, NE, SW, SE once split

        Node(Rect box, int depth) { this.box = box; this.depth = depth; }

        void insert(Point p) {
            if (kids == null) {
                points.add(p);
                if (points.size() > CAPACITY && depth < MAX_DEPTH) splitLeaf();
                return;
            }
            kids[quadrant(p)].insert(p);
        }

        void splitLeaf() {
            double mx = (box.minX() + box.maxX()) / 2, my = (box.minY() + box.maxY()) / 2;
            kids = new Node[] {
                new Node(new Rect(box.minX(), my, mx, box.maxY()), depth + 1),
                new Node(new Rect(mx, my, box.maxX(), box.maxY()), depth + 1),
                new Node(new Rect(box.minX(), box.minY(), mx, my), depth + 1),
                new Node(new Rect(mx, box.minY(), box.maxX(), my), depth + 1),
            };
            List<Point> old = points;
            points = null;
            nodes += 4;
            for (Point q : old) kids[quadrant(q)].insert(q);
        }

        int quadrant(Point p) {
            double mx = (box.minX() + box.maxX()) / 2, my = (box.minY() + box.maxY()) / 2;
            boolean east = p.x() >= mx, north = p.y() >= my;
            return north ? (east ? 1 : 0) : (east ? 3 : 2);
        }

        void query(Rect r, List<Point> out) {
            if (!box.intersects(r)) return;          // prune the whole quadrant
            visited++;
            if (kids == null) {
                for (Point p : points) if (r.contains(p)) out.add(p);
                return;
            }
            for (Node k : kids) k.query(r, out);
        }
    }

    private final Node root;
    private int size, nodes = 1;
    /** Nodes examined by the last query. */
    public int visited;

    public QuadTree(Rect bounds) { root = new Node(bounds, 0); }

    public void insert(Point p) {
        if (!root.box.contains(p)) throw new IllegalArgumentException("outside bounds: " + p);
        root.insert(p);
        size++;
    }

    public List<Point> query(Rect r) {
        visited = 0;
        List<Point> out = new ArrayList<>();
        root.query(r, out);
        return out;
    }
    // endregion quad

    public int size() { return size; }

    public int nodeCount() { return nodes; }
}
