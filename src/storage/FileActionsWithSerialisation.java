package storage;

import exceptions.FileReadException;
import geometry2d.Figure;

import java.io.*;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FileActionsWithSerialisation implements FileActions{
    @Override
    public List<Figure> read(Path path) throws IOException, ClassNotFoundException, FileReadException{
        try(FileInputStream fileInputStream = new FileInputStream(path.toFile());
            ObjectInputStream objectInputStream = new ObjectInputStream(fileInputStream)){
            Object object = objectInputStream.readObject();
            if(!(object instanceof List<?> list)){
                throw new IOException("Файл не содержит список фигур");
            }
            List<Figure> figures = new ArrayList<>();
            for(Object item : list){
                if(!(item instanceof Figure)){
                    throw  new IOException("В списке не фигура");
                }
                figures.add((Figure) item);
            }
            return figures;
        }
    }
    @Override
    public void write(Path path, List<Figure> figures) throws IOException{
        try(FileOutputStream outPutStream = new FileOutputStream(path.toFile()); //первый поток записывает данные в файл
            ObjectOutputStream objectOutputStream = new ObjectOutputStream(outPutStream)) {
            //второй - преобразует объекты в байты и передает FileOutputStream
            objectOutputStream.writeObject(figures);
        }
    } //Записывает данные не как строки, а как объекты
}
