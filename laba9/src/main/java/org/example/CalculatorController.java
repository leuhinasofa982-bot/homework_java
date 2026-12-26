package org.example;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;

import java.math.BigDecimal;

public class CalculatorController {
    @FXML
    private TextField display;

    private double firstNumber;
    private String operator;
    private boolean newNumber = false;
    //----------------------------------------------------
    @FXML
    private void handleKeyboard(KeyEvent event){
        String key = event.getCharacter();
        if(key.matches("[0-9]")){
            inputNumber(key);
        } else if (key.equals(".")) {
            handleDecimal();
        } else if (key.equals("=")) {
            handleEquals();
        } else if (key.equals("+")) {
            inputOperation("+");
        }else if (key.equals("-")) {
            if (newNumber && operator != null
                    || display.getText().equals("0")) {
                display.setText("-0");
                newNumber = false;
            } else {
                inputOperation("−");
            }
        }else if (key.equals("*")) {
            inputOperation("×");
        }else if (key.equals("/")) {
            inputOperation("÷");
        } else if (key.equalsIgnoreCase("r")){
            handleSqrt();
        }
    }
    private void inputNumber(String number){
        if (display.getText().equals("-0") && !newNumber) {
            display.setText("-" + number);
        } else if(display.getText().equals("0")
                || display.getText().equals("Error")
                || newNumber) {
            display.setText(number);
        }else {
            display.appendText(number);
        }
        newNumber = false;
        display.positionCaret(0);
    }
    private void inputOperation(String operation){
        if(display.getText().equals("Error")){
            return;
        }

        if(operator != null && !newNumber){
            handleEquals();
            if(display.getText().equals("Error")){
                return;
            }
        }
        operator = operation;
        firstNumber = Double.parseDouble(display.getText());
        newNumber = true;
    }
    @FXML
    public void handleSpecialKeys(KeyEvent event){
        if(event.getCode() == KeyCode.ENTER){
            handleEquals();
            event.consume();
        } else if (event.getCode() == KeyCode.BACK_SPACE) {
            inputClear("C");
            event.consume();
        } else if (event.getCode() == KeyCode.ESCAPE) {
            inputClear("AC");
            event.consume();
        }
    }
    private void inputClear(String command){
        if(command.equals("AC")){
            display.setText("0");
            firstNumber = 0;
            operator = null;
            newNumber = false;
            return;
        } else if (display.getText().length() == 1
                || (display.getText().startsWith("-")
                && display.getText().length() == 2)
                || display.getText().equals("Error")) {
            display.setText("0");
        } else {
            display.setText(display.getText()
                    .substring(0, display.getText().length() - 1));
        }
        newNumber = false;
    }
    //----------------------------------------------------
    @FXML
    private void handleNumber(ActionEvent event) {
        Button button = (Button) event.getSource();
        String number = button.getText();
        
        inputNumber(number);
    }
    @FXML
    private void handleDecimal(){
        if(display.getText().equals("Error") || newNumber){ //newNumber, чтобы . к старому числу?
            display.setText("0.");
            newNumber = false;
            return;
        }
        if(!display.getText().contains(".")){
            display.appendText(".");
        }
    }
    @FXML
    private void handleSign(){
        if(display.getText().equals("Error")){
            return;
        }
        if (newNumber && operator != null) {
            display.setText("-0");
            newNumber = false;
            return;
        }
        if(display.getText().startsWith("-")){
            display.setText(display.getText().substring(1));
        } else if (display.getText().equals("0")) {
            display.setText("-0");
        } else {
            display.setText("-" + display.getText());
        }
    }
    //---------------------------------------------------
    @FXML
    private void handleClear(ActionEvent event){
        Button button = (Button) event.getSource();

        inputClear(button.getText());
    }
    //------------------------------------------------------
    @FXML
    private void handleOperation(ActionEvent event){
        Button button = (Button) event.getSource();
        inputOperation(button.getText());
    }
    @FXML
    private void handleEquals() {
        if (operator == null || display.getText().equals("Error")){
            return;
        }
        double secondNumber = Double.parseDouble(display.getText());
        double result = 0;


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
                    newNumber = true;
                    operator = null;
                    return;
                }
        }
        display.setText(BigDecimal.valueOf(result)
                .stripTrailingZeros()
                .toPlainString());
        newNumber = true;
        operator = null;
    }
    @FXML
    private void handleSqrt(){
        if(display.getText().equals("Error")){
            newNumber = true;
            operator = null;
            return;
        }
        double number = Double.parseDouble(display.getText());
        if(number < 0) {
            display.setText("Error");
            newNumber = true;
            operator = null;
            return;
        } else {
            display.setText(String.valueOf(Math.sqrt(number)));
            newNumber = operator == null;
        }
    }
    //-----------------------------------------------------------
    @FXML
    private void initialize() {
        display.widthProperty().addListener((obs, oldWidth, newWidth) -> {
            display.positionCaret(0);
        });
    }
}
