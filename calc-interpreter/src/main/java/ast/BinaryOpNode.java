package ast;

import runtime.Environment;
import tokenizer.TokenType;

/**
 * Supports:
 * - Arithmetic: +, -, *, /
 * - Comparisons: >, <
 */
public class BinaryOpNode implements Expression {
    private final TokenType op;
    private final Expression left;
    private final Expression right;
    private final int line;

    public BinaryOpNode(TokenType op, Expression left, Expression right, int line) {
        if (op == null) {
            throw new IllegalArgumentException("Operator cannot be null");
        }
        if (left == null || right == null) {
            throw new IllegalArgumentException("Binary operands cannot be null");
        }
        this.op = op;
        this.left = left;
        this.right = right;
        this.line = line;
    }

    @Override
    public Object evaluate(Environment env) {
        Object l = left.evaluate(env);
        Object r = right.evaluate(env);

        switch (op) {
            case PLUS:
                return toDouble(l, line) + toDouble(r, line);
            case MINUS:
                return toDouble(l, line) - toDouble(r, line);
            case MUL:
                return toDouble(l, line) * toDouble(r, line);
            case DIV:
                return toDouble(l, line) / toDouble(r, line);
            case GT:
                return toDouble(l, line) > toDouble(r, line);
            case LT:
                return toDouble(l, line) < toDouble(r, line);
            case EQEQ:
                return equalsValue(l, r);
            default:
                throw new RuntimeException("Runtime error at line " + line + ": Unsupported operator " + op);
        }
    }

    private static double toDouble(Object v, int line) {
        if (v instanceof Double) {
            return (Double) v;
        }
        if (v instanceof Integer) {
            return ((Integer) v).doubleValue();
        }
        if (v instanceof Number) {
            return ((Number) v).doubleValue();
        }
        throw new RuntimeException("Runtime error at line " + line + ": Expected a number but got " +
                (v == null ? "null" : v.getClass().getSimpleName()));
    }

    private static boolean equalsValue(Object a, Object b) {
        if (a == null) {
            return b == null;
        }
        return a.equals(b);
    }
}

