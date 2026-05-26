package org.example.demo;


import java.io.*;
import java.util.*;

public class DijkstraRouteBuilder implements RouteBuilder {
    protected Map<Long, Node> nodes = new HashMap<>();
    protected Map<Long, List<Long>> adjList = new HashMap<>();

    @Override
    public void loadNodes(String nodesFile) throws IOException {
        this.nodes = LoadNode.loadNodes(nodesFile);
    }

    @Override
    public void loadEdges(String edgesFile) throws IOException {
        this.adjList = LoadEdge.loadAdj(edgesFile);
    }

    @Override
    public PathResult findPath(long start, long end) {
        return dijkstra(start, end);
    }

    @Override
    public Map<Long, List<Long>> getAdjList() {
        return adjList;
    }

    @Override
    public Map<Long, Node> getNodes() {
        return nodes;
    }

    public PathResult dijkstra(long start, long end) {
        Map<Long, Double> dist = new HashMap<>(); // start to v
        Map<Long, Long> prev = new HashMap<>(); // from point go to v

        PriorityQueue<NodeDistDijikstra> notChecked = new PriorityQueue<>(); //return min

        for (Long id : nodes.keySet()) {
            dist.put(id, Double.MAX_VALUE); //all the cells are filled with infinity
        }

        dist.put(start, 0.0);
        notChecked.add(new NodeDistDijikstra(start, 0.0));

        while (!notChecked.isEmpty()) {
            NodeDistDijikstra current = notChecked.poll(); // the nearest
            long u = current.id;

            if (current.dist > dist.get(u)) { //если короткий путь пропуск
                continue;
            }
            if (u == end) break;

            for (long v : adjList.getOrDefault(u, new ArrayList<>())) {
                Node nodeU = nodes.get(u);
                Node nodeV = nodes.get(v);
                double weight = nodeU.distTo(nodeV); //weight == distance

                if (dist.get(u) + weight < dist.get(v)) {
                    dist.put(v, dist.get(u) + weight);
                    prev.put(v, u);

                    notChecked.add(new NodeDistDijikstra(v, dist.get(v)));
                }
            }
        }
        return buildResult(end, dist, prev);
    }

    private PathResult buildResult(long end, Map<Long, Double> dist, Map<Long, Long> prev) {
        List<Node> path = new ArrayList<>();
        if (dist.get(end) == Double.MAX_VALUE) {
            return new PathResult(path, -1);
        }
        for (Long at = end; at != null; at = prev.get(at)) {
            path.add(nodes.get(at));
        }
        Collections.reverse(path);
        return new PathResult(path, dist.get(end));
    }

    private static class NodeDistDijikstra implements Comparable<NodeDistDijikstra> {
        long id;
        double dist;

        public NodeDistDijikstra(long id, double dist) {
            this.id = id;
            this.dist = dist;
        }

        @Override
        public int compareTo(NodeDistDijikstra other) {
            return Double.compare(this.dist, other.dist);
        }
    }
}
