package org.example;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;

public class CalculatorController {
    @FXML
    private TextField display;

    @FXML
    private void handleNumber(ActionEvent event) {
        Button button = (Button) event.getSource();
        String number = button.getText();

        if(display.getText().equals("0")){
            display.setText(number);
        } else {
            display.appendText(number);
        }
    }
}
