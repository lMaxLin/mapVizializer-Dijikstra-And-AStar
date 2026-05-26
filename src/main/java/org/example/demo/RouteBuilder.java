package org.example.demo;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface RouteBuilder {
    void loadNodes(String fileName) throws IOException;

    void loadEdges(String fileName) throws IOException;

    PathResult findPath(long start, long end);

    Map<Long, List<Long>> getAdjList();

    Map<Long, Node> getNodes();
}
