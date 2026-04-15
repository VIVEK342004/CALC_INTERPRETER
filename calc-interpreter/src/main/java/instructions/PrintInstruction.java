package instructions;

import ast.Expression;
import runtime.Environment;
import runtime.ValueFormatter;

public class PrintInstruction implements Instruction {
    private final Expression expression;
    private final int line;

    public PrintInstruction(Expression expression, int line) {
        this.expression = expression;
        this.line = line;
    }

    @Override
    public void execute(Environment env) {
        Object value = expression.evaluate(env);
        System.out.println(ValueFormatter.format(value));
    }

    public int getLine() {
        return line;
    }
}

