package task2.model;

import util.I18n;

public class Rectangle extends Shape {

    private static final long serialVersionUID = 1L;

    private final double width;
    private final double height;

    public Rectangle(String shapeColor, double width, double height) {
        super(shapeColor);
        this.width = width;
        this.height = height;
    }

    @Override
    public double calcArea() {
        return width * height;
    }

    @Override
    public void draw() {
        System.out.println(I18n.format("draw.rectangle", width, height, getShapeColor()));
    }

    @Override
    public String toString() {
        return "Rectangle [width=" + width + ", height=" + height + ", " + super.toString() + "]";
    }
}
