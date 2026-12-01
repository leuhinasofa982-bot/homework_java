package app;

import exceptions.InvalidParameterException;
import geometry2d.Circle;
import geometry2d.Figure;
import geometry2d.Rectangle;
import geometry3d.Cylinder;
import storage.FileActionsWithSerialisation;
import storage.TextFileActions;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

public class Main {
    public void main(String[] args){
        TextFileActions newFile = new TextFileActions();
        try {
            List<Figure> newFileList = newFile.read(Path.of(args[0]));
            if(newFileList.isEmpty()){
                throw new InvalidParameterException("Список пуст!");
            }
            for (Figure figure : newFileList) {
                System.out.println(figure); //автоматически вызывает toString()
                System.out.println("Площадь: " + figure.area());
                System.out.println("Периметр: " + figure.perimeter());
            }
            //------------------------------------------------------------------
            Random random = new Random();
            int randomFigureNum = random.nextInt(newFileList.size());
            Cylinder cylinder = new Cylinder(newFileList.get(randomFigureNum), 10);
            System.out.println("Основание: " + cylinder.getBase());
            System.out.println("Высота: " + cylinder.getHeight());
            System.out.println("Объем: " + cylinder.volume());
            //------------------------------------------------------------------
            FileActionsWithSerialisation finalFile = new FileActionsWithSerialisation();
            finalFile.write(Path.of(args[1]), newFileList);
        } catch (Exception e){
            System.out.println("Ошибка чтения файла: " + e.getMessage());
        }
    }
}