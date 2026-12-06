package storage;

import exceptions.FileReadException;
import geometry2d.Circle;
import geometry2d.Figure;
import geometry2d.Rectangle;
import geometry3d.Cylinder;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TextFileActions implements FileActions{

    @Override
    public List<Figure> read(Path path) throws IOException, ClassNotFoundException, FileReadException {
        List<String> inputFile = Files.readAllLines(path, StandardCharsets.UTF_8);
        List<Figure> figures = new ArrayList<>();
        int lineNum = 1;
        for(String line : inputFile){
            String[] parts = line.split(" ");
            try {
                if(!parts[0].equals("Circle") && !parts[0].equals("Rectangle")) {
                    throw new FileReadException("Ошибка формата: неизвестная фигура -> " + parts[0]
                            + ", строка: " + lineNum); //Здесь создаем новую ошибку с сообщением, подбрасываем его
                }
                Figure oneFigure = (parts[0].equals("Circle"))
                        ? new Circle(Double.parseDouble(parts[1]))
                        : new Rectangle(Double.parseDouble(parts[1]), Double.parseDouble(parts[2]));
                figures.add(oneFigure);
            } catch (FileReadException e) { //перехватываем ошибку с 27 строки
                System.out.println("Пропущена строка: " + lineNum + ". "+ e.getMessage()); //выводим то сообщение, которое подбросили
                lineNum++;
                continue; //пропускаем и переходим к другой строке
                /*Здесь не используем конструктор с причиной
                т.к. это наша ошибка, у нее нет причины*/
            } catch (NumberFormatException e) { //ловим системную, создаем свою с причиной(из системной)
                FileReadException wrapped = new FileReadException("Ошибка преобразования чисел: " + lineNum, e);
                System.out.println("Пропущена строка: " + lineNum + ". "+ wrapped.getMessage());
                System.out.println("Причина: " + wrapped.getCause());
                lineNum++;
                continue;
            }
            lineNum++;
        }
        return figures;
    }

    @Override
    public void write(Path path, List<Figure> figures) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)){
            for (Figure figure : figures) {
                String line = "";
                if(figure instanceof Circle) {
                    Circle c = (Circle) figure;
                    line = "Circle " + c.getRadius();
                } else if (figure instanceof Rectangle) {
                    Rectangle r = (Rectangle) figure;
                    line = "Rectangle " + r.getLength() + " " + r.getWidth();
                }
                writer.write(line);
                writer.newLine(); //перенос строки
            }

        }
    }
}
