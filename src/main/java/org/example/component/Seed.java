package org.example.component;

import java.util.Arrays;
import java.util.Random;

public class Seed {
    final int defaultNumber = 100;
    public double[] rank(Graph graph, int iterations, double decayFactor) {

        int n = (graph.getVertexCount());
        GraphNode[] in = graph.getInEdgeList();
        GraphNode[] out = graph.getOutEdgeList();

        double[] oldRank = new double[n];
        double[] newRank = new double[n];

        Arrays.fill(oldRank, (double) defaultNumber / n);

        double fixedValue = (1 - decayFactor) / n;

        for (int it = 0; it < iterations; it++) {
            for (int j = 0; j < n; j++) {
                double sum = 0;

                for (Edge e : in[j].neighbours) {
                    int i = (e.id);
                    int outDegree = out[i].neighbours.size();
                    if (outDegree > 0) {
                        sum += oldRank[i] / outDegree;
                    }
                }

                newRank[j] = decayFactor * sum + fixedValue;
            }

            oldRank = Arrays.copyOf(newRank, n);
        }

        return normalize(oldRank);
    }

    public double[] rank(Graph graph, int iterations, double decayFactor, double[] v,double epsilon) {
        int n = Math.toIntExact(graph.getVertexCount());

        if (v.length != n)
            throw new IllegalArgumentException("Personalization vector size mismatch");

        GraphNode[] in = graph.getInEdgeList();
        GraphNode[] out = graph.getOutEdgeList();

        double[] oldRank = new double[n];
        double[] newRank = new double[n];

        System.arraycopy(v, 0, oldRank, 0, n);

        int iterationCount = 0;
        boolean converged = false;

//        for (int it = 0; it < iterations; it++) {
        while(iterationCount < iterations && !converged){
            double l1Norm = 0;
            System.out.println("*****************iteration number: "+iterationCount);
            for (int j = 0; j < n; j++) {
                double sum = 0;
//                TODO:  اضافه کردن ضریب همگرایی

                for (Edge e : in[j].neighbours) {
                    int i = Math.toIntExact(e.id);
//                    if (oldRank[j] <= oldRank[i] * 1.05) continue;
                    int outDegree = out[i].neighbours.size();
                    if (oldRank[i] != 0)
                        System.out.println("from" + i + "(" + oldRank[i] + ")to" + j + "(" + oldRank[j] + ")");
                    if (outDegree > 0) {
                        double temp = oldRank[i] / ((double) outDegree);
//                    System.out.println(temp);
                        sum += temp;
                    }
                }

                newRank[j] = decayFactor * sum + (1.0 - decayFactor) * v[j];

                l1Norm+=Math.abs(newRank[j]-oldRank[j]);
            }
            if (l1Norm < (epsilon/n))
                converged = true;
            System.arraycopy(newRank, 0, oldRank, 0, n);
            iterationCount+=1;
        }
        System.out.println("number of iterations: "+iterationCount);

        return normalize(oldRank);
    }


    private double[] normalize(double[] result) {

        double sum = 0.0;
        for (double v : result) {
            sum += v;
        }
        if (sum == 0 )
            throw new IllegalArgumentException("normalizing 0 vector");
        for (int i = 0; i < result.length; i++) {
            result[i] = result[i] / sum;
        }
        return result;
    }

    public double[] randomRank(Graph graph) {
        Random rand = new Random();
        double[] result = new double[Math.toIntExact(graph.getVertexCount())];
        int fraudNumber = rand.nextInt(fraudNumbers(graph.getVertexCount()));

        for (int i = 0; i < fraudNumber; ) {
            int p = rand.nextInt(graph.getVertexCount());
            if (result[p] != defaultNumber) {
                result[p] = defaultNumber;
                i++;
            }
        }

        return normalize(result);

    }

    public double[] setFirstFrauds(int[] fraudsID , Graph graph){
        double[] result = new double[graph.getVertexCount()];
        Arrays.fill(result, 0);
        for (int j : fraudsID) {
            result[j] = defaultNumber;
        }
        return normalize(result);
    }

    public void printFirstFrauds(double[] scores,Graph graph){
        System.out.println("\n=== First Frauds ===");
        GraphNode[] in = graph.getInEdgeList();
        GraphNode[] out = graph.getOutEdgeList();
        for (int i = 0 ;i < scores.length;i++){
            if (scores[i] != 0)
                System.out.println(i+"is first fraud with "+in[i].neighbours.size()+"in edge and "+out[i].neighbours.size()+" out edge");
        }
    }


    public boolean[] detectFraud(double[] scores, double threshold) {
        boolean[] fraudLabel = new boolean[scores.length];
        int size = scores.length;

        for (int i = 0; i < scores.length; i++) {
            if (scores[i] >= (threshold)/size) {
                fraudLabel[i] = true;
            } else fraudLabel[i] = false;
        }

        return fraudLabel;
    }

