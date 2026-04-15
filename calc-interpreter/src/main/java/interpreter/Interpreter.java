package interpreter;

import instructions.Instruction;
import parser.Parser;
import runtime.Environment;
import tokenizer.Tokenizer;
import tokenizer.Token;
import java.util.List;

public class Interpreter {
    public void run(String sourceCode) {
        Tokenizer tokenizer = new Tokenizer(sourceCode);
        List<Token> tokens = tokenizer.tokenize();

        Parser parser = new Parser(tokens);
        List<Instruction> instructions = parser.parse();

        Environment env = new Environment();
        for (Instruction instr : instructions) {
            instr.execute(env);
        }
    }
}

