package parser

import lexer.Lexer
import lexer.TokenType

/*
Grammar (Kotlin Mini)

Program   → StmtList

StmtList  → Stmt StmtList | empty

Stmt      → id = Expr
          | if ( Cond ) Block
          | while ( Cond ) Block

Block     → { StmtList }

Expr      → Term Expr'
Expr'     → + Term Expr' | - Term Expr' | empty

Term      → Factor Term'
Term'     → * Factor Term' | / Factor Term' | empty

Factor    → number | id | ( Expr )

Cond      → Expr RelOp Expr

RelOp     → > | < | >= | <= | == | !=
*/


class Parser(private val lexer: Lexer) {

    private var currentToken = lexer.getNextToken()

    // =========================
    // Utility
    // =========================
    private fun eat(type: TokenType) {
        if (currentToken.type == type) {
            currentToken = lexer.getNextToken()
        } else {
            throw Exception("Expected $type but found ${currentToken.type}")
        }
    }

    // =========================
    // Program entry
    // =========================
    fun parse(): Node {
        val root = Node("Program")
        root.children.add(statementList())
        return root
    }

    // =========================
    // StmtList → Stmt StmtList | empty
    // =========================
    private fun statementList(): Node {
        val node = Node("StmtList")

        while (currentToken.type != TokenType.RBRACE &&
            currentToken.type != TokenType.EOF) {
            node.children.add(statement())
        }

        return node
    }

    // =========================
    // Stmt
    // =========================
    private fun statement(): Node {
        return when (currentToken.type) {

            TokenType.IDENTIFIER -> {
                val stmtNode = Node("Assign")

                val idNode = Node("ID(${currentToken.value})")
                eat(TokenType.IDENTIFIER)

                eat(TokenType.ASSIGN)

                val exprNode = expression()

                stmtNode.children.add(idNode)
                stmtNode.children.add(Node("="))
                stmtNode.children.add(exprNode)

                stmtNode
            }

            TokenType.IF -> {
                val ifNode = Node("IF")

                eat(TokenType.IF)
                eat(TokenType.LPAREN)

                val condNode = condition()

                eat(TokenType.RPAREN)

                val blockNode = block()

                ifNode.children.add(condNode)
                ifNode.children.add(blockNode)

                ifNode
            }

            TokenType.WHILE -> {
                val whileNode = Node("WHILE")

                eat(TokenType.WHILE)
                eat(TokenType.LPAREN)

                val condNode = condition()

                eat(TokenType.RPAREN)

                val blockNode = block()

                whileNode.children.add(condNode)
                whileNode.children.add(blockNode)

                whileNode
            }

            else -> throw Exception("Invalid statement starting with ${currentToken.type}")
        }
    }

    // =========================
    // Block → { StmtList }
    // =========================
    private fun block(): Node {
        val blockNode = Node("Block")

        eat(TokenType.LBRACE)
        blockNode.children.add(statementList())
        eat(TokenType.RBRACE)

        return blockNode
    }

    // =========================
    // Expr → Term Expr'
    // =========================
    private fun expression(): Node {
        var node = term()

        while (currentToken.type == TokenType.PLUS ||
            currentToken.type == TokenType.MINUS) {

            val op = currentToken
            eat(currentToken.type)

            val right = term()

            val newNode = Node(op.value)
            newNode.children.add(node)
            newNode.children.add(right)

            node = newNode
        }

        return node
    }

    // =========================
    // Term → Factor Term'
    // =========================
    private fun term(): Node {
        var node = factor()

        while (currentToken.type == TokenType.MUL ||
            currentToken.type == TokenType.DIV) {

            val op = currentToken
            eat(currentToken.type)

            val right = factor()

            val newNode = Node(op.value)
            newNode.children.add(node)
            newNode.children.add(right)

            node = newNode
        }

        return node
    }

    // =========================
    // Factor
    // =========================
    private fun factor(): Node {
        return when (currentToken.type) {

            TokenType.NUMBER -> {
                val node = Node("NUMBER(${currentToken.value})")
                eat(TokenType.NUMBER)
                node
            }

            TokenType.IDENTIFIER -> {
                val node = Node("ID(${currentToken.value})")
                eat(TokenType.IDENTIFIER)
                node
            }

            TokenType.LPAREN -> {
                eat(TokenType.LPAREN)
                val node = expression()
                eat(TokenType.RPAREN)
                node
            }

            else -> throw Exception("Invalid factor: ${currentToken.type}")
        }
    }

    // =========================
    // Condition → Expr RelOp Expr
    // =========================
    private fun condition(): Node {
        val left = expression()

        val op = currentToken

        when (currentToken.type) {
            TokenType.GT, TokenType.LT,
            TokenType.GTE, TokenType.LTE,
            TokenType.EQ, TokenType.NEQ -> {
                eat(currentToken.type)
            }
            else -> throw Exception("Expected relational operator")
        }

        val right = expression()

        val condNode = Node(op.value)
        condNode.children.add(left)
        condNode.children.add(right)

        return condNode
    }
}