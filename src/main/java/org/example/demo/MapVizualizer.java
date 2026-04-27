package org.example.demo;

import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.transform.Rotate;
import javafx.stage.Stage;
import kotlin.sequences.USequencesKt;

import java.util.*;

public class MapVizualizer extends Application {

    private double lastMouseX;
    private double lastMouseY;
    private double minLat, maxLat, minLon, maxLon;
    private DijikstraRouteBuilder algo;
    private DijikstraRouteBuilder.PathResult currentpath;
    private long start;
    private long end;
    private DijikstraRouteBuilder.PathResult lastResult;
    private static DijikstraRouteBuilder staticAlgo;
    private static long staticStart, staticEnd;
    private static final String MAP_OMSK = "/omsk/img_1.png";
    private static final double ZOOM_SPEED = 0.01;
    private double zoomFactor = 1.0;
    private static final double MIN_ZOOM = 1;
    private static final double MAX_ZOOM = 3.0;
    private Long selectedStart = null;
    private Long selectedEnd = null;
    private Circle startMarker;
    private Circle endMarker;
    private boolean isSelectingStart = true;
    private Map<Long, Circle> nodeCircles = new HashMap<>();
    private static final double NODE_CLICK_RADIUS = 5;
    private boolean useAStar = false;
    private Button toggleAlgoButton;
//            410392219 410248097

    public MapVizualizer() {
    }

//    public static void launch(DijikstraRouteBuilder algo, long start, long end) {
//        staticAlgo = algo;
//        staticStart = start;
//        staticEnd = end;
//        launch();
//    }

    public static void launch(DijikstraRouteBuilder algo) {
        staticAlgo = algo;
        launch();
    }

    @Override
    public void init() throws Exception {
        this.algo = staticAlgo;
        this.start = staticStart;
        this.end = staticEnd;
        bounds();
    }

    private Group mapLayer = new Group();

    public void InitMap() {
        Image mapImage = new Image(getClass().getResourceAsStream(MAP_OMSK),
                1000, 800, true, false);
        ImageView mapView = new ImageView(mapImage);
        Rotate rotation = new Rotate();
        rotation.setAngle(0);
        rotation.setPivotX(500);
        rotation.setPivotY(400);
        mapView.getTransforms().add(rotation);
        mapLayer.getChildren().add(mapView);

//        root.getChildren().add(0, mapLayer);
    }

    private void bounds() {
        minLat = Double.MAX_VALUE;
        maxLat = -Double.MAX_VALUE;
        minLon = Double.MAX_VALUE;
        maxLon = -Double.MAX_VALUE;

        for (NodeClass.Node node : algo.getNodes().values()) {
            minLon = Math.min(minLon, node.getLon());
            maxLon = Math.max(maxLon, node.getLon());
            minLat = Math.min(minLat, node.getLat());
            maxLat = Math.max(maxLat, node.getLat());
        }
        double dLon = (maxLon - minLon) * 0.1;
        double dLat = (maxLat - minLat) * 0.1;
        minLon -= dLon;
        maxLon += dLon;
        minLat -= dLat;
        maxLat += dLat;
    }

    private void drawPath(boolean drawAllEdges) {
        if (drawAllEdges) {
            for (Map.Entry<Long, List<Long>> entry : algo.getAdjList().entrySet()) {
                NodeClass.Node u = algo.getNodes().get(entry.getKey());
                if (u == null) continue;
                for (long vId : entry.getValue()) {
                    NodeClass.Node v = algo.getNodes().get(vId);
                    if (v == null) continue;
                    if (u.getId() < vId) {
                        drawLine(u, v, false);
                    }
                }
            }
        }
        for (NodeClass.Node node : algo.getNodes().values()) {
            drawNode(node, false);
        }

        if (lastResult != null && lastResult.path != null && !lastResult.path.isEmpty()) {
            for (int i = 0; i < lastResult.path.size() - 1; i++) {
                NodeClass.Node a = lastResult.path.get(i);
                NodeClass.Node b = lastResult.path.get(i + 1);
                drawLine(a, b, true);
            }
            drawStartEndNode(lastResult.path.get(0), Color.GREEN);
            drawStartEndNode(lastResult.path.get(lastResult.path.size() - 1), Color.BLUE);
        }
    }

    private void findAndDrawPath(long startId, long endId) {
        lastResult = algo.dijkstra(startId, endId);
    }

    private void drawLine(DijikstraRouteBuilder.Node u, DijikstraRouteBuilder.Node v, boolean isPath) {
        Line line = new Line(
                toScreenX(u.getLon()), toScreenY(u.getLat()),
                toScreenX(v.getLon()), toScreenY(v.getLat())
        );
        line.setStrokeWidth(isPath ? 2.0 : 1.0);
        line.setStroke(isPath ? Color.YELLOW : Color.GRAY);
        line.setStrokeLineCap(StrokeLineCap.ROUND);

        mapLayer.getChildren().add(line);
    }



