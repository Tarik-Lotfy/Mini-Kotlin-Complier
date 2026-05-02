package lexer

enum class TokenType {
    IDENTIFIER,
    NUMBER,

    PLUS, MINUS, MUL, DIV,
    ASSIGN,

    LPAREN, RPAREN,
    LBRACE, RBRACE,

    IF,WHILE,THEN,DO,BEGIN,END,

    GT, LT, GTE, LTE, EQ, NEQ,

    EOF
}