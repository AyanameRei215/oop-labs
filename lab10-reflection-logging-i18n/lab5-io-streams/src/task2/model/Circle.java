package task2.model;

import util.I18n;

public class Circle extends Shape {

    private static final long serialVersionUID = 1L;

    private final double radius;

    public Circle(String shapeColor, double radius) {
        super(shapeColor);
        this.radius = radius;
    }

    @Override
    public double calcArea() {
        return Math.PI * radius * radius;
    }

    @Override
    public void draw() {
        System.out.println(I18n.format("draw.circle", radius, getShapeColor()));
    }

    @Override
    public String toString() {
        return "Circle [radius=" + radius + ", " + super.toString() + "]";
    }
}