    private void drawNode(DijikstraRouteBuilder.Node node, boolean isPath) {
        double raduis = isPath ? 3 : 1;

        Circle circle = new Circle(toScreenX(node.getLon()), toScreenY(node.getLat()), raduis);
        circle.setFill(Color.RED);
        circle.setMouseTransparent(false);
        circle.setUserData(node);

        circle.setOnMouseClicked(event -> {
            event.consume();
            handleNodeClick((NodeClass.Node) circle.getUserData());
        });

        circle.setOnMouseEntered(event -> {
            if (!isPath && node.getId() != selectedStart && node.getId() != selectedEnd) {
                circle.setStroke(Color.ORANGE);
                circle.setStrokeWidth(0.5);
            } else {
                circle.setStroke(Color.TRANSPARENT);
            }
        });

        circle.setOnMouseExited(mouseEvent -> {
            if ((node.getId() != selectedStart) && (node.getId() != selectedEnd)) {
                circle.setStroke(Color.TRANSPARENT);
                circle.setStrokeWidth(1);
            }
        });

        //if (nodeIdEquals(node.getId(), selectedStart) || nodeIdEquals(node.getId(), selectedEnd)) {
        //    resetSelection();
        //    return;
        //}

        mapLayer.getChildren().add(circle);
        nodeCircles.put(node.getId(), circle);
    }

    private double toScreenX(double lon) {
        double width = 1000;
        return (lon - minLon) / (maxLon - minLon) * width;
    }

    private double toScreenY(double lat) {
        double height = 800;
        return (lat - minLat) / (maxLat - minLat) * height;
    }

    private void handleNodeClick(NodeClass.Node node) {
        long nodeId = node.getId();

        if (nodeId == (selectedStart != null ? selectedStart : -1) || nodeId == (selectedEnd != null ? selectedEnd : -1)) {
            resetSelection();
            return;
        }
        if (isSelectingStart){
            if (selectedStart != null) {
                updateNodeStyle(selectedStart, Color.RED, 0);
            }
            if  (selectedEnd != null) {
                updateNodeStyle(selectedEnd, Color.RED, 0);
            }
            clearPath();

            selectedStart = nodeId;
            updateNodeStyle(nodeId, Color.GREEN, NODE_CLICK_RADIUS);
            isSelectingStart = false;
        } else {
            if (selectedEnd != null) {
                updateNodeStyle(selectedEnd, Color.RED, 0);
            }
            clearPath();

            selectedEnd = nodeId;
            updateNodeStyle(nodeId, Color.BLUE, NODE_CLICK_RADIUS);

            if (selectedStart != null && selectedEnd != null) {
                buildRoute();
            }

            isSelectingStart = true;
        }

    }

    private void updateNodeStyle(long nodeId, Color color, double radius) {
            Circle circle = nodeCircles.get(nodeId);
            if (circle != null) {
                circle.setFill(color);
                circle.setRadius(radius);
//                circle.setStroke(Color.BLACK);
//                circle.setStrokeWidth(1);
            }
    }

    private void resetSelection() {
        if (selectedStart != null) {updateNodeStyle(selectedStart, Color.RED, 1);}
        if (selectedEnd != null) {updateNodeStyle(selectedEnd, Color.RED, 1);}
        clearPath();
        selectedStart = null;
        selectedEnd = null;
        isSelectingStart = true;
        lastResult = null;

//        if (startMarker != null) {
//            mapLayer.getChildren().remove(startMarker);
//            startMarker = null;
//        }
//        if (endMarker != null) {
//            mapLayer.getChildren().remove(endMarker);
//            endMarker = null;
//        }

    }

    private void clearPath() {
        List<javafx.scene.Node> toRemove = new ArrayList<>();
        for (javafx.scene.Node node : mapLayer.getChildren()) {
            if (node instanceof Line) {
                Line line = (Line) node;
                if (Color.YELLOW.equals(line.getStroke())) {
                    toRemove.add(node);
                }
            }
        }
        mapLayer.getChildren().removeAll(toRemove);
    }

//    private boolean nodeIdEquals(Long a, Long b) {
//        if (a == null) return b == null;
//        return a.equals(b);
//    }

