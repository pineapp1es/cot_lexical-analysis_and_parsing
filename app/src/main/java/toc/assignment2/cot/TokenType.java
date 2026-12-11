package toc.assignment2.cot;

enum TokenType {

    // punctuation?
    LEFT_PAREN, RIGHT_PAREN,
    LEFT_BRACE, RIGHT_BRACE,
    COMMA, DOT, SEMICOLON,

    // arithmetic operators
    MINUS, PLUS, STAR, SLASH,

    // comparision/logical?
    BANG, BANG_EQUAL, EQUAL, EQUAL_EQUAL,
    GREATER, GREATER_EQUAL,
    LESS, LESS_EQUAL,

    // literals
    IDENTIFIER, STRING, NUMBER,

    // keywords
    AND, OR,
    TRUE, FALSE,
    IF, ELSE,
    WHILE, FOR,
    CLASS, SUPER, THIS,
    FUN, VAR, NIL,
    RETURN,
    PRINT,
    BREAK,

    // END OF  FILE
    EOF,

}
