package org.example;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;

public class CalculatorController {
    @FXML
    private TextField display;

    private double firstNumber;
    private String operator;
    private boolean newNumber;
    //----------------------------------------------------
    @FXML
    private void handleNumber(ActionEvent event) {
        Button button = (Button) event.getSource();
        String number = button.getText();

        if(display.getText().equals("0")
                || newNumber == true){
            display.setText(number);
        } else {
            display.appendText(number);
        }
        newNumber = false;
    }
    @FXML
    private void handleDecimal(){
        if(!display.getText().contains(".")){
            display.appendText(".");
        }
    }
    @FXML
    private void handleSign(){
        if(display.getText().startsWith("-")){
            display.setText(display.getText().substring(1));
        } else if (display.getText().equals("0")) {
            return;
        } else {
            display.setText("-" + display.getText());
        }
    }
    //---------------------------------------------------
    @FXML
    private void handleClear(ActionEvent event){
        Button button = (Button) event.getSource();
        if(button.getText().equals("AC")
                || display.getText().length() == 1
                || (display.getText().startsWith("-") && display.getText().length() == 2)){
            display.setText("0");
        } else {
            display.setText(display.getText()
                    .substring(0, display.getText().length() - 1));
        }
    }
    //------------------------------------------------------
    @FXML
    private void handleOperation(ActionEvent event){
        Button button = (Button) event.getSource();

        operator = button.getText();
        firstNumber = Double.parseDouble(display.getText());
        newNumber = true;
    }
    @FXML
    private void handleEquals() {
        double secondNumber = Double.parseDouble(display.getText());
        double result = 0;

        if (operator == null){
            return;
        }

        switch (operator) {
            case "+":
                result = firstNumber + secondNumber;
                break;
            case "−":
                result = firstNumber - secondNumber;
                break;
            case "×":
                result = firstNumber * secondNumber;
                break;
            case "÷":
                if(secondNumber != 0.0){
                    result = firstNumber / secondNumber;
                    break;
                } else {
                    display.setText("Error");
                    return;
                }
        }
        display.setText(String.valueOf(result));
        newNumber = true;
        operator = null;
    }
}
