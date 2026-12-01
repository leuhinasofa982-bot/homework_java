package storage;

import exceptions.FileReadException;
import geometry2d.Figure;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface FileActions {
    List<Figure> read(Path path) throws IOException, ClassNotFoundException, FileReadException;
    void write(Path path, List<Figure> figures) throws IOException;
}
