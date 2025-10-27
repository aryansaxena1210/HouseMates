package com.example.demo.websocket;

import java.util.*;
import java.util.regex.Pattern;

public final class SafeExpr {
    public static final class Result {
        public final boolean ok;
        public final Float value;
        public final String error;
        private Result(boolean ok, Float value, String error) { this.ok = ok; this.value = value; this.error = error; }
        public static Result ok(float v) { return new Result(true, v, null); }
        public static Result err(String msg) { return new Result(false, null, msg); }
    }

    // knobs
    private static final int MAX_LEN = 200;      // char limit
    private static final int MAX_TOKENS = 128;   // token limit
    private static final Pattern TOKEN = Pattern.compile("\\G\\s*(\\d+(?:\\.\\d+)?|[+\\-*/%^()] )"); // will use Matcher region
    private static final Pattern ALLOWED_CHARS = Pattern.compile("[0-9+\\-*/%^().\\s]+"); // quick precheck

    public static Result evaluate(String input) {
        if (input == null || input.isBlank()) return Result.err("Empty expression.");
        if (input.length() > MAX_LEN) return Result.err("Expression too long (max " + MAX_LEN + ").");
        if (!ALLOWED_CHARS.matcher(input).matches()) return Result.err("Unsupported characters in expression.");

        // Tokenize with full coverage
        List<String> t = new ArrayList<>();
        try {
            tokenizeStrict(input, t);
        } catch (IllegalArgumentException ex) {
            return Result.err(ex.getMessage());
        }
        if (t.size() > MAX_TOKENS) return Result.err("Too many tokens (max " + MAX_TOKENS + ").");

        // Parse → RPN
        List<String> rpn;
        try {
            rpn = toRPN(t);
        } catch (IllegalArgumentException ex) {
            return Result.err(ex.getMessage());
        }

        // Evaluate RPN
        try {
            float v = evalRPN(rpn);
            if (Float.isNaN(v) || Float.isInfinite(v)) return Result.err("Result is not a finite number.");
            return Result.ok(v);
        } catch (IllegalArgumentException ex) {
            return Result.err(ex.getMessage());
        } catch (ArithmeticException ex) { // just in case
            return Result.err("Arithmetic error: " + ex.getMessage());
        }
    }

    private static void tokenizeStrict(String s, List<String> out) {
        // Fast path: remove spaces manually; then split on boundaries while keeping ops
        s = s.trim();
        if (s.isEmpty()) throw new IllegalArgumentException("Empty expression.");

        // We’ll do a strict walk so we can pinpoint bad spots:
        int i = 0, n = s.length();
        while (i < n) {
            char c = s.charAt(i);
            if (Character.isWhitespace(c)) { i++; continue; }

            // number
            if (Character.isDigit(c) || c == '.') {
                int j = i + 1;
                boolean dot = (c == '.');
                while (j < n) {
                    char d = s.charAt(j);
                    if (Character.isDigit(d)) { j++; continue; }
                    if (d == '.' && !dot) { dot = true; j++; continue; }
                    break;
                }
                String num = s.substring(i, j);
                // sanity: "." is not a number
                if (num.equals(".") || num.equals("-.") || num.equals("+.")) {
                    throw new IllegalArgumentException("Malformed number at " + i);
                }
                out.add(num);
                i = j;
                continue;
            }

            // operators / parens
            if ("+-*/%^()".indexOf(c) >= 0) {
                out.add(String.valueOf(c));
                i++;
                continue;
            }

            // anything else is invalid (we already pre-checked but this is precise)
            throw new IllegalArgumentException("Unexpected character '" + c + "' at " + i + ".");
        }
    }

    private static List<String> toRPN(List<String> tokens) {
        Map<String,Integer> prec = Map.of("+",1,"-",1,"*",2,"/",2,"%",2,"^",3);
        Set<String> opset = Set.of("+","-","*","/","%","^");
        Deque<String> ops = new ArrayDeque<>();
        List<String> out = new ArrayList<>();
        String prev = null;

        for (String tok : tokens) {
            if (isNumber(tok)) {
                out.add(tok);
            } else if (tok.equals("(")) {
                ops.push(tok);
            } else if (tok.equals(")")) {
                while (!ops.isEmpty() && !ops.peek().equals("(")) out.add(ops.pop());
                if (ops.isEmpty() || !ops.peek().equals("(")) throw new IllegalArgumentException("Mismatched parentheses.");
                ops.pop();
            } else if (opset.contains(tok)) {
                String use = tok;
                // Unary minus detection
                if (tok.equals("-") && (prev == null || "(".equals(prev) || opset.contains(prev))) {
                    use = "NEG";
                }

                if (use.equals("NEG")) {
                    ops.push(use);
                } else {
                    while (!ops.isEmpty() && !ops.peek().equals("(")) {
                        String top = ops.peek();
                        int pTok = prec.getOrDefault(use, -1);
                        int pTop = prec.getOrDefault(top, -1);
                        boolean rightAssoc = "^".equals(use);
                        if (pTop > pTok || (pTop == pTok && !rightAssoc)) out.add(ops.pop());
                        else break;
                    }
                    ops.push(use);
                }
            } else {
                throw new IllegalArgumentException("Invalid token: " + tok);
            }
            prev = tok;
        }
        while (!ops.isEmpty()) {
            String op = ops.pop();
            if (op.equals("(")) throw new IllegalArgumentException("Mismatched parentheses.");
            out.add(op);
        }
        return out;
    }

    private static float evalRPN(List<String> rpn) {
        Deque<Float> st = new ArrayDeque<>();
        for (String tok : rpn) {
            switch (tok) {
                case "+": require(st, 2); st.push(st.pop() + st.pop()); break;
                case "-": require(st, 2); { float b = st.pop(), a = st.pop(); st.push(a - b); } break;
                case "*": require(st, 2); st.push(st.pop() * st.pop()); break;
                case "/": require(st, 2); { float b = st.pop(), a = st.pop(); if (b == 0f) throw new IllegalArgumentException("Division by zero."); st.push(a / b); } break;
                case "%": require(st, 2); { float b = st.pop(), a = st.pop(); if (b == 0f) throw new IllegalArgumentException("Modulo by zero."); st.push(a % b); } break;
                case "^": require(st, 2); { float b = st.pop(), a = st.pop(); st.push((float)Math.pow(a, b)); } break;
                case "NEG": require(st, 1); st.push(-st.pop()); break;
                default:
                    try {
                        st.push(Float.parseFloat(tok));
                    } catch (NumberFormatException nfe) {
                        throw new IllegalArgumentException("Bad number: " + tok);
                    }
            }
        }
        if (st.size() != 1) throw new IllegalArgumentException("Malformed expression.");
        return st.pop();
    }

    private static void require(Deque<Float> st, int n) {
        if (st.size() < n) throw new IllegalArgumentException("Malformed expression (stack underflow).");
    }

    private static boolean isNumber(String s) {
        // fast check for digits/dot; we already parsed numbers strictly
        return !s.isEmpty() && (Character.isDigit(s.charAt(0)) || s.charAt(0)=='.' || s.charAt(0)=='-' && s.length()>1 && Character.isDigit(s.charAt(1)));
    }
}
