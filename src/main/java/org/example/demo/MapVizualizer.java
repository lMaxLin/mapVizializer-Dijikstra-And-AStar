package org.example.demo;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.*;

public class MapVizualizer extends Application {

    private double lastMouseX;
    private double lastMouseY;
    private double minLat, maxLat, minLon, maxLon;
    private PathResult lastResult;
    private static RouteBuilder staticAlgo;
    private static final String MAP_OMSK = "/omsk/omskMap3.png";
    private static final double ZOOM_SPEED = 0.01;
    private double zoomFactor = 1.0;
    private static final double MIN_ZOOM = 1;
    private static final double MAX_ZOOM = 3.0;
    private Long selectedStart = null;
    private Long selectedEnd = null;
    private boolean isSelectingStart = true;
    private Map<Long, Circle> nodeCircles = new HashMap<>();
    private static final double NODE_CLICK_RADIUS = 5;
    private boolean useAStar = false;
    private Button toggleAlgoButton;
    private boolean isPathBuilding = false;


    private DijkstraRouteBuilder dijkstraAlgo;
    private AStarRouteBuilder aStarAlgo;
    private RouteBuilder currentAlgo;

    private static DijkstraRouteBuilder staticDijkstra;
    private static AStarRouteBuilder staticAStar;

    private Timeline pathAnimation;

    public MapVizualizer() {
    }

    public static void launch(DijkstraRouteBuilder dijkstra, AStarRouteBuilder aStar) {
        staticDijkstra = dijkstra;
        staticAStar = aStar;
        launch();
    }

    @Override
    public void init() throws Exception {
        this.dijkstraAlgo = staticDijkstra;
        this.aStarAlgo = staticAStar;
        this.currentAlgo = dijkstraAlgo;
        bounds();
    }

    private Group mapLayer = new Group();

    public void InitMap() {
        Image mapImage = new Image(Objects.requireNonNull(getClass().getResourceAsStream(MAP_OMSK)),
                1000, 800, true, false);
        ImageView mapView = new ImageView(mapImage);
        mapView.setX(-80);
        mapView.setY(50);
        mapLayer.getChildren().add(mapView);
    }

    private void bounds() {
        minLat = Double.MAX_VALUE;
        maxLat = -Double.MAX_VALUE;
        minLon = Double.MAX_VALUE;
        maxLon = -Double.MAX_VALUE;

        for (Node node : currentAlgo.getNodes().values()) {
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
            for (Map.Entry<Long, List<Long>> entry : currentAlgo.getAdjList().entrySet()) {
                Node u = currentAlgo.getNodes().get(entry.getKey());
                if (u == null) continue;
                for (long vId : entry.getValue()) {
                    Node v = currentAlgo.getNodes().get(vId);
                    if (v == null) continue;
                    if (u.getId() < vId) {
                        drawLine(u, v, false);
                    }
                }
            }
        }
        for (Node node : currentAlgo.getNodes().values()) {
            drawNode(node, false);
        }

        if (lastResult != null && lastResult.path != null && !lastResult.path.isEmpty()) {
            for (int i = 0; i < lastResult.path.size() - 1; i++) {
                Node a = lastResult.path.get(i);
                Node b = lastResult.path.get(i + 1);
                drawLine(a, b, true);
            }
            drawStartEndNode(lastResult.path.get(0), Color.GREEN);
            drawStartEndNode(lastResult.path.get(lastResult.path.size() - 1), Color.BLUE);
        }
    }

    private void drawLine(Node u, Node v, boolean isPath) {
        Line line = new Line(
                toScreenX(u.getLon()), toScreenY(u.getLat()),
                toScreenX(v.getLon()), toScreenY(v.getLat())
        );
        line.setStrokeWidth(isPath ? 2.0 : 1.0);
        line.setStroke(isPath ? Color.YELLOW : Color.GRAY);
        line.setStrokeLineCap(StrokeLineCap.ROUND);

        mapLayer.getChildren().add(line);
    }

