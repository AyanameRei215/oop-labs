package task2.io;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import task2.model.Shape;
import util.I18n;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/** Робота з файлами: збереження і читання набору фігур об'єктними потоками (серіалізація за замовчуванням). */
public class ShapeFileService {

    private static final Logger LOG = LogManager.getLogger(ShapeFileService.class);

    /** Записує набір фігур у файл. Відсутні каталоги в шляху створюються. */
    public void save(Shape[] shapes, String path) throws IOException {
        File file = new File(path).getAbsoluteFile();
        File parent = file.getParentFile();
        if (parent != null && parent.mkdirs()) {
            LOG.debug("Created missing directory {}", parent);
        }
        LOG.debug("Opening {} for writing", file);
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(file)))) {
            for (int i = 0; i < shapes.length; i++) {
                LOG.trace("Serializing shape {}: {}", i, shapes[i]);
            }
            out.writeObject(shapes);
        }
        LOG.debug("Wrote {} shapes, {} bytes", shapes.length, file.length());
    }

    /** Читає набір фігур з файлу. */
    public Shape[] load(String path) throws IOException, ClassNotFoundException {
        LOG.debug("Opening {} for reading", path);
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(path)))) {
            Object object = in.readObject();
            if (!(object instanceof Shape[])) {
                LOG.warn("File {} does not contain Shape[] (found {})", path, object == null ? "null" : object.getClass().getName());
                throw new InvalidObjectException(I18n.get("error.notShapes"));
            }
            Shape[] shapes = (Shape[]) object;
            LOG.debug("Read {} shapes", shapes.length);
            return shapes;
        }
    }
}
