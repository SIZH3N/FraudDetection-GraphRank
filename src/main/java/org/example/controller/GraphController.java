package org.example.controller;

import org.example.component.*;
import org.example.loader.InitDataLoader;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

@RestController
@CrossOrigin(origins = "*")
public class GraphController {

    @GetMapping("/api/graph")
    public GraphDTO getGraph(
            @RequestParam String path,
            @RequestParam(defaultValue = "10") int iterations,
            @RequestParam(defaultValue = "0.85") double decay,
            @RequestParam(defaultValue = "5") int topK,
            @RequestParam(defaultValue = "0.001") double threshold,
            @RequestParam(defaultValue = "0.000001") double norm,
            @RequestParam(required = false) String manualFrauds // دریافت IDها به صورت "1,2,3"
    ) {
        InitDataLoader loader = new InitDataLoader(path);
        Graph g = loader.load();

        Seed seed = new Seed();
        double[] personalization;
        int[] fraudList = null;
        if (manualFrauds != null && !manualFrauds.isEmpty()) {
            String[] parts = manualFrauds.split(",");
            fraudList = new int[parts.length];
            for (int i = 0; i < parts.length; i++) {
                fraudList[i] = Integer.parseInt(parts[i].trim());
            }
            personalization = seed.setFirstFrauds(fraudList,g);
        } else{
            personalization = seed.randomRank(g);
        }


        double[] scores = seed.rank(g, iterations, decay, personalization,norm);

        boolean[] fraudByThreshold = seed.detectFraud(scores, threshold);

        int[] topKFrauds = seed.topKFraud(scores, topK);

        int[] sortedScores = new int[scores.length];
        for (int i=0;i<scores.length;i++)
            sortedScores[i]= i;
        seed.mergeSort(sortedScores,scores);

//        for (int i=0;i<sortedScores.length;i++){
//            System.out.println(i+". node"+sortedScores[i]+" with score "+new BigDecimal(scores[sortedScores[i]]).toPlainString()+" is selected "+fraudByThreshold[sortedScores[i]]);
//        }

        return  g.toDTO(topKFrauds, fraudByThreshold);
    }
}