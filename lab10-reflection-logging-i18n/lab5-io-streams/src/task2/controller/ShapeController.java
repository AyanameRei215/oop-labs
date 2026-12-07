package task2.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import task2.io.ShapeFileService;
import task2.model.Circle;
import task2.model.Rectangle;
import task2.model.Shape;
import task2.model.ShapeModel;
import task2.model.Triangle;
import task2.view.ConsoleView;
import util.I18n;
import util.Input;
import util.LanguageMenu;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Scanner;

/** Контролер: меню, введення з клавіатури та зв'язок моделі, представлення і файлового сервісу. */
public class ShapeController {

    private static final Logger LOG = LogManager.getLogger(ShapeController.class);

    private final ShapeModel model;
    private final ConsoleView view;
    private final ShapeFileService fileService;
    private final Scanner scanner;

    public ShapeController(ShapeModel model, ConsoleView view, ShapeFileService fileService, Scanner scanner) {
        this.model = model;
        this.view = view;
        this.fileService = fileService;
        this.scanner = scanner;
    }

    public void run() {
        LOG.info("Shapes application started, {} shapes in the set", model.getShapes().length);
        view.showTitle(I18n.get("shapes.initial"));
        view.showShapes(model.getShapes());

        while (true) {
            view.showMenu();
            if (!scanner.hasNextLine()) {
                LOG.warn("Input stream closed, leaving the shapes menu");
                return;
            }
            String line = scanner.nextLine().trim();
            int command;
            try {
                command = Integer.parseInt(line);
            } catch (NumberFormatException e) {
                LOG.warn("Menu input is not a number: \"{}\"", line);
                view.showError(I18n.format("error.command.notNumber", line));
                continue;
            }
            if (command == 0) {
                LOG.info("Leaving the shapes menu");
                return;
            }
            execute(command);
        }
    }

    private void execute(int command) {
        LOG.debug("Executing menu command {}", command);
        switch (command) {
            case 1:
                view.showTitle(I18n.get("shapes.set"));
                view.showShapes(model.getShapes());
                break;
            case 2:
                view.showTitle(I18n.get("shapes.drawing"));
                view.showDrawing(model.getShapes());
                break;
            case 3:
                view.showArea(I18n.get("shapes.total"), model.totalArea());
                break;
            case 4:
                showAreaByType();
                break;
            case 5:
                model.sortByArea();
                LOG.info("Shapes sorted by area");
                view.showTitle(I18n.get("shapes.sortArea"));
                view.showShapes(model.getShapes());
                break;
            case 6:
                model.sortByColor();
                LOG.info("Shapes sorted by color");
                view.showTitle(I18n.get("shapes.sortColor"));
                view.showShapes(model.getShapes());
                break;
            case 7:
                saveToFile();
                break;
            case 8:
                loadFromFile();
                break;
            case 9:
                LanguageMenu.run(scanner);
                break;
            default:
                LOG.warn("Unknown menu command {}", command);
                view.showError(I18n.format("error.command.unknown", command));
        }
    }

    private void showAreaByType() {
        String name = Input.ask(scanner, I18n.get("shapes.askType") + ": ");
        Class<? extends Shape> type = parseType(name);
        if (type == null) {
            LOG.warn("Unknown shape type entered: \"{}\"", name);
            view.showError(I18n.format("error.type.unknown", name));
            return;
        }
        int count = model.countByType(type);
        if (count == 0) {
            LOG.info("No shapes of type {} in the set", type.getSimpleName());
            view.showMessage(I18n.format("shapes.noneOfType", type.getSimpleName()));
            return;
        }
        LOG.debug("Calculating the total area of {} shapes of type {}", count, type.getSimpleName());
        view.showArea(I18n.format("shapes.totalByType", type.getSimpleName(), count),
                model.totalAreaByType(type));
    }

    private Class<? extends Shape> parseType(String name) {
        switch (name.toLowerCase()) {
            case "rectangle":
                return Rectangle.class;
            case "triangle":
                return Triangle.class;
            case "circle":
                return Circle.class;
            default:
                return null;
        }
    }

    private void saveToFile() {
        String path = Input.ask(scanner, I18n.get("file.askSave") + ": ");
        if (path.isEmpty()) {
            LOG.warn("Empty file path entered for saving");
            view.showError(I18n.get("error.path.empty"));
            return;
        }
        try {
            LOG.info("Saving {} shapes to {}", model.getShapes().length, path);
            fileService.save(model.getShapes(), path);
            LOG.info("Shapes saved to {}", path);
            view.showMessage(I18n.format("file.saved", model.getShapes().length, new File(path).getAbsolutePath()));
        } catch (IOException e) {
            LOG.error("Failed to save shapes to {}", path, e);
            view.showError(I18n.format("error.save", e.getMessage()));
        }
    }

    private void loadFromFile() {
        String path = Input.ask(scanner, I18n.get("file.askLoad") + ": ");
        if (path.isEmpty()) {
            LOG.warn("Empty file path entered for loading");
            view.showError(I18n.get("error.path.empty"));
            return;
        }
        try {
            LOG.info("Loading shapes from {}", path);
            Shape[] loaded = fileService.load(path);
            model.setShapes(loaded);
            LOG.info("Loaded {} shapes from {}", loaded.length, path);
            view.showMessage(I18n.format("file.loaded", loaded.length, new File(path).getAbsolutePath()));
            view.showShapes(loaded);
        } catch (FileNotFoundException e) {
            LOG.error("File not found or not accessible: {}", path, e);
            view.showError(I18n.format("error.notFound", path));
        } catch (IOException e) {
            LOG.error("Failed to read shapes from {}", path, e);
            view.showError(I18n.format("error.read", e.getMessage()));
        } catch (ClassNotFoundException e) {
            LOG.error("Unknown class in file {}", path, e);
            view.showError(I18n.format("error.unknownClass", e.getMessage()));
        }
    }
}
