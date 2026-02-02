package org.example.component;

import java.util.ArrayList;
import java.util.List;

/**
 * Directed graph implementation using adjacency lists.
 * Designed for PageRank / Personalized PageRank algorithms.
 */
public class Graph {

    private final int maxVertices;
    private int edgeCount;
    private int vertexCount;

    private final GraphNode[] inEdgeList;
    private final GraphNode[] outEdgeList;

    public Graph(int maxVertices) {
        if (maxVertices <= 0) {
            throw new IllegalArgumentException("Vertex count must be positive");
        }

        this.maxVertices = maxVertices;
        this.edgeCount = 0;
        this.vertexCount = 0;

        inEdgeList = new GraphNode[maxVertices];
        outEdgeList = new GraphNode[maxVertices];

        for (int i = 0; i < maxVertices; i++) {
            inEdgeList[i] = new GraphNode();
            outEdgeList[i] = new GraphNode();
        }
    }

    /* ===================== Getters ===================== */

    public GraphNode[] getInEdgeList() {
        return inEdgeList;
    }

    public GraphNode[] getOutEdgeList() {
        return outEdgeList;
    }

    public int getEdgeCount() {
        return edgeCount;
    }

    public int getVertexCount() {
        return vertexCount;
    }

    /* ===================== Core Logic ===================== */

    public void addEdge(int from, int to) {
        addEdge(from, to, 1);
    }

    public void addEdge(int from, int to, int weight) {
        validateVertex(from);
        validateVertex(to);

        // prevent duplicate edges
        if (outEdgeList[from].hasNeighbour(to)) {
            return;
        }

        inEdgeList[to].neighbours.add(new Edge(from, weight));
        outEdgeList[from].neighbours.add(new Edge(to, weight));

        edgeCount++;
        updateVertexCount(from, to);
    }

    private void validateVertex(int v) {
        if (v < 0 || v >= maxVertices) {
            throw new IndexOutOfBoundsException("Vertex id out of range: " + v);
        }
    }

    private void updateVertexCount(int from, int to) {
        vertexCount = Math.max(vertexCount, Math.max(from, to) + 1);
    }

    // debug
    public void printGraph() {
        System.out.println("Vertices: " + vertexCount);
        System.out.println("Edges: " + edgeCount);

        for (int i = 0; i < vertexCount; i++) {
            if (inEdgeList[i].neighbours.isEmpty()
                    && outEdgeList[i].neighbours.isEmpty()) {
                continue;
            }

            System.out.println(
                    i + " | in: " + inEdgeList[i].neighbours.size()
                            + " | out: " + outEdgeList[i].neighbours.size()
            );
        }
    }

    public static void main(String[] args) {

        Graph graph = new Graph(10);

        graph.addEdge(0, 1);
        graph.addEdge(0, 2);
        graph.addEdge(1, 2);
        graph.addEdge(2, 0);
        graph.addEdge(2, 3);
        graph.addEdge(3, 3); // self-loop

        // duplicate edge (should be ignored)
        graph.addEdge(0, 1);

        graph.printGraph();

        System.out.println("\nCheck adjacency:");
        System.out.println("Out degree of 0: " + graph.getOutEdgeList()[0].neighbours.size());
        System.out.println("In degree of 2: " + graph.getInEdgeList()[2].neighbours.size());
    }
}

//Supporting Classes

class GraphNode {
    final List<Edge> neighbours = new ArrayList<>();

    boolean hasNeighbour(int id) {
        for (Edge e : neighbours) {
            if (e.id == id) return true;
        }
        return false;
    }
}

class Edge {
    final int id;
    final int weight;

    Edge(int id, int weight) {
        this.id = id;
        this.weight = weight;
    }
}
