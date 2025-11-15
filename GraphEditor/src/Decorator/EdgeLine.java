package Decorator;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class EdgeLine implements Shape {
    private final String id; // ✅ Identifiant unique de l’arête graphique
    private double startX, startY, endX, endY;
    private Color strokeColor;

    public EdgeLine(String id, double startX, double startY, double endX, double endY, Color strokeColor) {
        this.id = id;
        this.startX = startX;
        this.startY = startY;
        this.endX = endX;
        this.endY = endY;
        this.strokeColor = strokeColor;
    }

    @Override
    public void draw(GraphicsContext gc) {
        gc.setStroke(strokeColor);
        gc.setLineWidth(2);
        gc.strokeLine(startX, startY, endX, endY);
    }

    // ✅ Getters pour l'ID (et optionnellement les coordonnées)
    public String getId() {
        return id;
    }

    public void setStrokeColor(Color color) {
        this.strokeColor = color;
    }

    public Color getStrokeColor() {
        return strokeColor;
    }

    // (Optionnel) Getters pour les points
    public double getStartX() { return startX; }
    public double getStartY() { return startY; }
    public double getEndX() { return endX; }
    public double getEndY() { return endY; }
}
