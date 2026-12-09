package com.nova.utilities;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Advanced mathematical expression evaluator and calculator engine.
 * Supports +, -, *, /, %, ^ (power), sqrt(...), parentheses, and unary signs.
 */
public final class Calculator {

    private Calculator() {
    }

    public static double add(double a, double b) {
        return a + b;
    }

    public static double subtract(double a, double b) {
        return a - b;
    }

    public static double multiply(double a, double b) {
        return a * b;
    }

    public static double divide(double a, double b) {
        if (b == 0.0) {
            throw new IllegalArgumentException("Division by zero is not allowed.");
        }
        return a / b;
    }

    public static double modulus(double a, double b) {
        if (b == 0.0) {
            throw new IllegalArgumentException("Modulus by zero is not allowed.");
        }
        return a % b;
    }

    public static double percentage(double value, double percent) {
        return (value * percent) / 100.0;
    }

    public static double power(double base, double exponent) {
        double result = Math.pow(base, exponent);
        if (Double.isNaN(result) || Double.isInfinite(result)) {
            throw new IllegalArgumentException("Result is undefined or out of range.");
        }
        return result;
    }

    public static double sqrt(double value) {
        if (value < 0.0) {
            throw new IllegalArgumentException("Square root of a negative number is not real.");
        }
        return Math.sqrt(value);
    }

    /**
     * Evaluates a mathematical expression string safely.
     */
    public static double evaluate(String rawExpression) {
        if (rawExpression == null || rawExpression.isBlank()) {
            throw new IllegalArgumentException("Expression cannot be empty.");
        }
        String sanitized = rawExpression
                .replace("×", "*")
                .replace("÷", "/")
                .replace("−", "-")
                .replace("mod", "%")
                .replace("MOD", "%")
                .trim();

        ExpressionParser parser = new ExpressionParser(sanitized);
        double result = parser.parseExpression();
        parser.expectEnd();
        if (Double.isNaN(result) || Double.isInfinite(result)) {
            throw new IllegalArgumentException("Expression evaluated to an invalid number.");
        }
        return result;
    }

    public static String formatResult(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return "Error";
        }
        if (Math.abs(value) < 1e-12) {
            return "0";
        }
        BigDecimal bd = BigDecimal.valueOf(value)
                .setScale(10, RoundingMode.HALF_UP)
                .stripTrailingZeros();
        return bd.toPlainString();
    }

    private static final class ExpressionParser {
        private final String input;
        private int pos = -1;
        private int ch;

        ExpressionParser(String input) {
            this.input = input;
            nextChar();
        }

        private void nextChar() {
            pos++;
            ch = (pos < input.length()) ? input.charAt(pos) : -1;
        }

        private void skipWhitespace() {
            while (ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r') {
                nextChar();
            }
        }

        private boolean eat(int charToEat) {
            skipWhitespace();
            if (ch == charToEat) {
                nextChar();
                return true;
            }
            return false;
        }

        double parseExpression() {
            double x = parseTerm();
            while (true) {
                if (eat('+')) {
                    x += parseTerm();
                } else if (eat('-')) {
                    x -= parseTerm();
                } else {
                    return x;
                }
            }
        }

        private double parseTerm() {
            double x = parsePower();
            while (true) {
                if (eat('*')) {
                    x *= parsePower();
                } else if (eat('/')) {
                    double divisor = parsePower();
                    x = divide(x, divisor);
                } else if (eat('%')) {
                    double divisor = parsePower();
                    x = modulus(x, divisor);
                } else {
                    return x;
                }
            }
        }

        private double parsePower() {
            double x = parseFactor();
            if (eat('^')) {
                double exponent = parsePower(); // right-associative
                return power(x, exponent);
            }
            return x;
        }

        private double parseFactor() {
            if (eat('+')) {
                return parseFactor();
            }
            if (eat('-')) {
                return -parseFactor();
            }

            skipWhitespace();
            double x;
            int startPos = this.pos;

            if (eat('(')) {
                x = parseExpression();
                if (!eat(')')) {
                    throw new IllegalArgumentException("Missing closing parenthesis ')'.");
                }
            } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                while ((ch >= '0' && ch <= '9') || ch == '.') {
                    nextChar();
                }
                String numStr = input.substring(startPos, this.pos);
                try {
                    x = Double.parseDouble(numStr);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Invalid number: " + numStr);
                }
            } else if (Character.isLetter(ch)) {
                while (Character.isLetter(ch)) {
                    nextChar();
                }
                String func = input.substring(startPos, this.pos).toLowerCase();
                if ("sqrt".equals(func)) {
                    if (eat('(')) {
                        double inner = parseExpression();
                        if (!eat(')')) {
                            throw new IllegalArgumentException("Missing closing parenthesis after sqrt.");
                        }
                        x = sqrt(inner);
                    } else {
                        x = sqrt(parseFactor());
                    }
                } else if ("pi".equals(func)) {
                    x = Math.PI;
                } else if ("e".equals(func)) {
                    x = Math.E;
                } else {
                    throw new IllegalArgumentException("Unknown function or identifier: " + func);
                }
            } else {
                throw new IllegalArgumentException("Unexpected character in expression.");
            }

            // Support trailing percentage operator (e.g. 50% -> 0.5) when not followed by a number
            skipWhitespace();
            return x;
        }

        void expectEnd() {
            skipWhitespace();
            if (ch != -1) {
                throw new IllegalArgumentException("Unexpected trailing characters at position " + pos + ".");
            }
        }
    }
}
