package tokenizer;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts CALC source code into a list of tokens.
 *
 * Notes on NEWLINE:
 * For each newline character, this tokenizer emits a NEWLINE token whose value holds
 * the indentation count (spaces/tabs) of the next line. This is used by the parser
 * to determine block indentation for IF/LOOP bodies.
 */
public class Tokenizer {
    private final String source;

    public Tokenizer(String source) {
        this.source = source == null ? "" : source;
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();
        int i = 0;
        int line = 1;
        boolean atLineStart = true;

        // Tokenize until end of input.
        while (i < source.length()) {
            if (atLineStart) {
                // Consume indentation at start of line. We ignore it here,
                // but it will be captured inside NEWLINE tokens.
                while (i < source.length()) {
                    char c = source.charAt(i);
                    if (c == ' ' || c == '\t') {
                        i++;
                        continue;
                    }
                    break;
                }
                atLineStart = false;
                continue;
            }

            char c = source.charAt(i);

            // Handle whitespace (except newlines, which emit NEWLINE tokens).
            if (c == ' ' || c == '\t' || c == '\f') {
                i++;
                continue;
            }

            // Newline handling.
            if (c == '\r' || c == '\n') {
                int newlineLine = line;

                // Consume '\r\n' or '\n' or '\r'
                if (c == '\r' && i + 1 < source.length() && source.charAt(i + 1) == '\n') {
                    i += 2;
                } else {
                    i++;
                }

                line++;
                atLineStart = true;

                // Measure indentation of the *next* line for block parsing.
                int nextIndent = 0;
                int j = i;
                while (j < source.length()) {
                    char nc = source.charAt(j);
                    if (nc == ' ') {
                        nextIndent++;
                        j++;
                    } else if (nc == '\t') {
                        // Tabs expand to 4 spaces for indentation purposes.
                        nextIndent += 4;
                        j++;
                    } else {
                        break;
                    }
                }

                // Advance i past indentation so next loop sees the first real token.
                i = j;
                atLineStart = false;

                tokens.add(new Token(TokenType.NEWLINE, String.valueOf(nextIndent), newlineLine));
                continue;
            }

            // Strings: "hello"
            if (c == '"') {
                TokenRead tokenRead = readStringToken(i, line);
                tokens.add(tokenRead.token);
                i = tokenRead.nextIndex;
                continue;
            }

            // Numbers: 10, 3.14
            if (Character.isDigit(c)) {
                tokens.add(readNumber(i, line));
                i = i + consumedLengthForNumber(i);
                continue;
            }

            // Identifiers: x, result
            if (Character.isLetter(c) || c == '_') {
                tokens.add(readIdentifier(i, line));
                i = i + consumedLengthForIdentifier(i);
                continue;
            }

            // Operators & symbols.
            if (c == '+') {
                tokens.add(new Token(TokenType.PLUS, null, line));
                i++;
                continue;
            }
            if (c == '-') {
                tokens.add(new Token(TokenType.MINUS, null, line));
                i++;
                continue;
            }
            if (c == '*') {
                tokens.add(new Token(TokenType.MUL, null, line));
                i++;
                continue;
            }
            if (c == '/') {
                tokens.add(new Token(TokenType.DIV, null, line));
                i++;
                continue;
            }

            // Handle comparisons, assignment, arrow, print and remaining single-character symbols.
            if (c == '>') {
                Token printOrGt = tryReadPrintOrGt(i, line);
                if (printOrGt != null) {
                    tokens.add(printOrGt);
                    i = advanceIndexAfterReadPrintOrGt(i);
                    continue;
                }
                tokens.add(new Token(TokenType.GT, null, line));
                i++;
                continue;
            }
            if (c == '<') {
                tokens.add(new Token(TokenType.LT, null, line));
                i++;
                continue;
            }
            if (c == '=') {
                Token arrowOrEqeq = tryReadArrowOrEqeq(i, line);
                if (arrowOrEqeq != null) {
                    tokens.add(arrowOrEqeq);
                    i = i + consumedLengthForArrowOrEqeq(i);
                    continue;
                }
                throw error("Unexpected '=' (expected '=>' or '==')", line);
            }
            if (c == ':') {
                Token assignOrColon = tryReadAssign(i, line);
                if (assignOrColon != null) {
                    tokens.add(assignOrColon);
                    i = i + consumedLengthForAssign(i);
                    continue;
                }
                throw error("Unexpected ':' (expected ':=')", line);
            }
            if (c == '?') {
                tokens.add(new Token(TokenType.IF, null, line));
                i++;
                continue;
            }
            if (c == '@') {
                tokens.add(new Token(TokenType.LOOP, null, line));
                i++;
                continue;
            }

            throw error("Unexpected character '" + c + "'", line);
        }

        tokens.add(new Token(TokenType.EOF, null, line));
        return tokens;
    }

