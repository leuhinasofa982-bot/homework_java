package org.example;

import geometry2d.Circle;
import geometry2d.Rectangle;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Shape;
import javafx.scene.input.MouseButton;
import java.util.Random;
import javafx.geometry.Point2D;


public class GeometryController {
    @FXML
    private Pane canvas;

    private static final double margin = 15;
    private final Random random = new Random();
    //расстояние от курсора до точки отсчета курсора
    private double offsetX;
    private double offsetY;

    @FXML
    private void addRectangle(){
        int length = random.nextInt(30, 151);
        int width = random.nextInt(30, 151);
        Rectangle rectangle = new Rectangle(length, width); //хранит параметры\

        javafx.scene.shape.Rectangle view =
                new javafx.scene.shape.Rectangle(
                        rectangle.getLength(),
                        rectangle.getWidth()
                        ); //новый объект, отображает фигуру на экране
        view.setFill(randomColor());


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
        int radius = random.nextInt(20, 76);
        Circle circle = new Circle(radius);

        javafx.scene.shape.Circle view =
                new javafx.scene.shape.Circle(
                        circle.getRadius());
        view.setFill(randomColor());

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

                //желаемые координаты
                double x = newMouse.getX() - offsetX;
                double y = newMouse.getY() - offsetY;

                restrictPosition(view, x, y);
            }
        });
    }

    private void restrictPosition(Shape view, double x, double y) {
        Bounds bounds = view.getBoundsInLocal();

        double minX = margin - bounds.getMinX();
        double maxX = canvas.getWidth() - margin - bounds.getMaxX();

        double minY = margin - bounds.getMinY();
        double maxY = canvas.getHeight() - margin - bounds.getMaxY();

        x = Math.max(minX, Math.min(x, maxX));
        y = Math.max(minY, Math.min(y, maxY));

        view.setLayoutX(x);
        view.setLayoutY(y);
    }

    @FXML
    private void initialize() {
        canvas.widthProperty().addListener(
                (obs, oldWidth, newWidth) -> checkFiguresPosition()
        );

        canvas.heightProperty().addListener(
                (obs, oldHeight, newHeight) -> checkFiguresPosition()
        );
    }
    private void checkFiguresPosition() {
        for (Node node : canvas.getChildren()) {
            if (node instanceof Shape shape) {
                restrictPosition(
                        shape,
                        shape.getLayoutX(),
                        shape.getLayoutY()
                );
            }
        }
    }
}
