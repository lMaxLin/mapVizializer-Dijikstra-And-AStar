package org.example.demo;

//import processing.core.PApplet;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class PizzaMain {
    private static void printResult(DijikstraRouteBuilder.PathResult result) {
        if (result.path.isEmpty()) {
            System.out.println("No path found");
        } else {
            System.out.println(result.totalDistance);
            System.out.println(result.path.size());
            for (DijikstraRouteBuilder.Node node : result.path) {
                System.out.print(node.getId() + " -> ");
            }
            System.out.println("end");
        }
    }

    private static void launchViz(DijikstraRouteBuilder graph) throws IOException {
        try {
            MapVizualizer.launch(graph);
        } catch (Exception e) {
            System.err.println("✗ Visualizer error: " + e.getMessage());
            e.printStackTrace();
        }
    }

//    private static void launchViz(DijikstraRouteBuilder graph, long start, long end) throws IOException {
//        try {
//            MapVizualizer.launch(graph, start, end);
//        } catch (Exception e) {
//            System.err.println("✗ Visualizer error: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }

    public static void main(String[] args) throws IOException {
        DijikstraRouteBuilder graph = new DijikstraRouteBuilder();
//            410392219 410248097

        DijikstraRouteBuilder.PathResult result = null;
        Scanner sc = new Scanner(System.in);
        try {
//            System.out.print("Enter number of startpoint: ");
//            long start = Long.parseLong(sc.nextLine().trim());
//
//            System.out.print("Enter number of endpoint: ");
//            long end = Long.parseLong(sc.nextLine().trim());

            graph.loadNodes("/omsk/nodes.csv");
            graph.loadEdges("/omsk/edges.csv");

//            System.out.println("Choice Algorithm \n 1. Dijkstra Algorithm \n 2. AStar Algorithm");
//            boolean flag = false;
//            while (!flag) {
//                String pick = sc.nextLine().trim().toLowerCase();
//                if (pick.equals("1")) {
//                    result = graph.dijkstra(start, end);
//                    flag = true;
//                } else if (pick.equals("2")) {
//                    result = graph.AStar(start, end);
//                    flag = true;
//                } else {
//                    System.out.println("Wrong choice");
//                }
//            }
//            printResult(result);

            while (true) {
                System.out.println("Wanna launch map y/n?");
                String line = sc.nextLine().trim().toLowerCase();
                if (line.equals("y")) {
                    launchViz(graph);
//                    launchViz(graph, start, end);
                    break;
                } else  if (line.equals("n")) {
                    break;
                } else {
                    System.out.println("Invalid input");
                }}
            } catch (IOException e) {
                System.err.println("File error: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.err.println("Invalid id: " + e.getMessage());
            } finally {
                sc.close();
            }
    }
}