    private int fraudNumbers(int size) {
        int result = (int) Math.log1p(size);
        if(result == 0 ) result+=1;
        return result;
    }

    public int[] topKFraud(double[] scores, int k) {
        if (k <= 0 || k > scores.length) {
            throw new IllegalArgumentException("Invalid k value");
        }

        int[] sortedScores = new int[scores.length];
        for (int i=0;i<scores.length;i++)
            sortedScores[i]= i;
        mergeSort(sortedScores,scores);

        int[] topK = new int[k];
        System.arraycopy(sortedScores, 0, topK, 0, k);
        return topK;
    }


    public void mergeSort(int[] array,double[] scores) {
        if (array == null || array.length <= 1) return;
        mergeSort(scores,array, 0, array.length - 1);
    }

    public void mergeSort(double[] scores,int[] array, int start, int end) {
        if (end - start <= 50) {
            insertionSort(scores,array, start, end);
            return;
        }

        int mid = start + (end - start) / 2;

        mergeSort(scores,array, start, mid);
        mergeSort(scores,array, mid + 1, end);

        merge(scores,array, start, mid, end);
    }

    public void merge(double[] scores,int[] array, int start, int mid, int end) {
        int n1 = mid - start + 1;
        int n2 = end - mid;

        int[] L = new int[n1];
        int[] R = new int[n2];

        System.arraycopy(array, start, L, 0, n1);
        System.arraycopy(array, mid + 1, R, 0, n2);

        int i = 0, j = 0, k = start;

        while (i < n1 && j < n2) {
            if (scores[L[i]] > scores[R[j]]) {
                array[k++] = L[i++];
            } else {
                array[k++] = R[j++];
            }
        }

        while (i < n1) {
            array[k++] = L[i++];
        }

        while (j < n2) {
            array[k++] = R[j++];
        }
    }

    public  void insertionSort(double[] scores,int[] array, int start, int end) {

        for (int i = start + 1; i <= end; i++) {
            int key = array[i];
            int j = i - 1;

            while (j >= start && scores[array[j]] < scores[key]) {
                array[j + 1] = array[j];
                j--;
            }

            array[j + 1] = key;
        }
    }

    public void main(String[] args) {
//        test1();
//        test2();
//        test3();
//        test4();
        test5();
    }

    private void test1(){
        Graph graph = new Graph(5);

        graph.addEdge(0, 1);
        graph.addEdge(1, 2);
        graph.addEdge(2, 3);
        graph.addEdge(3, 1);
        graph.addEdge(3, 4);

        Seed seed = new Seed();

        double[] rank = seed.rank(graph, 50, 0.85f);

        System.out.println("PageRank scores:");
        double sum = 0;
        for (int i = 0; i < rank.length; i++) {
            System.out.printf("Node %d : %.5f%n", i, rank[i]);
            sum += rank[i];
        }

        System.out.println("Sum = " + sum);
    }

    private void test2() {

        Graph graph = new Graph(4);

        graph.addEdge(0, 1);
        graph.addEdge(1, 2);
        graph.addEdge(2, 3);
        graph.addEdge(3, 0);

        Seed seed = new Seed();

        double[] v = {1f, 0f, 0f, 0f}; // seed node = 0
        double[] rank = seed.rank(graph, 40, 0.85f, v,0.00001);

        System.out.println("Personalized PageRank:");
        for (int i = 0; i < rank.length; i++) {
            System.out.printf("Node %d : %.5f%n", i, rank[i]);
        }
    }

    private void test3() {

        Graph graph = new Graph(10);
        Seed seed = new Seed();

        double[] random = seed.randomRank(graph);

        System.out.println("Random seed vector:");
        for (int i = 0; i < random.length; i++) {
            System.out.printf("Node %d : %.3f%n", i, random[i]);
        }
    }

    private void test4() {

        Seed seed = new Seed();

        double[] scores = {0.05f, 0.12f, 0.9f, 0.01f, 0.3f};
        boolean[] fraud = seed.detectFraud(scores, 0.2f);

        for (int i = 0; i < fraud.length; i++) {
            System.out.println("Node " + i + " fraud? " + fraud[i]);
        }
    }

    private void test5() {

        Seed seed = new Seed();

        double[] scores = {
                0.12f, 0.95f, 0.33f,
                0.87f, 0.01f, 0.44f, 0.76f
        };

        int[] top = seed.topKFraud(scores, 3);

        System.out.println("Top-3 fraud candidates:");
        for (int i : top) {
            System.out.printf("Node %d -> %.2f%n", i, scores[i]);
        }
    }

}

