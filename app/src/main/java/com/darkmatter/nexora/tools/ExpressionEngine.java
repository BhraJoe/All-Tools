package com.darkmatter.nexora.tools;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

public final class ExpressionEngine {
    private ExpressionEngine() { }

    public static double evaluate(String expression) {
        if (expression == null) throw new IllegalArgumentException("Enter an expression.");
        String normalized = expression.toLowerCase(Locale.ROOT)
                .replace("×", "*").replace("÷", "/").replace("−", "-")
                .replaceAll("\\s+", "");
        normalized = normalizeFunctions(normalized);
        if (!normalized.matches("[0-9+\\-*/().%^pi]+")) {
            throw new IllegalArgumentException("Unsupported characters.");
        }
        normalized = normalized.replace("pi", String.valueOf(Math.PI));
        return evaluatePostfix(toPostfix(normalized));
    }

    private static String normalizeFunctions(String source) {
        String normalized = source;
        normalized = replaceFunction(normalized, "sqrt");
        normalized = replaceFunction(normalized, "sin");
        normalized = replaceFunction(normalized, "cos");
        normalized = replaceFunction(normalized, "tan");
        normalized = replaceFunction(normalized, "log");
        normalized = replaceFunction(normalized, "ln");
        return normalized;
    }

    private static String replaceFunction(String source, String name) {
        String marker = name + "(";
        int start;
        while ((start = source.indexOf(marker)) >= 0) {
            int depth = 1;
            int end = start + marker.length();
            while (end < source.length() && depth > 0) {
                char c = source.charAt(end);
                if (c == '(') depth++;
                else if (c == ')') depth--;
                end++;
            }
            if (depth != 0) throw new IllegalArgumentException("Missing closing parenthesis.");
            String inner = source.substring(start + marker.length(), end - 1);
            double value = evaluate(inner);
            double result;
            switch (name) {
                case "sin": result = Math.sin(value); break;
                case "cos": result = Math.cos(value); break;
                case "tan": result = Math.tan(value); break;
                case "log": result = Math.log10(value); break;
                case "ln": result = Math.log(value); break;
                default: result = Math.sqrt(value);
            }
            if (Double.isNaN(result) || Double.isInfinite(result)) {
                throw new IllegalArgumentException("Invalid function value.");
            }
            source = source.substring(0, start) + formatNumber(result) + source.substring(end);
        }
        return source;
    }

    private static String formatNumber(double value) {
        if (Math.abs(value) < 1e-12) value = 0;
        return Double.toString(value);
    }

    private static List<String> toPostfix(String expression) {
        List<String> output = new ArrayList<>();
        Deque<Character> operators = new ArrayDeque<>();
        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);
            if (Character.isDigit(c) || c == '.') {
                int j = i + 1;
                while (j < expression.length()) {
                    char next = expression.charAt(j);
                    if (!Character.isDigit(next) && next != '.') break;
                    j++;
                }
                output.add(expression.substring(i, j));
                i = j - 1;
            } else if (c == '(') {
                operators.push(c);
            } else if (c == ')') {
                while (!operators.isEmpty() && operators.peek() != '(') output.add(String.valueOf(operators.pop()));
                if (operators.isEmpty()) throw new IllegalArgumentException("Unmatched parenthesis.");
                operators.pop();
            } else if ("+-*/%^".indexOf(c) >= 0) {
                while (!operators.isEmpty() && operators.peek() != '('
                        && precedence(operators.peek()) >= precedence(c)) {
                    output.add(String.valueOf(operators.pop()));
                }
                operators.push(c);
            }
        }
        while (!operators.isEmpty()) {
            char operator = operators.pop();
            if (operator == '(') throw new IllegalArgumentException("Unmatched parenthesis.");
            output.add(String.valueOf(operator));
        }
        return output;
    }

    private static int precedence(char c) {
        if (c == '+' || c == '-') return 1;
        if (c == '*' || c == '/') return 2;
        if (c == '%' || c == '^') return 3;
        return 0;
    }

    private static double evaluatePostfix(List<String> postfix) {
        Deque<Double> values = new ArrayDeque<>();
        for (String token : postfix) {
            if (token.length() == 1 && "+-*/%^".indexOf(token.charAt(0)) >= 0) {
                if (values.size() < 2) throw new IllegalArgumentException("Incomplete expression.");
                double right = values.pop();
                double left = values.pop();
                char operator = token.charAt(0);
                double result;
                switch (operator) {
                    case '+': result = left + right; break;
                    case '-': result = left - right; break;
                    case '*': result = left * right; break;
                    case '/':
                        if (right == 0) throw new IllegalArgumentException("Cannot divide by zero.");
                        result = left / right;
                        break;
                    case '%': result = left % right; break;
                    default: result = Math.pow(left, right);
                }
                values.push(result);
            } else {
                try {
                    values.push(Double.parseDouble(token));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Invalid number.");
                }
            }
        }
        if (values.size() != 1) throw new IllegalArgumentException("Incomplete expression.");
        double result = values.pop();
        if (Double.isNaN(result) || Double.isInfinite(result)) throw new IllegalArgumentException("Invalid result.");
        return result;
    }
}
