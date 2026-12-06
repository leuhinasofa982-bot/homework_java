package geometry2d;

import org.junit.jupiter.api.Test;
import exceptions.InvalidParameterException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class CircleTest {
    private static final double DELTA = 1e-9;

    //Методы
    @Test
    void areaOfCircle1(){
        Circle circle = new Circle(5.0);

        assertEquals(78.53975, circle.area(), DELTA);
    }
    @Test
    void perimeterOfCircle1(){
        Circle circle = new Circle(5.0);

        assertEquals(31.4159, circle.perimeter(), DELTA);
    }

    @Test
    void areaOfCircle2(){
        Circle circle = new Circle(32.0);

        assertEquals(3216.98816, circle.area(), DELTA);
    }
    @Test
    void perimeterOfCircle2(){
        Circle circle = new Circle(32.0);

        assertEquals(201.06176, circle.perimeter(), DELTA);
    }

    @Test
    void toStringOfCircle(){
        Circle circle = new Circle(3.6);
        String text = circle.toString();

        assertTrue(text.contains("Circle"), text);
        assertTrue(text.contains("3.6"), text);
    }
    //-------------------------------------------------------------
    //Конструкторы
    @Test
    void acceptedValue(){
        assertDoesNotThrow(() -> new Circle(10.0));
    }
    @ParameterizedTest
    @ValueSource(doubles = {
            0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY
    })
    void invalidParameter(double parameter) {
        assertThrows(InvalidParameterException.class, () -> new Circle(parameter));
    }
    //--------------------------------------------------------------
    //Геттеры
    @Test
    void getter(){
        Circle circle = new Circle(3.6);

        assertEquals(3.6, circle.getRadius(), DELTA);
    }


}
