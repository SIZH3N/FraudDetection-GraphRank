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
        Path dir = Path.of("E:\\uni\\ds and algo\\TA\\fraud\\src\\main\\java\\org\\example\\data");
        this.path = dir;
        this.graph = new Graph(null);
    }

    public void load() {
        String[] split= path.getFileName().toString().split(".");
        System.out.print(split.length);
//        String format = split[split.length-1];
        try (BufferedReader br = Files.newBufferedReader(path)) {
            String line;
            boolean firstLine = true;

            while ((line = br.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                Integer weight = null;
                String[] cols = line.split(" ");
                if (cols.length == 3)
                    weight = Integer.parseInt(cols[2]);
                graph.addEdge(Long.parseLong(cols[0]), Long.parseLong(cols[1]),weight);
            }
            graph.printGraph();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    public static void main(String[] args) {
        InitDataLoader init1 = new InitDataLoader("socfb-Caltech36\\socfb-Caltech36.mtx");
        InitDataLoader init2 = new InitDataLoader("facebook_combined.txt\\facebook_combined.txt");
//        InitDataLoader init = new InitDataLoader("");

        init1.load();
        init2.load();
//        System.out.println(("kjdasfnksjdf"));
    }
}
