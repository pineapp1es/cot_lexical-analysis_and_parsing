package toc.assignment2.cot;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

class Scanner {
    private final String source;
    private final List<Token> tokens = new ArrayList<>();
    private static final HashMap<String, TokenType> keywords;

    static {
        keywords = new HashMap<>();
	keywords.put("and", TokenType.AND);
	keywords.put("or", TokenType.OR);
	keywords.put("true", TokenType.TRUE);
	keywords.put("false", TokenType.FALSE);
	keywords.put("if", TokenType.IF);
	keywords.put("else", TokenType.ELSE);
	keywords.put("while", TokenType.WHILE);
	keywords.put("for", TokenType.FOR);
	keywords.put("class", TokenType.CLASS);
	keywords.put("super", TokenType.SUPER);
	keywords.put("this", TokenType.THIS);
	keywords.put("fun", TokenType.FUN);
	keywords.put("var", TokenType.VAR);
	keywords.put("nil", TokenType.NIL);
	keywords.put("return", TokenType.RETURN);
	keywords.put("print", TokenType.PRINT);
        keywords.put("break", TokenType.BREAK);
    }

    private int start   = 0;
    private int current = 0;
    private int line    = 1;

    Scanner(String source) {
        this.source = source;
    }

    List<Token> scanTokens() {
        while (!isAtEnd()) {
            start = current;
            scanToken();
        }

        tokens.add(new Token(TokenType.EOF, "", null, line));
        return tokens;
    }

    boolean isAtEnd() {
        return current >= source.length();
    }

    // main function to get a token out of source from start
    void scanToken() {
        char c = advance();

        switch(c) {

            // single character
        case '(': addToken(TokenType.LEFT_PAREN); break;
        case ')': addToken(TokenType.RIGHT_PAREN); break;

        case '{': addToken(TokenType.LEFT_BRACE); break;
        case '}': addToken(TokenType.RIGHT_BRACE); break;

        case ',': addToken(TokenType.COMMA); break;
        case '.': addToken(TokenType.DOT); break;
        case ';': addToken(TokenType.SEMICOLON); break;

        case '+': addToken(TokenType.PLUS); break;
        case '-': addToken(TokenType.MINUS); break;
        case '*': addToken(TokenType.STAR); break;

            // two character
        case '!':
            addToken(match('=') ? TokenType.BANG_EQUAL : TokenType.BANG);
            break;
        case '=':
            addToken(match('=') ? TokenType.EQUAL_EQUAL : TokenType.EQUAL);
            break;
        case '<':
            addToken(match('=') ? TokenType.LESS_EQUAL : TokenType.LESS);
            break;
        case '>':
            addToken(match('=') ? TokenType.GREATER_EQUAL : TokenType.GREATER);
            break;

        case '/':
            if (match('/'))
                while(peek() != '\n' && !isAtEnd()) advance();
            else addToken(TokenType.SLASH);
            break;

            // white space chars
        case ' ':
        case '\r':
        case '\t':
            break;
        case '\n':
            line++; break;
            
        case '"': string(); break;

        default:
            if (isDigit(c)) {
                digit();
            }
	    else if (isAlpha(c)) {
		identifier();
	    }
            else {
                Cot.error(line, "Unexpected character"); break;
            }
        }
    }

    boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }
    boolean isAlpha(char c) {
	return ( (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_' );
    }
    boolean isAlphaNum(char c) {
	return isDigit(c) || isAlpha(c);
    }

    // return next char
    char peek() {
        if (isAtEnd()) return '\0';
        return source.charAt(current);
    }
    // return next next char
    char peekNext() {
        if (current+1 >= source.length()) return '\0';
        return source.charAt(current+1);
    }

    // return current char in source and move to next one
    char advance() {
        return source.charAt(current++);
    }

    // match next char in source against given char and advance if match
    boolean match(char c) {
        if (isAtEnd()) return false;
        if (peek() != c) return false;
        advance();
        return true;
    }

    // add tokens
    void addToken(TokenType type) {
        addToken(type, null);
    }
    void addToken(TokenType type, Object literal) {
        String lexeme = source.substring(start, current);
        tokens.add(new Token(type, lexeme, literal, line));
    }

    // ingests a valid string literal token
    // TODO: SUPPORT ESCAPE SEQUENCES
    void string() {
        while(peek() != '"' && !isAtEnd()) {
            if (peek() == '\n') line++;
            advance();
        }
        if (isAtEnd()) {
            Cot.error(line, "Unterminated string");
            return;
        }

        String val = source.substring(start+1, current);
        addToken(TokenType.STRING, val);
        advance();
    }

    // ingests a valid number literal token
    void digit() {
        while (isDigit(peek())) advance();

        // if floating point number
        if (peek() == '.' && isDigit(peekNext())) {
            advance();
            while (isDigit(peek())) advance();
        }

        double val = Double.parseDouble(source.substring(start, current));
        addToken(TokenType.NUMBER, val);
    }

    // ingests a valid identifier (or reserved word)
    void identifier() {
	while (isAlphaNum(peek())) advance();

        String lexeme = source.substring(start, current);
        TokenType type = keywords.getOrDefault(lexeme, TokenType.IDENTIFIER);

        addToken(type);
    }
}
