package org.example.demo;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class LoadNode {
    public static Map<Long, NodeClass.Node> loadNodes(String path) throws IOException {
        Map<Long, NodeClass.Node> nodes = new HashMap<>();

        try (InputStream is = LoadNode.class.getResourceAsStream(path)) {
            if (is == null) {
                throw new FileNotFoundException(path);
            }
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                br.readLine();
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length >= 3) {
                        long id = Long.parseLong(parts[0].trim());
                        double lon = Double.parseDouble(parts[1].trim());
                        double lat = Double.parseDouble(parts[2].trim());
                        nodes.put(id, new NodeClass.Node(id, lon, lat));
                    }
                }
            }
        }
        return nodes;
    }
}

