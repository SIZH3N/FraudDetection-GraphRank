package org.example.component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;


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

    //Getters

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

    //Logic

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

    public GraphDTO toDTO(int[] topKFrauds, boolean[] fraudByThreshold) {
        GraphDTO dto = new GraphDTO();
        Random rand = new Random();

        List<Integer> topKList = new ArrayList<>();
        if (topKFrauds != null) {
            for (int id : topKFrauds) topKList.add(id);
        }

        for (int i = 0; i < vertexCount; i++) {
            GraphDTO.NodeDTO n = new GraphDTO.NodeDTO();
            n.key = String.valueOf(i);
            n.attributes.put("label", "Node " + i);
            n.attributes.put("x", rand.nextDouble() * 1000);
            n.attributes.put("y", rand.nextDouble() * 1000);

            if (topKList.contains(i)) {
                n.attributes.put("color", "#FF0000");
                n.attributes.put("size", 12);
                n.attributes.put("label", "CRITICAL FRAUD: " + i);
            } else if (fraudByThreshold != null && i < fraudByThreshold.length && fraudByThreshold[i]) {
                n.attributes.put("color", "#FFA500");
                n.attributes.put("size", 8);
            } else {
                n.attributes.put("color", "#3b82f6");
                n.attributes.put("size", 4);
            }

            dto.nodes.add(n);

            for (Edge edge : outEdgeList[i].neighbours) {
                GraphDTO.EdgeDTO e = new GraphDTO.EdgeDTO();
                e.source = String.valueOf(i);
                e.target = String.valueOf(edge.id);
                dto.edges.add(e);
            }
        }
        return dto;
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
