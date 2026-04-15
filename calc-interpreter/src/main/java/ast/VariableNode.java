package ast;

import runtime.Environment;

public class VariableNode implements Expression {
    private final String name;

    public VariableNode(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Variable name cannot be null/blank");
        }
        this.name = name;
    }

    @Override
    public Object evaluate(Environment env) {
        return env.get(name);
    }
}

