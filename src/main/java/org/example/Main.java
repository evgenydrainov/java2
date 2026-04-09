package org.example;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {

    private static final Set<String> RESERVED = Set.of("sin", "cos", "tan", "sqrt", "abs", "log", "pi", "e");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Вычислитель выражений");
        System.out.println("Операции: + - * / ^   Функции: sin cos tan sqrt abs log   Константы: pi e");
        System.out.println("Введите 'exit' для выхода.\n");

        while (true) {
            System.out.print("Выражение: ");
            String line = scanner.nextLine().trim();

            if (line.equalsIgnoreCase("exit")) {
                System.out.println("Выход.");
                break;
            }
            if (line.isEmpty()) continue;

            try {
                Map<String, Double> variables = askVariables(line, scanner);
                double result = new ExpressionEvaluator(line, variables).evaluate();
                System.out.println("Результат: " + formatResult(result) + "\n");
            } catch (IllegalArgumentException | ArithmeticException e) {
                System.out.println("Ошибка: " + e.getMessage() + "\n");
            }
        }

        scanner.close();
    }

    static Map<String, Double> askVariables(String expression, Scanner scanner) {
        Map<String, Double> variables = new LinkedHashMap<>();

        Pattern pattern = Pattern.compile("[a-zA-Z_][a-zA-Z0-9_]*");
        Matcher matcher = pattern.matcher(expression);

        while (matcher.find()) {
            String name = matcher.group();
            if (!RESERVED.contains(name) && !variables.containsKey(name)) {
                while (true) {
                    System.out.print("Значение переменной '" + name + "': ");
                    String input = scanner.nextLine().trim();
                    try {
                        variables.put(name, Double.parseDouble(input));
                        break;
                    } catch (NumberFormatException e) {
                        System.out.println("  Введите число.");
                    }
                }
            }
        }

        return variables;
    }

    static String formatResult(double value) {
        if (Double.isNaN(value))      return "NaN";
        if (Double.isInfinite(value)) return value > 0 ? "Infinity" : "-Infinity";
        if (value == Math.floor(value) && Math.abs(value) < 1e15) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }
}
