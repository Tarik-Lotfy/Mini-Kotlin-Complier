package lexer

class Lexer(private val input: String) {

    private var position = 0
    private var currentChar: Char? = if (input.isNotEmpty()) input[0] else null

    private fun advance() {
        position++
        currentChar = if (position < input.length) input[position] else null
    }

    private fun skipWhitespace() {
        while (currentChar != null && currentChar!!.isWhitespace()) {
            advance()
        }
    }

    private fun number(): Token {
        val start = position
        var result = ""

        while (currentChar != null && currentChar!!.isDigit()) {
            result += currentChar
            advance()
        }

        return Token(TokenType.NUMBER, result, start)
    }

    private fun identifier(): Token {
        val start = position
        var result = ""

        while (currentChar != null && (currentChar!!.isLetterOrDigit())) {
            result += currentChar
            advance()
        }

        return when (result.uppercase()) {
            "IF" -> Token(TokenType.IF, result, start)
            "THEN" -> Token(TokenType.THEN, result, start)
            "WHILE" -> Token(TokenType.WHILE, result, start)
            "DO" -> Token(TokenType.DO, result, start)
            "BEGIN" -> Token(TokenType.BEGIN, result, start)
            "END" -> Token(TokenType.END, result, start)
            else -> Token(TokenType.IDENTIFIER, result, start)
        }
    }

    fun getNextToken(): Token {
        while (currentChar != null) {

            if (currentChar!!.isWhitespace()) {
                skipWhitespace()
                continue
            }

            if (currentChar!!.isDigit()) return number()
            if (currentChar!!.isLetter()) return identifier()

            if (currentChar == '+') {
                advance()
                return Token(TokenType.PLUS, "+", position)
            }

            if (currentChar == '-') {
                advance()
                return Token(TokenType.MINUS, "-", position)
            }

            if (currentChar == '*') {
                advance()
                return Token(TokenType.MUL, "*", position)
            }

            if (currentChar == '/') {
                advance()
                return Token(TokenType.DIV, "/", position)
            }

            if (currentChar == '(') {
                advance()
                return Token(TokenType.LPAREN, "(", position)
            }

            if (currentChar == ')') {
                advance()
                return Token(TokenType.RPAREN, ")", position)
            }

            if (currentChar == '{') {
                advance()
                return Token(TokenType.LBRACE, "{", position)
            }

            if (currentChar == '}') {
                advance()
                return Token(TokenType.RBRACE, "}", position)
            }
            if (currentChar == '=') {
                advance()

                if (currentChar == '=') {
                    advance()
                    return Token(TokenType.EQ, "==", position)
                }

                return Token(TokenType.ASSIGN, "=", position)
            }
            if (currentChar == '>') {
                advance()
                if (currentChar == '=') {
                    advance()
                    return Token(TokenType.GTE, ">=", position)
                }
                return Token(TokenType.GT, ">", position)
            }

            if (currentChar == '<') {
                advance()
                if (currentChar == '=') {
                    advance()
                    return Token(TokenType.LTE, "<=", position)
                }
                return Token(TokenType.LT, "<", position)
            }

            if (currentChar == '!') {
                advance()
                if (currentChar == '=') {
                    advance()
                    return Token(TokenType.NEQ, "!=", position)
                }
            }

            throw Exception("Unknown character: $currentChar")
        }

        return Token(TokenType.EOF, "", position)
    }
}