package parser;

import ast.BinaryOpNode;
import ast.Expression;
import ast.NumberNode;
import ast.StringNode;
import ast.VariableNode;
import instructions.AssignInstruction;
import instructions.IfInstruction;
import instructions.Instruction;
import instructions.PrintInstruction;
import instructions.RepeatInstruction;
import tokenizer.Token;
import tokenizer.TokenType;

import java.util.ArrayList;
import java.util.List;

public class Parser {
    private final List<Token> tokens;
    private int pos = 0;
    // Indentation level of the current token's line (updated when we consume NEWLINE tokens).
    private int lineIndent = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens == null ? List.of() : tokens;
    }

    public List<Instruction> parse() {
        List<Instruction> program = parseBlock(0);

        // Skip trailing newlines
        skipNewlines();
        expect(TokenType.EOF, "Expected EOF at the end of the program");
        return program;
    }

    private List<Instruction> parseBlock(int expectedIndent) {
        List<Instruction> instructions = new ArrayList<>();

        while (true) {
            int indent = skipNewlinesAndGetIndent();
            Token next = peek();
            if (next.getType() == TokenType.EOF) {
                return instructions;
            }

            if (indent < expectedIndent) {
                // Dedent ends the current block.
                return instructions;
            }
            if (indent > expectedIndent) {
                throw errorAt(next, "Unexpected indentation. Expected indent=" + expectedIndent + ", got indent=" + indent);
            }

            instructions.add(parseStatement(expectedIndent));
        }
    }

    private Instruction parseStatement(int currentIndent) {
        Token tok = peek();
        switch (tok.getType()) {
            case IDENTIFIER:
                return parseAssignment();
            case PRINT:
                return parsePrint();
            case IF:
                return parseIf(currentIndent);
            case LOOP:
                return parseLoop(currentIndent);
            default:
                throw errorAt(tok, "Unexpected token '" + tok.getType() + "' at start of statement");
        }
    }

    private Instruction parseAssignment() {
        Token nameTok = expect(TokenType.IDENTIFIER, "Expected variable name at assignment");
        expect(TokenType.ASSIGN, "Expected ':=' after variable name");
        Expression expr = parseComparisonExpression();
        return new AssignInstruction(nameTok.getValue(), expr, nameTok.getLine());
    }

    private Instruction parsePrint() {
        Token printTok = expect(TokenType.PRINT, "Expected '>>' for print");
        Expression expr = parseComparisonExpression();
        return new PrintInstruction(expr, printTok.getLine());
    }

    private Instruction parseIf(int currentIndent) {
        Token ifTok = expect(TokenType.IF, "Expected '?'");
        Expression condition = parseComparisonExpression();
        expect(TokenType.ARROW, "Expected '=>' after IF condition");
        requireNewlineAfterBlockHeader(ifTok.getLine());

        int parentIndent = currentIndent;
        int bodyIndent = skipNewlinesAndGetIndent();
        if (bodyIndent <= parentIndent) {
            throw new RuntimeException("If body must be indented after line " + ifTok.getLine());
        }

        List<Instruction> body = parseBlock(bodyIndent);
        return new IfInstruction(condition, body, ifTok.getLine());
    }

    private Instruction parseLoop(int currentIndent) {
        Token loopTok = expect(TokenType.LOOP, "Expected '@'");
        Expression countExpr = parseExpression();
        expect(TokenType.ARROW, "Expected '=>' after loop count");
        requireNewlineAfterBlockHeader(loopTok.getLine());

        int parentIndent = currentIndent;
        int bodyIndent = skipNewlinesAndGetIndent();
        if (bodyIndent <= parentIndent) {
            throw new RuntimeException("Loop body must be indented after line " + loopTok.getLine());
        }

        List<Instruction> body = parseBlock(bodyIndent);
        return new RepeatInstruction(countExpr, body, loopTok.getLine());
    }

    private void requireNewlineAfterBlockHeader(int line) {
        if (peek().getType() != TokenType.NEWLINE) {
            throw new RuntimeException("Expected newline after '=>' (line " + line + ")");
        }
    }

    private int skipNewlinesAndGetIndent() {
        while (peek().getType() == TokenType.NEWLINE) {
            Token nl = advance();
            lineIndent = parseIndent(nl);
        }
        return lineIndent;
    }

    private void skipNewlines() {
        while (peek().getType() == TokenType.NEWLINE) {
            advance();
        }
    }

    private Integer parseIndent(Token newlineToken) {
        String v = newlineToken.getValue();
        if (v == null || v.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid indentation token at line " + newlineToken.getLine());
        }
    }

    private Expression parseComparisonExpression() {
        Expression left = parseExpression();

        if (peek().getType() == TokenType.GT || peek().getType() == TokenType.LT || peek().getType() == TokenType.EQEQ) {
            Token opTok = advance();
            Expression right = parseExpression();
            return new BinaryOpNode(opTok.getType(), left, right, opTok.getLine());
        }

        return left;
    }

    // parseExpression() → +, -
    private Expression parseExpression() {
        Expression expr = parseTerm();
        while (peek().getType() == TokenType.PLUS || peek().getType() == TokenType.MINUS) {
            Token opTok = advance();
            Expression right = parseTerm();
            expr = new BinaryOpNode(opTok.getType(), expr, right, opTok.getLine());
        }
        return expr;
    }

    // parseTerm() → *, /
    private Expression parseTerm() {
        Expression expr = parsePrimary();
        while (peek().getType() == TokenType.MUL || peek().getType() == TokenType.DIV) {
            Token opTok = advance();
            Expression right = parsePrimary();
            expr = new BinaryOpNode(opTok.getType(), expr, right, opTok.getLine());
        }
        return expr;
    }

    private Expression parsePrimary() {
        Token tok = peek();
        switch (tok.getType()) {
            case NUMBER:
                advance();
                return new NumberNode(parseNumber(tok));
            case STRING:
                advance();
                return new StringNode(tok.getValue());
            case IDENTIFIER:
                advance();
                return new VariableNode(tok.getValue());
            case MINUS:
                // Unary minus support: -x == 0 - x
                Token minusTok = advance();
                Expression inner = parsePrimary();
                return new BinaryOpNode(TokenType.MINUS, new NumberNode(0.0), inner, minusTok.getLine());
            default:
                throw errorAt(tok, "Expected a primary expression but found '" + tok.getType() + "'");
        }
    }

    private double parseNumber(Token tok) {
        try {
            return Double.parseDouble(tok.getValue());
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid number literal at line " + tok.getLine() + ": " + tok.getValue());
        }
    }

    private Token peek() {
        if (pos >= tokens.size()) {
            return new Token(TokenType.EOF, null, tokens.isEmpty() ? 1 : tokens.get(tokens.size() - 1).getLine());
        }
        return tokens.get(pos);
    }

    private Token advance() {
        Token t = peek();
        pos++;
        return t;
    }

    private Token expect(TokenType type, String message) {
        Token t = peek();
        if (t.getType() != type) {
            throw errorAt(t, message);
        }
        return advance();
    }

    private RuntimeException errorAt(Token tok, String message) {
        return new RuntimeException(message + " (line " + tok.getLine() + ")");
    }
}