    private void drawNode(Node node, boolean isPath) {
        double raduis = isPath ? 3 : 1;

        Circle circle = new Circle(toScreenX(node.getLon()), toScreenY(node.getLat()), raduis);
        circle.setFill(Color.RED);
        circle.setMouseTransparent(false);
        circle.setUserData(node);

        circle.setOnMouseClicked(event -> {
            event.consume();
            handleNodeClick((Node) circle.getUserData());
        });

        circle.setOnMouseEntered(event -> {
            if (!Objects.equals(node.getId(), selectedStart) && !Objects.equals(node.getId(), selectedEnd)) {
                if (circle.equals(Color.RED)) {
                    circle.setStroke(Color.YELLOW);
                    circle.setStrokeWidth(0.5);
                } else if (circle.equals(Color.BLUE) || circle.equals(Color.GREEN)) {
                    circle.setStroke(Color.BLACK);
                    circle.setStrokeWidth(0.5);
                }
            } else {
                circle.setStroke(Color.TRANSPARENT);
            }
        });

        circle.setOnMouseExited(mouseEvent -> {
            if (!Objects.equals(node.getId(), selectedStart) &&
                    !Objects.equals(node.getId(), selectedEnd)) {
                circle.setStroke(Color.TRANSPARENT);
                circle.setStrokeWidth(1);
            }
        });

        mapLayer.getChildren().add(circle);
        nodeCircles.put(node.getId(), circle);
    }

    private void drawStartEndNode(Node node, Color color) {
        Circle circle = new Circle(toScreenX(node.getLon()), toScreenY(node.getLat()), 5);
        circle.setFill(color);
        circle.setStroke(Color.BLACK);
        mapLayer.getChildren().add(circle);
    }

    private void animatePathDrawingSmooth(List<Node> path) {
        if (path == null || path.size() < 2) return;

        final int[] currentIndex = {0};
        final double segmentDelay = 80;

        pathAnimation = new Timeline();
        pathAnimation.setCycleCount(1);

        for (int i = 0; i < path.size() - 1; i++) {
            final int idx = i;
            KeyFrame keyFrame = new KeyFrame(
                    Duration.millis(segmentDelay * (i + 1)),
                    event -> {
                        if (!isPathBuilding || selectedStart == null || selectedEnd == null) {
                            return;
                        }

                        Node a = path.get(idx);
                        Node b = path.get(idx + 1);

                        drawStartEndNode(path.get(0), Color.GREEN);

                        Line line = new Line(
                                toScreenX(a.getLon()), toScreenY(a.getLat()),
                                toScreenX(b.getLon()), toScreenY(b.getLat())
                        );
                        line.setStrokeWidth(2.0);
                        line.setStroke(Color.YELLOW);
                        line.setStrokeLineCap(StrokeLineCap.ROUND);

                        line.setOpacity(0);
                        mapLayer.getChildren().add(line);

                        Timeline fade = new Timeline(
                                new KeyFrame(Duration.ZERO, new KeyValue(line.opacityProperty(), 0)),
                                new KeyFrame(Duration.millis(300), new KeyValue(line.opacityProperty(), 1))
                        );
                        fade.play();

                        if (idx == path.size() - 2) {
                            Timeline markerDelay = new Timeline(
                                    new KeyFrame(Duration.millis(300), e -> {
                                        drawStartEndNode(path.get(path.size() - 1), Color.BLUE);
                                    })
                            );
                            markerDelay.play();
                        }
                    }
            );
            pathAnimation.getKeyFrames().add(keyFrame);
        }

        pathAnimation.setOnFinished(e -> isPathBuilding = false);
        pathAnimation.play();
    }

    private double toScreenX(double lon) {
        double width = 1000;
        return (lon - minLon) / (maxLon - minLon) * width;
    }

    private double toScreenY(double lat) {
        double height = 800;
        return (lat - minLat) / (maxLat - minLat) * height;
    }

    private void handleNodeClick(Node node) {
        long nodeId = node.getId();

        if (Objects.equals(nodeId, selectedStart) || Objects.equals(nodeId, selectedEnd)) {
            resetSelection();
            return;
        }
        if (isSelectingStart) {
            if (selectedStart != null) {
                updateNodeStyle(selectedStart, Color.RED, 0, Color.RED);
            }
            if (selectedEnd != null) {
                updateNodeStyle(selectedEnd, Color.RED, 0, Color.RED);
            }
            clearPath();

            selectedStart = nodeId;
            updateNodeStyle(nodeId, Color.GREEN, NODE_CLICK_RADIUS, Color.BLACK);
            isSelectingStart = false;
        } else {
            if (selectedEnd != null) {
                updateNodeStyle(selectedEnd, Color.RED, 0, Color.RED);
            }
            clearPath();

            selectedEnd = nodeId;
            updateNodeStyle(nodeId, Color.BLUE, NODE_CLICK_RADIUS, Color.BLACK);

            if (selectedStart != null && selectedEnd != null) {
                buildRoute();
            }

            isSelectingStart = true;
        }

    }

