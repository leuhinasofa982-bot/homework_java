package geometry3d;

import exceptions.InvalidParameterException;
import geometry2d.Circle;
import geometry2d.Rectangle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

public class CylinderTest {
    private static final double DELTA = 1e-9;
    //Конструкторы
    @Test
    void acceptedValue(){
        assertDoesNotThrow(() -> new Cylinder(new Circle(2.0), 10.0));
    }

    @ParameterizedTest
    @ValueSource(doubles = {
            0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY
    })
    void invalidParameter1(double parameter) {
        assertThrows(InvalidParameterException.class, () -> new Cylinder(new Circle(2.0), parameter));
    }
    @Test
    void invalidParameter2(){
        assertThrows(InvalidParameterException.class, () -> new Cylinder(null, 7.0));
    }

    //-----------------------------------------------------------------------
    //Методы
    @Test
    void volumeOfCylinder1(){
        Cylinder cylinder = new Cylinder(new Circle(2.0), 7.0);

        assertEquals(87.96452, cylinder.volume(), DELTA);
    }
    @Test
    void volumeOfCylinder2(){
        Cylinder cylinder = new Cylinder(new Rectangle(2.0, 5.0), 9.0);

        assertEquals(90, cylinder.volume(), DELTA);
    }

    @Test
    void toStringOfCylinder(){
        geometry3d.Cylinder cylinder = new Cylinder(new Circle(4.8), 5.3);
        String text = cylinder.toString();

        assertTrue(text.contains("Cylinder"), text);
        assertTrue(text.contains("5.3"), text);
    }
    //--------------------------------------------------------------
    //Геттеры
    @Test
    void getter1(){
        Cylinder cylinder = new Cylinder(new Circle(5.0), 16.9);

        assertEquals(16.9, cylinder.getHeight(), DELTA);
    }
    @Test
    void getter2(){
        Rectangle base = new Rectangle(4.0, 7.0);
        Cylinder cylinder = new Cylinder(base, 12.3);

        assertSame(base, cylinder.getBase());
    }
}
