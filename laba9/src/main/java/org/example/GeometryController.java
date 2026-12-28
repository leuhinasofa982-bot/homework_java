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
        view.setFill(Color.PINK);

        double x = random.nextDouble() *
                (canvas.getWidth() - rectangle.getWidth());
        double y = random.nextDouble() *
                (canvas.getHeight() - rectangle.getLength());
        //где находится на холсте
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
        view.setFill(Color.TEAL);

        double x = radius + random.nextDouble() *
                (canvas.getWidth() - 2 * radius);
        double y = radius + random.nextDouble() *
                (canvas.getHeight() - 2 * radius);
        view.setLayoutX(x);
        view.setLayoutY(y);

        view.setUserData(circle);
        canvas.getChildren().add(view);
    }
    @FXML
    private void clearCanvas(){
        canvas.getChildren().clear();
    }
}
