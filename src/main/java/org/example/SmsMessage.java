package org.example;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor //создает конструктор, который принимает все аргументы
public class SmsMessage {
    private String phoneNumber;
    private String message;
}
