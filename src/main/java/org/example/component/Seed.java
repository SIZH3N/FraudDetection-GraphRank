package org.example.component;

import java.sql.PreparedStatement;
import java.util.Arrays;
import java.util.Random;

public class Seed {
    public float[] rank(Graph graph, int iterations, float decayFactor) {

        int n = Math.toIntExact(graph.getVertexNumber());
        GraphNode[] in = graph.getInEdgeList();
        GraphNode[] out = graph.getOutEdgeList();

        float[] oldRank = new float[n];
        float[] newRank = new float[n];

        Arrays.fill(oldRank, 1.0f / n);

        float fixedValue = (1 - decayFactor) / n;

        for (int it = 0; it < iterations; it++) {
            for (int j = 0; j < n; j++) {
                float sum = 0;

                for (Edge e : in[j].neighbours) {
                    int i = Math.toIntExact(e.id);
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

    public float[] rank(Graph graph, int iterations, float decayFactor, float[] v) {
        int n = Math.toIntExact(graph.getVertexNumber());

        if (v.length != n)
            throw new IllegalArgumentException("Personalization vector size mismatch");

        GraphNode[] in = graph.getInEdgeList();
        GraphNode[] out = graph.getOutEdgeList();

        float[] oldRank = new float[n];
        float[] newRank = new float[n];

        System.arraycopy(v, 0, oldRank, 0, n);

        for (int it = 0; it < iterations; it++) {
            for (int j = 0; j < n; j++) {
                float sum = 0;

                for (Edge e : in[j].neighbours) {
                    int i = Math.toIntExact(e.id);
                    int outDegree = out[i].neighbours.size();
                    if (outDegree > 0) {
                        sum += oldRank[i] / outDegree;
                    }
                }

                newRank[j] = decayFactor * sum + (1 - decayFactor) * v[j];
            }

            System.arraycopy(newRank, 0, oldRank, 0, n);
        }

        return normalize(oldRank);
    }



    private  float[] normalize(float[] result) {

        float sum = 0.0F;
        for (int i = 0; i < result.length; i++) {
            sum += result[i];
        }
        for (int i = 0; i < result.length; i++) {
            result[i] = result[i] / sum;
        }
        return result;
    }

    public  float[] randomRank(Graph graph){
        Random rand = new Random();
        float[] result = new float[Math.toIntExact(graph.getNumberOfPages())];
        int fraudNumber = rand.nextInt(fraudNumbers(2));

        for (int i = 0; i < fraudNumber;) {
            int p = rand.nextInt((int) graph.getVertexNumber());
            if (result[p] != 1) {
                result[p] = 1;
                i++;
            }
        }

        return normalize(result);

    }
/*based on the data size, it calculates the number of primary frauds*/
    private  int fraudNumbers(int size){
        int result = 0;
        return result;
    }
}