    private void buildRoute() {
        clearPath();

        if (useAStar) {
            lastResult = algo.AStar(selectedStart, selectedEnd);
        } else {
            lastResult = algo.dijkstra(selectedStart, selectedEnd);
        }

        if (lastResult != null && lastResult.path != null && lastResult.path.size() > 1) {
            for (int i = 0; i < lastResult.path.size() - 1; i++) {
                NodeClass.Node a = lastResult.path.get(i);
                NodeClass.Node b = lastResult.path.get(i + 1);
                drawLine(a, b, true);
            }
        } else {
            System.out.println("Path not found");
            if (selectedStart != null) {
                updateNodeStyle(selectedStart, Color.GREEN, NODE_CLICK_RADIUS);
            }
            if (selectedEnd != null) {
                updateNodeStyle(selectedEnd, Color.BLUE, NODE_CLICK_RADIUS);
            }


        }
    }

    private void drawStartEndNode(DijikstraRouteBuilder.Node node, Color color) {
        Circle circle = new Circle(toScreenX(node.getLon()), toScreenY(node.getLat()), 3);
        circle.setFill(color);
        circle.setStroke(Color.BLACK);
        mapLayer.getChildren().add(circle);
//        root.getChildren().add(circle);
    }

    private Group createGroupControls() {
        Group controls = new Group();
        toggleAlgoButton = new Button();
        toggleAlgoButton.setLayoutX(10);
        toggleAlgoButton.setLayoutY(10);
        toggleAlgoButton.setText("Algorithm Dijikstra");
        toggleAlgoButton.setStyle("-fx-background-color: #1fc4e1" + "\"-fx-font-size: 12px;" + "-fx-padding 8 16;" + "-fx-cursor: hand;");

        toggleAlgoButton.setOnAction(event -> toggleAlgorithm());

        controls.getChildren().add(toggleAlgoButton);
        return controls;
    }

    private void toggleAlgorithm() {
        useAStar = !useAStar;
        if (useAStar) {
            toggleAlgoButton.setText("Algo A*");
            toggleAlgoButton.setStyle("-fx-background-color: #00ff73;");

        } else {
            toggleAlgoButton.setText("Algo Dijikstra");
            toggleAlgoButton.setStyle("-fx-background-color: #1fc4e1;");
        }
        if (selectedStart != null && selectedEnd != null) {
            buildRoute();
        }
    }

    private void setupEventHandlers(Scene scene) {
        scene.setOnMousePressed(event -> {
            lastMouseX = event.getSceneX();
            lastMouseY = event.getSceneY();
        });

        scene.setOnMouseDragged(event -> {
            double dx = event.getSceneX() - lastMouseX;
            double dy = event.getSceneY() - lastMouseY;

            mapLayer.setTranslateX(mapLayer.getTranslateX() + dx);
            mapLayer.setTranslateY(mapLayer.getTranslateY() + dy);

            lastMouseX = event.getSceneX();
            lastMouseY = event.getSceneY();
        });

        scene.setOnScroll(event -> {
            double deltaY = event.getDeltaY();
            double zoomDelta = (deltaY > 0) ? (1 + ZOOM_SPEED) : (1 - ZOOM_SPEED);

            double newZoom = zoomFactor * zoomDelta;
            if (newZoom < MIN_ZOOM || newZoom > MAX_ZOOM) {
                return;
            }
            double mouseX = event.getSceneX();
            double mouseY = event.getSceneY();

            double scaleX = mouseX - lastMouseX;
            double scaleY = mouseY - lastMouseY;

            mapLayer.setScaleX(newZoom);
            mapLayer.setScaleY(newZoom);

            mapLayer.setTranslateX(mouseX - scaleX * newZoom);
            mapLayer.setTranslateY(mouseY - scaleY * newZoom);

            zoomFactor = newZoom;
            event.consume();
        });

        scene.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                if (event.getClickCount() == 2) {
                    resetSelection();
                    event.consume();
                    return;
                }
            }
            lastMouseX = event.getSceneX();
            lastMouseY = event.getSceneY();
        });
    }

    private void drawCurrentPath() {
        if (lastResult != null && lastResult.path.size() > 1) {
            for (int i = 0; i < lastResult.path.size() - 1; i++) {
                NodeClass.Node a = lastResult.path.get(i);
                NodeClass.Node b = lastResult.path.get(i + 1);
                drawLine(a,b,true);
            }
        }
    }

    @Override
    public void start(Stage stage) {
        Group root = new Group();

//        root.getChildren().add(mapLayer);

        Scene scene = new Scene(mapLayer, 1280, 720);
        InitMap();

        Group uiLayer = new Group();
        Group controls = createGroupControls();
//        uiLayer.getChildren().add(controls);
//        root.getChildren().add(controls);

        mapLayer.getChildren().add(controls);

        stage.resizableProperty().setValue(true);
        setupEventHandlers(scene);
        stage.setScene(scene);

        System.out.println("Application starts");
        stage.setTitle("Map Vizualizer");
        stage.show();

        drawPath(true);
    }

    @Override
    public void stop() throws Exception {
        System.out.println("Application stops");
        super.stop();
    }
}


