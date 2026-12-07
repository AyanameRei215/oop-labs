package task2.model;

import util.I18n;

public class Triangle extends Shape {

    private static final long serialVersionUID = 1L;

    private final double base;
    private final double height;

    public Triangle(String shapeColor, double base, double height) {
        super(shapeColor);
        this.base = base;
        this.height = height;
    }

    @Override
    public double calcArea() {
        return 0.5 * base * height;
    }

    @Override
    public void draw() {
        System.out.println(I18n.format("draw.triangle", base, height, getShapeColor()));
    }

    @Override
    public String toString() {
        return "Triangle [base=" + base + ", height=" + height + ", " + super.toString() + "]";
    }
}
