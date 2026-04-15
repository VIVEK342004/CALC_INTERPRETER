package instructions;

import ast.Expression;
import runtime.Environment;

public class AssignInstruction implements Instruction {
    private final String name;
    private final Expression expr;
    private final int line;

    public AssignInstruction(String name, Expression expr, int line) {
        this.name = name;
        this.expr = expr;
        this.line = line;
    }

    @Override
    public void execute(Environment env) {
        Object value = expr.evaluate(env);
        env.set(name, value);
    }

    @Override
    public int getLine() {
        return line;
    }
}