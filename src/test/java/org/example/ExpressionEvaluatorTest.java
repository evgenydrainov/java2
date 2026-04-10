package org.example;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ExpressionEvaluatorTest {

    @Test
    @DisplayName("Сложение")
    void addition() {
        assertEquals(5.0, eval("2 + 3"));
    }

    @Test
    @DisplayName("Вычитание")
    void subtraction() {
        assertEquals(1.0, eval("3 - 2"));
    }

    @Test
    @DisplayName("Умножение")
    void multiplication() {
        assertEquals(6.0, eval("2 * 3"));
    }

    @Test
    @DisplayName("Деление")
    void division() {
        assertEquals(2.5, eval("5 / 2"));
    }

    @Test
    @DisplayName("Возведение в степень")
    void power() {
        assertEquals(8.0, eval("2 ^ 3"));
    }

    @Test
    @DisplayName("Деление на ноль")
    void divisionByZero() {
        assertThrows(ArithmeticException.class, () -> eval("1 / 0"));
    }

    @ParameterizedTest(name = "{0} = {1}")
    @CsvSource({
        "2 + 3 * 4,    14.0",
        "10 - 2 * 3,    4.0",
        "8 / 2 + 3,     7.0",
        "2 * 3 + 4 * 5, 26.0",
    })
    @DisplayName("Приоритет операций")
    void operatorPrecedence(String expression, double expected) {
        assertEquals(expected, eval(expression));
    }

    @ParameterizedTest(name = "{0} = {1}")
    @CsvSource({
        "(2 + 3) * 4,      20.0",
        "2 * (3 + 4),      14.0",
        "(2 + 3) * (4 - 1), 15.0",
        "((2 + 3)) * 4,    20.0",
    })
    @DisplayName("Скобки")
    void parentheses(String expression, double expected) {
        assertEquals(expected, eval(expression));
    }

    @Test
    @DisplayName("Незакрытая скобка")
    void unclosedParenthesis() {
        assertThrows(IllegalArgumentException.class, () -> eval("(2 + 3"));
    }

    @Test
    @DisplayName("Лишняя закрывающая скобка")
    void extraClosingParenthesis() {
        assertThrows(IllegalArgumentException.class, () -> eval("2 + 3)"));
    }

    @Test
    @DisplayName("Унарный минус — одно число")
    void unaryMinus() {
        assertEquals(-3.0, eval("-3"));
    }

    @Test
    @DisplayName("Унарный минус в выражении")
    void unaryMinusInExpression() {
        assertEquals(-1.0, eval("-3 + 2"));
    }

    @Test
    @DisplayName("Двойной унарный минус")
    void doubleUnaryMinus() {
        assertEquals(5.0, eval("--5"));
    }

    @Test
    @DisplayName("Одна переменная")
    void singleVariable() {
        assertEquals(10.0, eval("x", Map.of("x", 10.0)));
    }

    @Test
    @DisplayName("Переменная в выражении")
    void variableInExpression() {
        assertEquals(7.0, eval("x + 2", Map.of("x", 5.0)));
    }

    @Test
    @DisplayName("Несколько переменных")
    void multipleVariables() {
        assertEquals(11.0, eval("x + y * 2", Map.of("x", 3.0, "y", 4.0)));
    }

    @Test
    @DisplayName("Отрицательная переменная")
    void negativeVariable() {
        assertEquals(-3.0, eval("x + 2", Map.of("x", -5.0)));
    }

    @Test
    @DisplayName("Неизвестная переменная бросает исключение")
    void unknownVariable() {
        assertThrows(IllegalArgumentException.class, () -> eval("x + 2"));
    }

    @Test
    @DisplayName("Константа pi")
    void constantPi() {
        assertEquals(Math.PI, eval("pi"), 1e-10);
    }

    @Test
    @DisplayName("Константа e")
    void constantE() {
        assertEquals(Math.E, eval("e"), 1e-10);
    }

    @Test
    @DisplayName("sin(0) = 0")
    void sinZero() {
        assertEquals(0.0, eval("sin(0)"), 1e-10);
    }

    @Test
    @DisplayName("sin(pi/2) = 1")
    void sinHalfPi() {
        assertEquals(1.0, eval("sin(pi / 2)"), 1e-10);
    }

    @Test
    @DisplayName("cos(0) = 1")
    void cosZero() {
        assertEquals(1.0, eval("cos(0)"), 1e-10);
    }

    @Test
    @DisplayName("cos(pi) = -1")
    void cosPi() {
        assertEquals(-1.0, eval("cos(pi)"), 1e-10);
    }

    @Test
    @DisplayName("sqrt(4) = 2")
    void sqrtFour() {
        assertEquals(2.0, eval("sqrt(4)"), 1e-10);
    }

    @Test
    @DisplayName("sqrt от отрицательного — ArithmeticException")
    void sqrtNegative() {
        assertThrows(ArithmeticException.class, () -> eval("sqrt(-1)"));
    }

    @Test
    @DisplayName("abs(-5) = 5")
    void absNegative() {
        assertEquals(5.0, eval("abs(-5)"), 1e-10);
    }

    @Test
    @DisplayName("log(e) = 1")
    void logE() {
        assertEquals(1.0, eval("log(e)"), 1e-10);
    }

    @Test
    @DisplayName("log от неположительного — ArithmeticException")
    void logNonPositive() {
        assertThrows(ArithmeticException.class, () -> eval("log(0)"));
    }

    @Test
    @DisplayName("Функция в выражении")
    void functionInExpression() {
        assertEquals(3.0, eval("sqrt(4) + 1"), 1e-10);
    }

    @Test
    @DisplayName("Функция с переменной")
    void functionWithVariable() {
        assertEquals(1.0, eval("sin(x)", Map.of("x", Math.PI / 2)), 1e-10);
    }

    @Test
    @DisplayName("Вещественные числа — сложение")
    void decimals() {
        assertEquals(0.3, eval("0.1 + 0.2"), 1e-9);
    }

    @Test
    @DisplayName("Пустое выражение")
    void emptyExpression() {
        assertThrows(IllegalArgumentException.class, () -> eval(""));
    }

    @Test
    @DisplayName("Недопустимый символ")
    void unknownSymbol() {
        assertThrows(IllegalArgumentException.class, () -> eval("2 @ 3"));
    }

    @Test
    @DisplayName("Неизвестная функция")
    void unknownFunction() {
        assertThrows(IllegalArgumentException.class, () -> eval("foo(2)"));
    }

    private double eval(String expression) {
        return eval(expression, new HashMap<>());
    }

    private double eval(String expression, Map<String, Double> vars) {
        return new ExpressionEvaluator(expression, vars).evaluate();
    }
}
