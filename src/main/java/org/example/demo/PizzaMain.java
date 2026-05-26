package org.example.demo;

//import processing.core.PApplet;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class PizzaMain {
    public static void main(String[] args) throws IOException {
        DijkstraRouteBuilder dijkstra = new DijkstraRouteBuilder();
        AStarRouteBuilder aStar = new AStarRouteBuilder();

        PathResult result = null;
        Scanner sc = new Scanner(System.in);
        try {
            dijkstra.loadNodes("/omsk/nodes.csv");
            dijkstra.loadEdges("/omsk/edges.csv");

            aStar.loadNodes("/omsk/nodes.csv");
            aStar.loadEdges("/omsk/edges.csv");

            MapVizualizer.launch(dijkstra, aStar);

        } catch (IOException e) {
            System.err.println("File error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Invalid id: " + e.getMessage());
        } finally {
            sc.close();
        }
    }
}
