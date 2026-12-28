package org.example;

import geometry2d.Circle;
import geometry2d.Rectangle;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;
import javafx.scene.input.MouseButton;
import java.awt.*;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import javafx.geometry.Point2D;


public class GeometryController {
    @FXML
    private Pane canvas;
    private final Random random = new Random();
    //расстояние от курсора до точки отсчета курсора
    private double offsetX;
    private double offsetY;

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
        setupMouseEvents(view);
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
        setupMouseEvents(view);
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

    private void setupMouseEvents(Shape view){
        view.setOnMousePressed(event -> { //при нажатии мыши
            if (event.getButton() == MouseButton.PRIMARY) {
                view.toFront();

                Point2D mouse = canvas.sceneToLocal( //пересчитывает координаты относительно canvas
                        event.getSceneX(),
                        event.getSceneY()
                );
                //разница от начала фигуры и мыши
                offsetX = mouse.getX() - view.getLayoutX();
                offsetY = mouse.getY() - view.getLayoutY();
            }
            if ( event.getButton() == MouseButton.SECONDARY){
                view.setFill(randomColor());
            }
        });

        view.setOnMouseDragged(event -> {
            if(event.isPrimaryButtonDown()){
                Point2D newMouse = canvas.sceneToLocal(
                        event.getSceneX(),
                        event.getSceneY()
                );

                double x, y; //желаемые координаты
                x = newMouse.getX() - offsetX;
                y = newMouse.getY() - offsetY;

                double margin = 15;
                Bounds bounds = view.getBoundsInLocal();

                double minX = margin - bounds.getMinX();
                double maxX = canvas.getWidth() - margin - bounds.getMaxX();
                double minY = margin - bounds.getMinY();
                double maxY = canvas.getHeight() - margin - bounds.getMaxY();

                if(x < minX) {
                    x = minX;
                }
                if(x > maxX){
                    x = maxX;
                }
                if(y < minY) {
                    y = minY;
                }
                if(y > maxY){
                    y = maxY;
                }

                view.setLayoutX(x);
                view.setLayoutY(y);
            }
        });
    }
}
