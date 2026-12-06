package geometry2d;
import exceptions.InvalidParameterException;
import geometry3d.Cylinder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class RectangleTest {
    private static final double DELTA = 1e-9;

    //Методы
    @Test
    void areaOfRectangle1() {
        Rectangle rectangle = new Rectangle(3.0, 4.0);

        assertEquals(12.0, rectangle.area(), DELTA);
    }

    @Test
    void perimeterOfRectangle1() {
        Rectangle rectangle = new Rectangle(3.0, 4.0);

        assertEquals(14.0, rectangle.perimeter(), DELTA);
    }

    @Test
    void toStringOfRectangle(){
        Rectangle rectangle = new Rectangle(2.1, 5.1);
        String text = rectangle.toString();

        assertTrue(text.contains("Rectangle"), text);
        assertTrue(text.contains("2.1"), text);
        assertTrue(text.contains("5.1"), text);
    }
    //--------------------------------------------------------
    //квадрат
    @Test
    void areaOfRectangle2() {
        Rectangle rectangle = new Rectangle(4.0, 4.0);

        assertEquals(16.0, rectangle.area(), DELTA);
    }

    @Test
    void perimeterOfRectangle2() {
        Rectangle rectangle = new Rectangle(4.0, 4.0);

        assertEquals(16.0, rectangle.perimeter(), DELTA);
    }
    //---------------------------------------------------------
    //Конструкторы
    @Test
    void acceptedValue(){
        assertDoesNotThrow(() -> new Rectangle(10.0, 5.0));
    }

    @ParameterizedTest
    @ValueSource(doubles = {
            0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY
    })
    void invalidParameter1(double parameter) {
        assertThrows(InvalidParameterException.class, () -> new Rectangle(parameter, 10.0));
    }
    @ParameterizedTest
    @ValueSource(doubles = {
            0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY
    })
    void invalidParameter2(double parameter) {
        assertThrows(InvalidParameterException.class, () -> new Rectangle(4.0, parameter));
    }
    //--------------------------------------------------------------
    //Геттеры
    @Test
    void getter1(){
        Rectangle rectangle = new Rectangle(3.7, 4.9);

        assertEquals(3.7, rectangle.getLength(), DELTA);
    }
    @Test
    void getter2(){
        Rectangle rectangle = new Rectangle(5.1, 12.71);

        assertEquals(12.71, rectangle.getWidth(), DELTA);
    }
}
