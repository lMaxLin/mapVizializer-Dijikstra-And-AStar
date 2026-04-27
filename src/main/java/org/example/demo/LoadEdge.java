package org.example.demo;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LoadEdge {

    public static Map<Long, List<Long>> loadAdj(String path) throws IOException {
        Map<Long, List<Long>> adjList = new HashMap<>();

        try (InputStream is = LoadEdge.class.getResourceAsStream(path)) {
            if (is == null) {
                throw new FileNotFoundException(path);
            }
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                br.readLine();
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 2) {
                        long u = Long.parseLong(parts[0].trim());
                        long v = Long.parseLong(parts[1].trim());
                        adjList.computeIfAbsent(u, k -> new ArrayList<>()).add(v); //if key absent -> add
                        adjList.computeIfAbsent(v, k -> new ArrayList<>()).add(u);
                    }
                }
            }
        }
       return adjList;
    }
}
