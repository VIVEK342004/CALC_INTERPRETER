package tokenizer;

public enum TokenType {
    NUMBER,
    STRING,
    IDENTIFIER,
    PLUS,
    MINUS,
    MUL,
    DIV,
    GT,
    LT,
    EQEQ, // for future use
    ASSIGN, // :=
    PRINT,  // >>
    IF,     // ?
    LOOP,   // @
    ARROW,  // =>
    NEWLINE,
    EOF
}

