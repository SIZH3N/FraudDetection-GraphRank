package org.example.component;

import java.util.ArrayList;
import java.util.List;

// TODO: set the frauds, first by setting a random seed and detecting the other based on the seed [+]
// TODO: find the maximum number of neighbors for the frauds [+]
// TODO: set the M parameter for number of frauds based on the graph size
// TODO: implement the func for weighted graphs (ask farid for more information)
// TODO: check if disconnected graph works
// TODO: func for graph input

public class Graph {
    private final long maxLength = 10000;
    private long edgeCount;
    private long numberOfPages;
    private long vertexNumber;
    private boolean[][] adjacencyMatrix;
    private GraphNode[] inEdgeList; // like U matrix
    private GraphNode[] outEdgeList; // like T matrix


    public Graph(Long numberOfPages) {
        if (numberOfPages == null) {
            numberOfPages = maxLength;
        }
//        adjacencyMatrix = new boolean[Math.toIntExact(numberOfPages)][Math.toIntExact(numberOfPages)];
        inEdgeList = new GraphNode[Math.toIntExact(numberOfPages)];
        outEdgeList = new GraphNode[Math.toIntExact(numberOfPages)];
        for (int i = 0; i < inEdgeList.length; i++) {
            inEdgeList[i] = new GraphNode();
            outEdgeList[i] = new GraphNode();
        }
        this.numberOfPages = numberOfPages;
        this.edgeCount = 0;
        this.vertexNumber =0 ;
    }

    public GraphNode[] getInEdgeList() {
        return inEdgeList;
    }

    public GraphNode[] getOutEdgeList() {
        return outEdgeList;
    }

    public Long getNumberOfPages() {
        return numberOfPages;
    }

    public long getEdgeCount() {
        return edgeCount;
    }
    public long getVertexNumber(){return vertexNumber;}

    public void addEdge(long from, long to, Integer edgeWeight) {
//        System.out.println(this.inEdgeList[0] );
        int weight = 1;
        if (edgeWeight != null) {
            weight = edgeWeight;
        }
        this.inEdgeList[(int) to].neighbours.add(new Edge(from, weight));
        this.outEdgeList[(int) from].neighbours.add(new Edge(to, weight));
        this.edgeCount++;  // TODO: add weight for each edge
        if (vertexNumber < from )
            vertexNumber = from;
        if (vertexNumber < to)
            vertexNumber = to;
    }

    private void createEdgeList() {
//        for (int i = 0; i < adjacencyMatrix.length; i++) {
//            for (int j = 0; j < adjacencyMatrix[i].length; j++) {
//                if (adjacencyMatrix[i][j]) {
//                    inEdgeList[i].neighbours.add(j);
//                    outEdgeList[j].neighbours.add(i);
//                    edgeCount ++;  // TODO: add weight for each edge
//                }
//            }
//        }

        calculateEdgeWeights();
    }

    private void calculateEdgeWeights() {
        for (int i = 0; i < inEdgeList.length; i++) {
            if (inEdgeList[i].neighbours.size() > 0)
                inEdgeList[i].weight = (float) 1 / inEdgeList[i].neighbours.size();
            if (outEdgeList[i].neighbours.size() > 0)
                outEdgeList[i].weight = (float) 1 / outEdgeList[i].neighbours.size();
        }
    }

    public void printGraph() {
        System.out.println("Number of pages: " + numberOfPages);
        System.out.println("Edge count: " + edgeCount);
        for (int i = 0; i < inEdgeList.length; i++) {
            if (inEdgeList[i].neighbours.isEmpty() && outEdgeList[i].neighbours.isEmpty()) continue;
            System.out.println(i + " " + inEdgeList[i].neighbours.size() + "  " + outEdgeList[i].neighbours.size());
        }
    }
}
class GraphNode {
    public List<Edge> neighbours;
    public float weight;
    public int edgeWeight;

    public GraphNode() {
        this.neighbours = new ArrayList<Edge>();
        this.weight = 0;
        this.edgeWeight = 1;
    }

    public void setWeight(int weight) {
        this.edgeWeight = weight;
    }
}

class Edge {
    public Long id;
    public int weight;

    public Edge(Long id, Integer weight) {
        this.id = id;
        this.weight = weight;
    }
}


