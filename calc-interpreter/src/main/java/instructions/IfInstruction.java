package instructions;

import ast.Expression;
import runtime.Environment;

import java.util.List;

public class IfInstruction implements Instruction {
    private final Expression condition;
    private final List<Instruction> body;
    private final int line;

    public IfInstruction(Expression condition, List<Instruction> body, int line) {
        this.condition = condition;
        this.body = body;
        this.line = line;
    }

    @Override
    public void execute(Environment env) {
        Object cond = condition.evaluate(env);
        if (!(cond instanceof Boolean)) {
            throw new RuntimeException("If condition must be boolean (line " + line + ")");
        }
        if ((Boolean) cond) {
            for (Instruction instr : body) {
                instr.execute(env);
            }
        }
    }

    public int getLine() {
        return line;
    }
}

