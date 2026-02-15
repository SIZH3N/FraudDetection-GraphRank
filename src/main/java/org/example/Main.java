package org.example;

import org.example.component.Graph;
import org.example.component.Seed;
import org.example.loader.InitDataLoader;

import java.util.Scanner;

public class Main {
    public static void main() {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter graph data file path: ");
        String filePath = scanner.nextLine();

        System.out.print("Enter number of iterations: ");
        int iterations = scanner.nextInt();

        System.out.print("Enter decay factor (e.g. 0.85): ");
        float decayFactor = scanner.nextFloat();

        System.out.print("Enter K for top-K fraud detection: ");
        int k = scanner.nextInt();

        System.out.print("Enter threshold for fraud detection (e.g. 0.01): ");
        double threshold = scanner.nextFloat();

        boolean randomFraud = true;

        System.out.print("Do you want to select the actual frauds (y / n): ");
        String fraudSelection = scanner.next();

        int[] fraudList = null;
        if (fraudSelection.equalsIgnoreCase("y")) {
            randomFraud = false;
            System.out.println("    Enter frauds number: ");
            int fraudNumber = scanner.nextInt();
            fraudList = new int[fraudNumber];
            for (int i = 0; i < fraudNumber; i++) {
                System.out.println("        Enter frauds ID: ");
                fraudList[i] = scanner.nextInt();
            }
        }


        InitDataLoader loader = new InitDataLoader(filePath);
        Graph graph = loader.load();

        System.out.println("Graph loaded.");
//        graph.printGraph();

        Seed seed = new Seed();

        double[] personalization;
        if (randomFraud) {
            personalization = seed.randomRank(graph);
        } else {
            personalization = seed.setFirstFrauds(fraudList, graph);
        }

        seed.printFirstFrauds(personalization, graph);

        double[] scores = seed.rank(graph, iterations, decayFactor, personalization,0.00001);

        boolean[] fraudByThreshold = seed.detectFraud(scores, threshold);

        int[] topKFrauds = seed.topKFraud(scores, k);

        System.out.println("\n=== Fraud Detection Results ===");

        System.out.println("\nTop-" + k + " suspicious nodes:");
        for (int id : topKFrauds) {
            System.out.println("Node " + id + " | score = " + scores[id]);
        }

        System.out.println("\nNodes detected by threshold:");
        for (int i = 0; i < fraudByThreshold.length; i++) {
            if (fraudByThreshold[i]) {
                System.out.println("Node " + i + " | score = " + scores[i]);
            }
        }

        scanner.close();
    }
}
