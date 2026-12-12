package org.example;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.stream.Stream;

public class FileManager {
    public void run() throws IOException {
        Path surname = Path.of("leukhina");
        Files.createDirectories(surname);

        Path name = surname.resolve("Sonya");
        Files.createFile(name);

        Path dir1 = surname.resolve("dir1");
        Path dir2 = dir1.resolve("dir2");
        Path dir3 = dir2.resolve("dir3");
        Files.createDirectories(dir3);
        Files.copy(name, dir3.resolve(name.getFileName()), StandardCopyOption.REPLACE_EXISTING);

        Path file1 = dir1.resolve("file1");
        Files.createFile(file1);

        Path file2 = dir2.resolve("file2");
        Files.createFile(file2);

        try(Stream<Path> paths = Files.walk(surname)) { //рекурсивно все обошел
            paths.forEach(path -> {
                if (Files.isDirectory(path)) {
                    System.out.println("D: " + path.getFileName());
                } else if (Files.isRegularFile(path)) {
                    System.out.println("F: " + path.getFileName());
                }
            });
        }

        try(Stream<Path> paths = Files.walk(dir1)){
            paths.sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                            try{
                                Files.delete(path);
                            }catch (IOException e){
                                System.out.println("Ошибка:" + e);
                            }
            });
        }
    }
}
