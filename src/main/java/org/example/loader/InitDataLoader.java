package org.example.loader;

import org.example.component.Graph;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class InitDataLoader {
    private final Path path;
    private final Graph graph;

    public InitDataLoader(String  filePath) {
        this.path = Path.of(filePath);
        this.graph = new Graph(100000);
    }

    public Graph load() {

        try (BufferedReader br = Files.newBufferedReader(path)) {
            String line;
            boolean firstLine = true;

            while ((line = br.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                int weight = 1;
                String[] cols = line.trim().split("\\s+");
                if (cols.length == 3)
                    weight = Integer.parseInt(cols[2]);
                graph.addEdge(Integer.parseInt(cols[0]), Integer.parseInt(cols[1]),weight);
            }
//            graph.printGraph();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return graph;
    }

    public static void main(String[] args) {
        InitDataLoader init1 = new InitDataLoader("E:\\uni\\ds and algo\\TA\\fraud\\src\\main\\java\\org\\example\\data\\socfb-Caltech36\\socfb-Caltech36.mtx");
        InitDataLoader init2 = new InitDataLoader("E:\\uni\\ds and algo\\TA\\fraud\\src\\main\\java\\org\\example\\data\\facebook_combined.txt\\facebook_combined.txt");
//        InitDataLoader init = new InitDataLoader("");

        Graph g = init1.load();
        g.printGraph();
        System.out.println("///////////////");
        g = init2.load();
        g.printGraph();
//        System.out.println(("kjdasfnksjdf"));
    }
}
