package org.example;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class Invoker {
    public void runMethods()
            throws InvocationTargetException, IllegalAccessException { //в методе исключение, метода нет
        MyClass clazz = new MyClass();
        Method[] methods = clazz.getClass().getDeclaredMethods();

        for (Method method : methods) {
            int modifiers = method.getModifiers(); //число-код модификатора
            if ((Modifier.isPrivate(modifiers) || Modifier.isProtected(modifiers))
                    && method.isAnnotationPresent(Repeat.class)) {
                Repeat annotation = method.getAnnotation(Repeat.class);
                int countAnnotation = annotation.times(); //число в аннотации, параметр
                method.setAccessible(true);
                for (int i = 0; i < countAnnotation; i++) {
                    Object result = new Object();
                    if(method.getParameterCount() == 2) {
                        result = method.invoke(clazz, 10, -3);
                    } else if (method.getParameterCount() == 1) {
                        result = method.invoke(clazz, 10);
                    }
                    System.out.println(method.getName() + ": " + result);
                }
            }
        }
    }
}
