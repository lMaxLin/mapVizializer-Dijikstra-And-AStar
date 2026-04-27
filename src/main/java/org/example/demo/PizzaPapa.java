package org.example.demo;

import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface PizzaPapa {
    void loadNodes(String fileName) throws IOException;
    void loadEdges(String fileName) throws IOException;

    DijikstraRouteBuilder.PathResult AStar(long start, long end);
    DijikstraRouteBuilder.PathResult dijkstra(long start, long end);

    Map<Long, List<Long>> getAdjList();
    Map<Long, NodeClass.Node> getNodes();
}
