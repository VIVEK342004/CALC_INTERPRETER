package ast;

import runtime.Environment;

public class StringNode implements Expression {
    private final String value;

    public StringNode(String value) {
        this.value = value == null ? "" : value;
    }

    @Override
    public Object evaluate(Environment env) {
        return value;
    }
}

