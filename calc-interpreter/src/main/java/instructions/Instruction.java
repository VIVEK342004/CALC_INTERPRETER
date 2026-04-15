package instructions;

import runtime.Environment;

public interface Instruction {
    void execute(Environment env);
    int getLine();
}