    private void updateNodeStyle(long nodeId, Color color, double radius, Color stroke) {
        Circle circle = nodeCircles.get(nodeId);
        if (circle != null) {
            circle.setFill(color);
            circle.setRadius(radius);
            circle.setStroke(stroke);
            circle.setStrokeWidth(0.5);
        }
    }

    private void resetSelection() {
        isPathBuilding = false;
        stopAnimation();

        if (selectedStart != null) {
            updateNodeStyle(selectedStart, Color.RED, 1, Color.RED);
        }
        if (selectedEnd != null) {
            updateNodeStyle(selectedEnd, Color.RED, 1, Color.RED);
        }
        clearPath();
        selectedStart = null;
        selectedEnd = null;
        isSelectingStart = true;
        lastResult = null;
    }

    private void clearPath() {
        List<javafx.scene.Node> toRemove = new ArrayList<>();
        for (javafx.scene.Node node : mapLayer.getChildren()) {
            if (node instanceof Line) {
                Line line = (Line) node;
                if (Color.YELLOW.equals(line.getStroke())) {
                    toRemove.add(node);
                }
            } else if (node instanceof Circle) {
                Circle circle = (Circle) node;
                if (Color.GREEN.equals(circle.getFill()) || Color.BLUE.equals(circle.getFill())) {
                    toRemove.add(node);
                }
            }
        }
        mapLayer.getChildren().removeAll(toRemove);
    }

    private void buildRoute() {
        if (isPathBuilding) {
            return;
        }

        clearPath();

        lastResult = currentAlgo.findPath(selectedStart, selectedEnd);

        if (lastResult != null && lastResult.path != null && lastResult.path.size() > 1) {
            isPathBuilding = true;
            animatePathDrawingSmooth(lastResult.path);

        } else {
            System.out.println("Path not found");
            if (selectedStart != null) {
                updateNodeStyle(selectedStart, Color.GREEN, NODE_CLICK_RADIUS, Color.BLACK);
            }
            if (selectedEnd != null) {
                updateNodeStyle(selectedEnd, Color.BLUE, NODE_CLICK_RADIUS, Color.BLACK);
            }
        }
        compareAlgorithms();
    }

    private void compareAlgorithms() {
        if (selectedStart == null && selectedEnd == null) {
            return;
        }
        long startDijkstra = System.nanoTime();
        dijkstraAlgo.findPath(selectedStart, selectedEnd);
        long endDijkstra = System.nanoTime();

        long startAStar = System.nanoTime();
        aStarAlgo.findPath(selectedStart, selectedEnd);
        long endAStar = System.nanoTime();

        double timeDijkstra = (endDijkstra - startDijkstra) / 1_000_000.0;
        double timeAStar = (endAStar - startAStar) / 1_000_000.0;

        System.out.printf("Dijkstra=%.2fms, A*=%.2fms, Speedup=%.1fx%n",
                timeDijkstra, timeAStar, timeDijkstra / timeAStar);
    }

    private Group createGroupControls() {
        Group controls = new Group();
        toggleAlgoButton = new Button();
        toggleAlgoButton.setLayoutX(10);
        toggleAlgoButton.setLayoutY(10);
        toggleAlgoButton.setText("Algorithm Dijikstra");
        toggleAlgoButton.setStyle(
                "-fx-background-color: #1fc4e1; " +
                        "-fx-font-size: 12px; " +
                        "-fx-padding: 8 16; " +
                        "-fx-cursor: hand;"
        );

        toggleAlgoButton.setOnAction(event -> toggleAlgorithm());

        controls.getChildren().add(toggleAlgoButton);
        return controls;
    }

    private void toggleAlgorithm() {
        useAStar = !useAStar;
        if (useAStar) {
            toggleAlgoButton.setText("Algo A*");
            toggleAlgoButton.setStyle("-fx-background-color: #00ff73;");
            currentAlgo = aStarAlgo;
        } else {
            toggleAlgoButton.setText("Algo Dijikstra");
            toggleAlgoButton.setStyle("-fx-background-color: #1fc4e1;");
            currentAlgo = dijkstraAlgo;
        }
        if (selectedStart != null && selectedEnd != null) {
            stopAnimation();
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

    public void stopAnimation() {
        if (pathAnimation != null) {
            pathAnimation.stop();
            pathAnimation = null;
        }
        isPathBuilding = false;

    }

    @Override
    public void start(Stage stage) {
        Scene scene = new Scene(mapLayer, 1280, 720);
        InitMap();

        Group controls = createGroupControls();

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


