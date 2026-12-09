package org.example;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {
    public static void main(String[] args) throws IOException {
        Gson gson = new Gson();

        try(FileReader reader = new FileReader("src/main/resources/books.json")){
            Type type = new TypeToken<List<Visitor>>() {}.getType(); //тк лист посетителей, чтобы gson знал во что преобразовывать
            List<Visitor> visitors = gson.fromJson(reader, type);
            //-----------------------------------------------------
            //1
            System.out.println("Список:");
            visitors.stream().forEach(System.out::println);
            System.out.println();
            System.out.println("Количество:");
            System.out.println(visitors.stream().count());
            System.out.println();
            //2
            System.out.println("Книги:");
            List<Book> books = visitors.stream().flatMap(person -> person.getFavoriteBooks().stream())
                    .distinct().collect(Collectors.toList()); //stream в лямбде, тк книги тоже - поток, получается много потоков
            books.stream().forEach(System.out::println);
            System.out.println();
            System.out.println("Количество:");
            System.out.println(books.stream().count());
            System.out.println();
            //3
            System.out.println("Отсортированные книги:");
            books.stream().sorted(Comparator.comparingInt(book -> book.getPublishingYear()))
                    .forEach(System.out::println);
            System.out.println();
            //4
            boolean result = books.stream().anyMatch(book -> book.getAuthor().equals("Jane Austen"));
            System.out.println(result);
            System.out.println();
            //5
            Optional<Integer> maxCountVBooks = visitors.stream()
                    .map(person -> person.getFavoriteBooks().size())
                    .max(Integer::compareTo);
            System.out.println("Максимальное количество добавленных книг:");
            System.out.println(maxCountVBooks.orElse(0));
            System.out.println();
            //6
            double avg = visitors.stream().mapToInt(person -> person.getFavoriteBooks().size())
                            .average().orElse(0.0); //среднее значение количества книг у каждого
            System.out.println("Все сообщения:");
            visitors.stream().filter(person -> person.getSubscribed().equals(true))
                    .filter(person -> person.getFavoriteBooks().size() > avg)
                    .map(person -> new SmsMessage(person.getPhone(), "you are a bookworm"))
                    .forEach(System.out::println);
            visitors.stream().filter(person -> person.getSubscribed().equals(true))
                    .filter(person -> person.getFavoriteBooks().size() < avg)
                    .map(person -> new SmsMessage(person.getPhone(), "read more"))
                    .forEach(System.out::println);
            visitors.stream().filter(person -> person.getSubscribed().equals(true))
                    .filter(person -> person.getFavoriteBooks().size() == avg)
                    .map(person -> new SmsMessage(person.getPhone(), "fine"))
                    .forEach(System.out::println);
        }
    }
}
