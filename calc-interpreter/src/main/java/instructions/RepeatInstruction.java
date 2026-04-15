package instructions;

import ast.Expression;
import runtime.Environment;

import java.util.List;

public class RepeatInstruction implements Instruction {
    private final Expression countExpression;
    private final List<Instruction> body;
    private final int line;

    public RepeatInstruction(Expression countExpression, List<Instruction> body, int line) {
        this.countExpression = countExpression;
        this.body = body;
        this.line = line;
    }

    @Override
    public void execute(Environment env) {
        Object countObj = countExpression.evaluate(env);
        int count = toInt(countObj);
        if (count < 0) {
            throw new RuntimeException("Loop count must be non-negative (line " + line + ")");
        }
        for (int i = 0; i < count; i++) {
            for (Instruction instr : body) {
                instr.execute(env);
            }
        }
    }

    private int toInt(Object v) {
        if (v instanceof Integer) {
            return (Integer) v;
        }
        if (v instanceof Double) {
            double d = (Double) v;
            long rounded = Math.round(d);
            if (Math.abs(d - rounded) > 1e-9) {
                throw new RuntimeException("Loop count must be an integer (line " + line + ")");
            }
            return (int) rounded;
        }
        if (v instanceof Number) {
            return ((Number) v).intValue();
        }
        throw new RuntimeException("Loop count must be a number (line " + line + ")");
    }

    public int getLine() {
        return line;
    }
}

