package org.example.demo;

import java.util.List;

public class PathResult {
    public final List<Node> path;
    public final double totalDistance;

    public PathResult(List<Node> path, double totalDistance) {
        this.path = path;
        this.totalDistance = totalDistance;
    }
}

