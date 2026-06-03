import java.util.ArrayList;
import java.util.List;

class Edge {

    int u, v;
    int weight;

    Edge(int u, int v, int w) {
        this.u = u;
        this.v = v;
        this.weight = w;
    }
}

class UnionFind {

    int[] parent;
    int[] rank;

    UnionFind(int n) {

        parent = new int[n];
        rank = new int[n];

        for (int i = 0; i < n; i++) {
            parent[i] = i;
        }
    }

    // Find with Path Compression
    int find(int x) {

        if (parent[x] != x) {
            parent[x] = find(parent[x]);
        }

        return parent[x];
    }

    // Union by Rank
    boolean union(int a, int b) {

        int ra = find(a);
        int rb = find(b);

        // Already connected
        if (ra == rb) {
            return false;
        }

        // Attach smaller rank tree
        if (rank[ra] < rank[rb]) {

            int temp = ra;
            ra = rb;
            rb = temp;
        }

        parent[rb] = ra;

        // Same rank increase
        if (rank[ra] == rank[rb]) {
            rank[ra]++;
        }

        return true;
    }
}

public class CO3 {

    // ---------------------------------------------------
    // BORUVKA MST ALGORITHM
    // ---------------------------------------------------

    static List<Edge> boruvka(int n, List<Edge> edges) {

        UnionFind uf = new UnionFind(n);

        List<Edge> mst = new ArrayList<>();

        int components = n;

        int phase = 1;

        while (components > 1) {

            System.out.println("\n===== PHASE " + phase + " =====");

            // Cheapest edge for each component
            Edge[] cheapest = new Edge[n];

            // ---------------------------------------------------
            // FIND CHEAPEST OUTGOING EDGE
            // ---------------------------------------------------

            for (Edge e : edges) {

                int set1 = uf.find(e.u);
                int set2 = uf.find(e.v);

                // Ignore same component edges
                if (set1 == set2) {
                    continue;
                }

                // Update cheapest for set1
                if (cheapest[set1] == null ||
                        e.weight < cheapest[set1].weight) {

                    cheapest[set1] = e;
                }

                // Update cheapest for set2
                if (cheapest[set2] == null ||
                        e.weight < cheapest[set2].weight) {

                    cheapest[set2] = e;
                }
            }

            // ---------------------------------------------------
            // ADD CHEAPEST EDGES TO MST
            // ---------------------------------------------------

            for (int i = 0; i < n; i++) {

                Edge e = cheapest[i];

                if (e != null) {

                    if (uf.union(e.u, e.v)) {

                        mst.add(e);

                        components--;

                        System.out.println(
                                "Added Edge: " +
                                        getName(e.u) + " - " +
                                        getName(e.v) +
                                        "  Cost = $" +
                                        e.weight + "M"
                        );
                    }
                }
            }

            phase++;
        }

        return mst;
    }

    // ---------------------------------------------------
    // GET CITY NAME
    // ---------------------------------------------------

    static String getName(int id) {

        String[] names = {
                "NYC",
                "LON",
                "FRA",
                "SIN",
                "TOK",
                "SYD",
                "MUM",
                "SAO"
        };

        return names[id];
    }

    // ---------------------------------------------------
    // MAIN METHOD
    // ---------------------------------------------------

    public static void main(String[] args) {

        int n = 8;

        List<Edge> edges = new ArrayList<>();

        // ---------------------------------------------------
        // ADD ALL GRAPH EDGES
        // ---------------------------------------------------

        edges.add(new Edge(0, 1, 4));   // NYC-LON
        edges.add(new Edge(0, 2, 7));   // NYC-FRA
        edges.add(new Edge(0, 7, 5));   // NYC-SAO

        edges.add(new Edge(1, 2, 2));   // LON-FRA
        edges.add(new Edge(1, 6, 9));   // LON-MUM

        edges.add(new Edge(2, 6, 6));   // FRA-MUM
        edges.add(new Edge(2, 4, 11));  // FRA-TOK

        edges.add(new Edge(3, 4, 3));   // SIN-TOK
        edges.add(new Edge(3, 6, 4));   // SIN-MUM

        edges.add(new Edge(4, 5, 5));   // TOK-SYD
        edges.add(new Edge(5, 3, 6));   // SYD-SIN

        edges.add(new Edge(6, 7, 13));  // MUM-SAO

        // ---------------------------------------------------
        // RUN BORUVKA
        // ---------------------------------------------------

        List<Edge> mst = boruvka(n, edges);

        // ---------------------------------------------------
        // DISPLAY FINAL MST
        // ---------------------------------------------------

        System.out.println("\n===== FINAL MST =====");

        int totalCost = 0;

        for (Edge e : mst) {

            System.out.println(
                    getName(e.u) + " - " +
                            getName(e.v) +
                            " : $" + e.weight + "M"
            );

            totalCost += e.weight;
        }

        System.out.println(
                "\nTotal MST Cost = $" +
                        totalCost + " Million"
        );
    }
}