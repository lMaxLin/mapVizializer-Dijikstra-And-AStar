package org.example.demo;


import java.io.*;
import java.util.*;

public class DijikstraRouteBuilder extends NodeClass implements PizzaPapa {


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
    public Map<Long, List<Long>> getAdjList() {
        return adjList;
    }

    @Override
    public Map<Long, Node> getNodes() {
        return nodes;
    }

    public static class PathResult {
        public List<Node> path;
        public double totalDistance;

        public PathResult(List<Node> path, double totalDistance) {
            this.path = path;
            this.totalDistance = totalDistance;
        }
    }

    public PathResult AStar(long start, long end) {
        Map<Long, Double> dist = new HashMap<>(); // start to v
        Map<Long, Long> prev = new HashMap<>(); // откуда go to v

        PriorityQueue<NodeDistAStar> notCheckedAStar = new PriorityQueue<>(); //return min

        for (Long id : nodes.keySet()) {
            dist.put(id, Double.MAX_VALUE); //all the cells are filled with infinity
        }
        Node startNode = nodes.get(start);
        Node endNode = nodes.get(end);

        double prior = startNode.distTo(endNode);

        dist.put(start, 0.0);
        notCheckedAStar.add(new NodeDistAStar(start, 0.0, prior));

        while (!notCheckedAStar.isEmpty()) {
            NodeDistAStar current = notCheckedAStar.poll(); // the nearest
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

                    double h = nodes.get(v).distTo(endNode);
                    notCheckedAStar.add(new NodeDistAStar(v, dist.get(v), h));
                }
            }
        }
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

    public PathResult dijkstra(long start, long end) {
        Map<Long, Double> dist = new HashMap<>(); // start to v
        Map<Long, Long> prev = new HashMap<>(); // откуда go to v

        PriorityQueue<NodeDistDijikstra> notChecked = new PriorityQueue<>(); //return min

        for (Long id : nodes.keySet()) {
            dist.put(id, Double.MAX_VALUE); //all the cells are filled with infinity
        }

        Node startNode = nodes.get(start);
        Node endNode = nodes.get(end);

//        double prior = startNode.distTo(endNode);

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

//                    double h = nodes.get(v).distTo(endNode);
                    notChecked.add(new NodeDistDijikstra(v, dist.get(v)));
                }
            }
        }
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


    private static class NodeDistAStar implements Comparable<NodeDistAStar> {
        long id;
        double dist;
        double prior;

        public NodeDistAStar(long id, double dist, double prior) {
            this.id = id;
            this.dist = dist;
            this.prior = dist + prior;
        }

        @Override
        public int compareTo(NodeDistAStar other) {
            return Double.compare(this.prior, other.prior);
        }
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
