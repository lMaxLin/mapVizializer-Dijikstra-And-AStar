package org.example.demo;

public class Node {
    public final long id;
    public final double lon;
    public final double lat;

    public Node(long id, double lon, double lat) {
        this.id = id;
        this.lon = lon;
        this.lat = lat;
    }

    public long getId() {
        return id;
    }

    public double getLon() {
        return lon;
    }

    public double getLat() {
        return lat;
    }

    public double distTo(Node other) {
        double dx = lon - other.lon;
        double dy = lat - other.lat;
        return Math.sqrt(dx * dx + dy * dy);
    }
}