    private Token tryReadPrintOrGt(int index, int line) {
        int len = source.length();

        // Case 1: ">>" with no whitespace.
        if (index + 1 < len && source.charAt(index + 1) == '>') {
            return new Token(TokenType.PRINT, null, line);
        }

        // Case 2: "> >" (optional whitespace between).
        int j = index + 1;
        while (j < len && Character.isWhitespace(source.charAt(j)) && source.charAt(j) != '\n' && source.charAt(j) != '\r') {
            j++;
        }
        if (j < len && source.charAt(j) == '>') {
            return new Token(TokenType.PRINT, null, line);
        }

        return null;
    }

    private int advanceIndexAfterReadPrintOrGt(int index) {
        // Called only when tryReadPrintOrGt() returned PRINT.
        // If it was ">>": advance by 2; if it was "> >": advance to the second '>'.
        int len = source.length();
        if (index + 1 < len && source.charAt(index + 1) == '>') {
            return 2;
        }
        int j = index + 1;
        while (j < len && Character.isWhitespace(source.charAt(j)) && source.charAt(j) != '\n' && source.charAt(j) != '\r') {
            j++;
        }
        if (j < len && source.charAt(j) == '>') {
            return (j - index) + 1; // consume up to and including second '>'
        }
        return 1;
    }

    private Token tryReadArrowOrEqeq(int index, int line) {
        int len = source.length();
        // '=>' arrow
        if (index + 1 < len && source.charAt(index + 1) == '>') {
            return new Token(TokenType.ARROW, null, line);
        }
        // "= >" with whitespace
        if (index + 1 < len && source.charAt(index + 1) == '=') {
            return new Token(TokenType.EQEQ, null, line);
        }

        // "= >" whitespace tolerant arrow
        int j = index + 1;
        while (j < len && Character.isWhitespace(source.charAt(j)) && source.charAt(j) != '\n' && source.charAt(j) != '\r') {
            j++;
        }
        if (j < len && source.charAt(j) == '>') {
            return new Token(TokenType.ARROW, null, line);
        }

        // '==' exact
        if (index + 1 < len && source.charAt(index + 1) == '=') {
            return new Token(TokenType.EQEQ, null, line);
        }

        return null;
    }

    private int consumedLengthForArrowOrEqeq(int index) {
        int len = source.length();
        if (index + 1 < len && source.charAt(index + 1) == '>') {
            return 2;
        }
        // "= >" variant
        int j = index + 1;
        while (j < len && Character.isWhitespace(source.charAt(j)) && source.charAt(j) != '\n' && source.charAt(j) != '\r') {
            j++;
        }
        if (j < len && source.charAt(j) == '>') {
            return (j - index) + 1;
        }
        // '==' exact
        if (index + 1 < len && source.charAt(index + 1) == '=') {
            return 2;
        }
        return 1;
    }

