package org.example;

import geometry2d.Circle;
import geometry2d.Rectangle;
import javafx.fxml.FXML;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;


public class GeometryController {
    @FXML
    private Pane canvas;
    private final Random random = new Random();

    @FXML
    private void addRectangle(){
        int length = ThreadLocalRandom.current().nextInt(30, 151);
        int width = ThreadLocalRandom.current().nextInt(30, 151);
        Rectangle rectangle = new Rectangle(length, width); //хранит параметры\

        javafx.scene.shape.Rectangle view =
                new javafx.scene.shape.Rectangle(
                        rectangle.getLength(),
                        rectangle.getWidth()
                        ); //новый объект, отображает фигуру на экране
        view.setFill(randomColor());

        double margin = 15;
        double maxX = canvas.getWidth() - view.getWidth() - 2 * margin;
        double maxY = canvas.getHeight() - view.getHeight() - 2 * margin;
        if (maxX < 0 || maxY < 0) {
            return;
        }

        double x = margin + random.nextDouble() * maxX;
        double y = margin + random.nextDouble() * maxY;
        //где на холсте
        view.setLayoutX(x);
        view.setLayoutY(y);

        view.setUserData(rectangle); //связь между графическим и математическим объектами
        canvas.getChildren().add(view);
    }
    @FXML
    private void addCircle(){
        int radius = ThreadLocalRandom.current().nextInt(20, 76);
        Circle circle = new Circle(radius);

        javafx.scene.shape.Circle view =
                new javafx.scene.shape.Circle(
                        circle.getRadius());
        view.setFill(randomColor());

        double margin = 15;
        double maxX = canvas.getWidth() - view.getRadius() * 2 - 2 * margin;
        double maxY = canvas.getHeight() - view.getRadius() * 2 - 2 * margin;
        if (maxX < 0 || maxY < 0) {
            return;
        }

        double x = margin + view.getRadius() + random.nextDouble() * maxX;
        double y = margin + view.getRadius() + random.nextDouble() * maxY;
        //где на холсте
        view.setLayoutX(x);
        view.setLayoutY(y);

        view.setUserData(circle);
        canvas.getChildren().add(view);
    }
    @FXML
    private void clearCanvas(){
        canvas.getChildren().clear();
    }

    private Color randomColor(){
        int red = random.nextInt(256);
        int green = random.nextInt(256);
        int blue = random.nextInt(256);

        return Color.rgb(red, green, blue);
    }
}
