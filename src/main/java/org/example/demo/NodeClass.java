package org.example.demo;

public abstract class NodeClass implements PizzaPapa {
    protected static class Node {
        public final long id;
        public final double lon;
        public final double lat;

        protected Node(long id, double lon, double lat) {
            this.id = id;
            this.lon = lon;
            this.lat = lat;
        }

        protected long getId() {
            return id;
        }

        protected double getLon() {
            return lon;
        }

        protected double getLat() {
            return lat;
        }

        protected double distTo(Node other) {
            double dx = lon - other.lon;
            double dy = lat - other.lat;
            return Math.sqrt(dx * dx + dy * dy);
        }
    }
}
