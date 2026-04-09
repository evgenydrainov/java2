package org.example;

import java.util.Map;

public class ExpressionEvaluator {

    private final String expression;
    private final Map<String, Double> variables;
    private int pos = -1;
    private int ch;

    public ExpressionEvaluator(String expression, Map<String, Double> variables) {
        this.expression = expression;
        this.variables  = variables;
    }

    public double evaluate() {
        if (expression == null || expression.isBlank()) {
            throw new IllegalArgumentException("Выражение не может быть пустым");
        }
        nextChar();
        double result = parseExpression();
        if (pos < expression.length()) {
            throw new IllegalArgumentException("Неожиданный символ: '" + (char) ch + "'");
        }
        return result;
    }

    private void nextChar() {
        ch = (++pos < expression.length()) ? expression.charAt(pos) : -1;
    }

    private boolean match(int expected) {
        while (ch == ' ') nextChar();
        if (ch == expected) {
            nextChar();
            return true;
        }
        return false;
    }

    private double parseExpression() {
        double x = parseTerm();
        for (;;) {
            if      (match('+')) x += parseTerm();
            else if (match('-')) x -= parseTerm();
            else return x;
        }
    }

    private double parseTerm() {
        double x = parseFactor();
        for (;;) {
            if      (match('*')) x *= parseFactor();
            else if (match('/')) {
                double divisor = parseFactor();
                if (divisor == 0) throw new ArithmeticException("Деление на ноль");
                x /= divisor;
            }
            else return x;
        }
    }

    private double parseFactor() {
        if (match('+')) return  parseFactor();
        if (match('-')) return -parseFactor();

        double x;
        int start = pos;

        while (ch == ' ') nextChar();
        start = pos;

        if (match('(')) {
            x = parseExpression();
            if (!match(')')) throw new IllegalArgumentException("Пропущена закрывающая скобка ')'");
        } else if ((ch >= '0' && ch <= '9') || ch == '.') {
            while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
            x = Double.parseDouble(expression.substring(start, pos));
        } else if (ch >= 'a' && ch <= 'z' || ch >= 'A' && ch <= 'Z' || ch == '_') {
            while (ch >= 'a' && ch <= 'z' || ch >= 'A' && ch <= 'Z'
                    || ch >= '0' && ch <= '9' || ch == '_') {
                nextChar();
            }
            String name = expression.substring(start, pos);
            x = resolveName(name);
        } else if (ch == -1) {
            throw new IllegalArgumentException("Неожиданный конец выражения");
        } else {
            throw new IllegalArgumentException("Неожиданный символ: '" + (char) ch + "'");
        }

        if (match('^')) x = Math.pow(x, parseFactor());

        return x;
    }

    private double resolveName(String name) {
        if (name.equals("pi")) return Math.PI;
        if (name.equals("e"))  return Math.E;

        if (isFunction(name)) {
            if (!match('(')) {
                throw new IllegalArgumentException("После функции '" + name + "' ожидается '('");
            }
            double arg = parseExpression();
            if (!match(')')) {
                throw new IllegalArgumentException("Пропущена ')' после аргумента функции '" + name + "'");
            }
            return applyFunction(name, arg);
        }

        if (!variables.containsKey(name)) {
            throw new IllegalArgumentException("Неизвестная переменная: '" + name + "'");
        }
        return variables.get(name);
    }

    private double applyFunction(String name, double arg) {
        return switch (name) {
            case "sin"  -> Math.sin(arg);
            case "cos"  -> Math.cos(arg);
            case "tan"  -> Math.tan(arg);
            case "sqrt" -> {
                if (arg < 0) throw new ArithmeticException("sqrt от отрицательного числа: " + arg);
                yield Math.sqrt(arg);
            }
            case "abs"  -> Math.abs(arg);
            case "log"  -> {
                if (arg <= 0) throw new ArithmeticException("log от неположительного числа: " + arg);
                yield Math.log(arg);
            }
            default -> throw new IllegalArgumentException("Неизвестная функция: '" + name + "'");
        };
    }

    private boolean isFunction(String name) {
        return switch (name) {
            case "sin", "cos", "tan", "sqrt", "abs", "log" -> true;
            default -> false;
        };
    }
}
