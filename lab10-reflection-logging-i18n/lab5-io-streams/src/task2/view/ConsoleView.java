package task2.view;

import task2.model.Shape;
import util.I18n;

import java.util.Locale;

/** Представлення: лише виводить дані в консоль (тексти беруться з I18n), логіки обробки не містить. */
public class ConsoleView {

    public void showTitle(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }

    public void showShapes(Shape[] shapes) {
        for (int i = 0; i < shapes.length; i++) {
            System.out.println((i + 1) + ". " + shapes[i]);
        }
    }

    public void showDrawing(Shape[] shapes) {
        for (Shape shape : shapes) {
            shape.draw();
        }
    }

    public void showArea(String label, double area) {
        System.out.println(String.format(Locale.US, "%s: %.2f", label, area));
    }

    public void showMenu() {
        System.out.println();
        System.out.println("=== " + I18n.get("menu.title") + " ===");
        for (int i = 1; i <= 9; i++) {
            System.out.println(i + " — " + I18n.get("menu." + i));
        }
        System.out.println("0 — " + I18n.get("menu.0"));
        System.out.print(I18n.get("prompt.choice") + ": ");
    }

    public void showMessage(String message) {
        System.out.println(message);
    }

    public void showError(String message) {
        System.out.println(I18n.get("error.prefix") + ": " + message);
    }
}
