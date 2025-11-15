package Decorator;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class ColorDecorator extends ShapeDecorator {
    private Color strokeColor;

    public ColorDecorator(Shape shape, Color strokeColor) {
        super(shape);
        this.strokeColor = strokeColor;
    }

    @Override
    public void draw(GraphicsContext gc) {
        gc.setStroke(strokeColor);  // change stroke color
        decoratedShape.draw(gc);    // draw the base shape
    }
}
