// DrawingObserver.java
package Observer;

import Decorator.Circle;
import Decorator.ColorDecorator;
import Decorator.EdgeLine;
import Decorator.Shape;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import logger.Logger;
import model.Graph;

import java.util.*;
import java.util.function.Consumer;

public class DrawingObserver implements Observer {
    private Consumer<String> onNodeAdded;
    private final Canvas canvas;
    private final GraphicsContext gc;
    private final Graph graph;
    private final Map<Circle, String> circleIdMap = new HashMap<>();

    private String mode = null;
    private final List<Circle> nodeShapes = new ArrayList<>();
    private final List<Circle> selectedNodes = new ArrayList<>();
    private Color nodeColor = Color.LIGHTBLUE;
    private Color strokeColor = Color.BLACK;
    private Color edgeColor = Color.GRAY;

    private Deque<Runnable> undoStack;

    public DrawingObserver(Canvas canvas, Graph graph) {
        this.canvas = canvas;
        this.graph = graph;
        this.gc = canvas.getGraphicsContext2D();
        canvas.setOnMouseClicked(this::handleClick);
    }

    public void setUndoStack(Deque<Runnable> stack) {
        this.undoStack = stack;
    }

    @Override
    public void update(String action) {
        Logger.getInstance().log("Mode sélectionné : " + action);
        mode = action;
        selectedNodes.clear();
    }

    private void handleClick(MouseEvent e) {
        if (mode == null) return;
        double x = e.getX();
        double y = e.getY();

        switch (mode) {
            case "addNode" -> {
                drawNode(x, y);
                mode = null;
            }
            case "addEdge" -> {
                Circle c = findNearestNode(x, y);
                if (c != null) {
                    selectedNodes.add(c);
                    if (selectedNodes.size() == 2) {
                        drawEdge(selectedNodes.get(0), selectedNodes.get(1));
                        selectedNodes.clear();
                        mode = null;
                    }
                }
            }
        }
    }

    public void setOnNodeAdded(Consumer<String> callback) {
        this.onNodeAdded = callback;
    }

    private void drawNode(double x, double y) {
        String nodeId = "N" + nodeShapes.size();
        graph.addNode(nodeId);

        Circle node = new Circle(nodeId, x, y, 15, nodeColor, strokeColor);
        nodeShapes.add(node);
        circleIdMap.put(node, nodeId);

        Shape decorated = new ColorDecorator(node, node.getStrokeColor());
        decorated.draw(gc);

        Logger.getInstance().log(String.format(
            "Nœud %s décoré placé à : (%.1f, %.1f) - Remplissage : %s, Bordure : %s",
            nodeId, x, y,
            colorToName(node.getFillColor()),
            colorToName(node.getStrokeColor())));

        if (onNodeAdded != null) {
            onNodeAdded.accept(nodeId);
        }

        if (undoStack != null) {
            undoStack.push(() -> {
                nodeShapes.remove(node);
                circleIdMap.remove(node);
                graph.getNodes().remove(nodeId);
                gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
                redrawAll();
                Logger.getInstance().log("Annulation : suppression du nœud " + nodeId);
            });
        }
    }

    private void drawEdge(Circle c1, Circle c2) {
        String fromId = circleIdMap.get(c1);
        String toId = circleIdMap.get(c2);

        if (fromId != null && toId != null) {
            // Générer un ID unique basé sur le compteur actuel
            String edgeId = "E" + graph.getEdges().size();

            // Ajouter l’arête avec ID dans le graphe
            graph.addEdge(fromId, toId, 1.0); // La méthode Graph génère déjà un ID unique

            // Dessiner l’arête
            EdgeLine edgeLine = new EdgeLine(edgeId, c1.getX(), c1.getY(), c2.getX(), c2.getY(), edgeColor);
            Shape edge = new ColorDecorator(edgeLine, edgeColor);
            edge.draw(gc);

            Logger.getInstance().log(String.format(
                "Arc décoré ajouté [%s] de %s à %s - Couleur : %s",
                edgeId, fromId, toId, colorToName(edgeColor)));

            // Ajouter au undoStack
            if (undoStack != null) {
                undoStack.push(() -> {
                    graph.removeEdge(edgeId); // retire l’arête du modèle
                    gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
                    redrawAll(); // redessine les nœuds et arcs restants
                    Logger.getInstance().log("Annulation : arc supprimé de " + fromId + " à " + toId);
                });
            }
        }
    }



    private void redrawAll() {
        for (Circle c : nodeShapes) {
            Shape decorated = new ColorDecorator(c, c.getStrokeColor());
            decorated.draw(gc);
        }
    }

    private Circle findNearestNode(double x, double y) {
        for (Circle c : nodeShapes) {
            double dx = c.getX() - x;
            double dy = c.getY() - y;
            if (Math.sqrt(dx * dx + dy * dy) <= 20) return c;
        }
        return null;
    }

    public void setNodeColor(Color fillColor) {
        this.nodeColor = fillColor;
    }

    public void setStrokeColor(Color borderColor) {
        this.strokeColor = borderColor;
    }

    public void setEdgeColor(Color edgeColor) {
        this.edgeColor = edgeColor;
    }

    private String colorToName(Color color) {
        if (color.equals(Color.RED)) return "Red";
        if (color.equals(Color.BLUE)) return "Blue";
        if (color.equals(Color.GREEN)) return "Green";
        if (color.equals(Color.BLACK)) return "Black";
        if (color.equals(Color.WHITE)) return "White";
        if (color.equals(Color.YELLOW)) return "Yellow";
        if (color.equals(Color.LIGHTBLUE)) return "LightBlue";
        if (color.equals(Color.ORANGE)) return "Orange";
        return colorToHex(color);
    }

    private String colorToHex(Color color) {
        return String.format("#%02X%02X%02X",
            (int) (color.getRed() * 255),
            (int) (color.getGreen() * 255),
            (int) (color.getBlue() * 255));
    }
}