    private Token tryReadAssign(int index, int line) {
        int len = source.length();
        // ':=' direct
        if (index + 1 < len && source.charAt(index + 1) == '=') {
            return new Token(TokenType.ASSIGN, null, line);
        }

        // ': =' with whitespace
        int j = index + 1;
        while (j < len && Character.isWhitespace(source.charAt(j)) && source.charAt(j) != '\n' && source.charAt(j) != '\r') {
            j++;
        }
        if (j < len && source.charAt(j) == '=') {
            return new Token(TokenType.ASSIGN, null, line);
        }

        return null;
    }

    private int consumedLengthForAssign(int index) {
        int len = source.length();
        if (index + 1 < len && source.charAt(index + 1) == '=') {
            return 2;
        }
        int j = index + 1;
        while (j < len && Character.isWhitespace(source.charAt(j)) && source.charAt(j) != '\n' && source.charAt(j) != '\r') {
            j++;
        }
        if (j < len && source.charAt(j) == '=') {
            return (j - index) + 1;
        }
        return 1;
    }

    private static final class TokenRead {
        private final Token token;
        private final int nextIndex;

        private TokenRead(Token token, int nextIndex) {
            this.token = token;
            this.nextIndex = nextIndex;
        }
    }

    private TokenRead readStringToken(int startIndex, int line) {
        // startIndex points at the opening '"'
        int len = source.length();
        int i = startIndex + 1; // skip opening quote
        StringBuilder sb = new StringBuilder();

        while (i < len) {
            char ch = source.charAt(i);
            if (ch == '"') {
                // Closing quote found
                i++;
                return new TokenRead(new Token(TokenType.STRING, sb.toString(), line), i);
            }

            if (ch == '\\') {
                if (i + 1 >= len) {
                    throw error("Unterminated escape sequence in string", line);
                }
                char esc = source.charAt(i + 1);
                switch (esc) {
                    case 'n':
                        sb.append('\n');
                        break;
                    case 'r':
                        sb.append('\r');
                        break;
                    case 't':
                        sb.append('\t');
                        break;
                    case '"':
                        sb.append('"');
                        break;
                    case '\\':
                        sb.append('\\');
                        break;
                    default:
                        throw error("Unsupported escape sequence '\\" + esc + "'", line);
                }
                i += 2;
                continue;
            }

            if (ch == '\n' || ch == '\r') {
                throw error("Newline inside string is not allowed", line);
            }

            sb.append(ch);
            i++;
        }

        throw error("Unterminated string literal", line);
    }

    private Token readNumber(int startIndex, int line) {
        int len = source.length();
        int i = startIndex;
        boolean seenDot = false;

        while (i < len) {
            char c = source.charAt(i);
            if (Character.isDigit(c)) {
                i++;
                continue;
            }
            if (c == '.' && !seenDot) {
                seenDot = true;
                i++;
                continue;
            }
            break;
        }

        String num = source.substring(startIndex, i);
        return new Token(TokenType.NUMBER, num, line);
    }

    private int consumedLengthForNumber(int startIndex) {
        int len = source.length();
        int i = startIndex;
        boolean seenDot = false;
        while (i < len) {
            char c = source.charAt(i);
            if (Character.isDigit(c)) {
                i++;
                continue;
            }
            if (c == '.' && !seenDot) {
                seenDot = true;
                i++;
                continue;
            }
            break;
        }
        return i - startIndex;
    }

    private Token readIdentifier(int startIndex, int line) {
        int len = source.length();
        int i = startIndex;
        while (i < len) {
            char c = source.charAt(i);
            if (Character.isLetterOrDigit(c) || c == '_') {
                i++;
            } else {
                break;
            }
        }
        String ident = source.substring(startIndex, i);
        return new Token(TokenType.IDENTIFIER, ident, line);
    }

    private int consumedLengthForIdentifier(int startIndex) {
        int len = source.length();
        int i = startIndex;
        while (i < len) {
            char c = source.charAt(i);
            if (Character.isLetterOrDigit(c) || c == '_') {
                i++;
            } else {
                break;
            }
        }
        return i - startIndex;
    }

    private RuntimeException error(String message, int line) {
        return new RuntimeException("Tokenizer error at line " + line + ": " + message);
    }
}

