package interpreter

import jsonStruct.Position
import jsonStruct.Range

data class Token(val token: TokenType, val lexeme: String, val literal: Any?, val position: Range)

enum class TokenType {
    // Single-character tokens
    LeftBracket, RightBracket, LeftParen, RightParen, Plus, Minus, Star, Div, Mod, Equal, Less, More,

    // Literals
    /*LogoList,*/ LogoNum, LogoWord, Variable, LogoFun,

    // Keywords
    Forward, Back, Left, Right, Home, Setx, Sety, Setxy, Setheading, Arc, Ellipse,
    Pos, Xcor, Ycor, Heading, Towards,
    Showturtle, Hideturtle, Clean, Clearscreen, Fill, Filled, Label, Setlabelheight, Print, Wrap, Window, Fence,
    Shownp, Labelsize,
    Penup, Pendown, Setcolor, Setwidth, Changeshape,
    Pendownp, Pensize, Pencolor,
    To, Define, End, Def, Run,
    Make, Name, Thing, Localmake,
    Repeat, For, Repcount, If, Ifelse, Test, Iftrue, Iffalse, Wait, Bye, Dotimes, Dowhile, While, Dountil, Until,
    Parenlist, First, Butfirst, Last, Butlast, Item, Pick,
    Sum, Difference, Random, Modulo, Power,
    Readword, Readlist,
    Wordp, Listp, Numberp, Emptyp, Equalp, Notequalp, Beforep, Substringp
}


fun error(message: String, position: Position) {
    println("Error: $message at line ${position.line}, character ${position.character}")
}


class Lexer(var document: String) {
    /**
     * Scans provided to the `Lexer` file for tokens and returns them
     */
    fun initScanTokens(): List<Token> {
        tokens.clear()
        insideBrackets = 0
        while (!isAtEnd()) {
            start = current
            startLine = line
            startCharacter = character
            scanToken()
        }
        if (insideBrackets > 0) {
            error("Unexpected [, could not find closing ]", insideBracketsPos as Position)
        }
        return tokens
    }

    private companion object {
        /**
         * Maps names of the language reserved words to their `TokenType`
         */
        val keywords: Map<String, TokenType> = mapOf(
            "forward" to Forward, "fd" to Forward,
            "back" to Back, "bk" to Back,
            "left" to Left, "lt" to Left,
            "right" to Right, "rt" to Right,
            "home" to Home,
            "setx" to Setx,
            "sety" to Sety,
            "setxy" to Setxy,
            "setheading" to Setheading, "seth" to Setheading,
            "arc" to Arc,
            "ellipse" to Ellipse,
            "pos" to Pos,
            "xcor" to Xcor,
            "ycor" to Ycor,
            "heading" to Heading,
            "towards" to Towards,
            "showturtle" to Showturtle, "st" to Showturtle,
            "hideturtle" to Hideturtle, "ht" to Hideturtle,
            "clean" to Clean,
            "clearscreen" to Clearscreen, "cs" to Clearscreen,
            "fill" to Fill,
            "filled" to Filled,
            "label" to Label,
            "setlabelheight" to Setlabelheight,
            "print" to Print,
            "wrap" to Wrap,
            "window" to Window,
            "fence" to Fence,
            "shownp" to Shownp, "shown?" to Shownp,
            "labelsize" to Labelsize,
            "penup" to Penup, "pu" to Penup,
            "pendown" to Pendown, "pd" to Pendown,
            "setcolor" to Setcolor, "setpencolor" to Setcolor,
            "setwidth" to Setwidth, "setpensize" to Setwidth,
            "changeshape" to Changeshape, "csh" to Changeshape,
            "pendownp" to Pendownp, "pendown?" to Pendownp,
            "pencolor" to Pencolor, "pc" to Pencolor,
            "pensize" to Pensize,
            "to" to To,
            "define" to Define,
            "end" to End,
            "def" to Def,
            "run" to Run,
            "make" to Make,
            "name" to Name,
            "thing" to Thing,
            "localmake" to Localmake,
            "repeat" to Repeat,
            "for" to For,
            "repcount" to Repcount,
            "if" to If,
            "ifelse" to Ifelse,
            "test" to Test,
            "iftrue" to Iftrue,
            "iffalse" to Iffalse,
            "wait" to Wait,
            "bye" to Bye,
            "dotimes" to Dotimes,
            "do.while" to Dowhile,
            "while" to While,
            "do.until" to Dountil,
            "until" to Until,
            "first" to First,
            "butfirst" to Butfirst, "bf" to Butfirst,
            "last" to Last,
            "butlast" to Butlast, "bl" to Butlast,
            "item" to Item,
            "pick" to Pick,
            "sum" to Sum,
            "difference" to Difference,
            "random" to Random,
            "modulo" to Modulo,
            "power" to Power,
            "readword" to Readword,
            "readlist" to Readlist,
            "wordp" to Wordp,
            "listp" to Listp,
            "numberp" to Numberp,
            "emptyp" to Emptyp,
            "equalp" to Equalp,
            "notequalp" to Notequalp,
            "beforep" to Beforep,
            "substringp" to Substringp,
        )
    }

    /**
     * Shows how many unclosed square brackets are there
     */
    private var insideBrackets = 0

    /**
     * Shows a position of the first unclosed square bracket or null
     */
    private var insideBracketsPos: Position? = null
    private var start = 0
    private var startLine = 0u
    private var startCharacter = 0u
    private var current = 0
    private var line = 0u
    private var character = 0u
    private val tokens = mutableListOf<Token>()

    /**
     * Scans for one token
     */
    private fun scanToken() {
        if (insideBrackets > 0) {
            when (val c: Char = advance()) {
                ';' -> {
                    @Suppress("ControlFlowWithEmptyBody")
                    while (!isAtEnd() && advance() != '\n') {
                    }
                    line++
                    character = 0u
                }

                ']' -> {
                    addToken(RightBracket)
                    insideBrackets--
                }

                '[' -> {
                    addToken(LeftBracket)
                    insideBrackets++
                }

                ' ' -> return
                '\r' -> return
                '\n' -> {
                    line++
                    character = 0u
                    return
                }

                else -> {
                    if (isSymbol(c)) {
                        addWord(0)
                    } else {
                        error("Unexpected character $c", Position(line, character - 1u))
                    }
                }
            }
        } else {
            when (val c: Char = advance()) {
                ';' -> {
                    @Suppress("ControlFlowWithEmptyBody")
                    while (!isAtEnd() && advance() != '\n') {
                    }
                    line++
                    character = 0u
                }

                '[' -> {
                    addToken(LeftBracket)
                    insideBrackets++
                    insideBracketsPos = Position(line, character - 1u)
                }

                ']' -> {
                    addToken(TokenType.RightBracket)
                    error("Unexpected ], could not find paired [", Position(line, character - 1u))
                }

                ')' -> addToken(RightParen)
                '+' -> addToken(Plus)
                '-' -> addToken(Minus)
                '*' -> addToken(Star)
                '/' -> addToken(Div)
                '%' -> addToken(Mod)
                '=' -> addToken(Equal)
                '<' -> addToken(Less)
                '>' -> addToken(More)
                '"' -> addWord(1)
                '\'' -> addWord(1)
                '(' -> {
                    if (!matchList()) {
                        addToken(LeftParen)
                    }
                }

                ':' -> addVariable()
                ' ' -> return
                '\r' -> return
                '\n' -> {
                    line++
                    character = 0u
                    return
                }

                else -> {
                    if (isDigit(c)) {
                        addNumber()
                    } else {
                        if (isSymbol(c)) {
                            while (!isAtEnd() && isSymbol(peek())) {
                                advance()
                            }
                            addToken(keywords[document.substring(start, current).lowercase()] ?: LogoFun)
                        } else {
                            error("Unexpected character $c", Position(line, character - 1u))
                        }
                    }
                }
            }
        }

    }

    /**
     * Show character at the `current` position and move to the next one
     */
    private fun advance(): Char {
        character++
        return document[current++]
    }

    /**
     * Show character at the `current` position without changing a state of the file
     *
     * If the end of the file is reached returns null symbol `\u0000`
     */
    private fun peek(): Char {
        return peek(0)
    }

    /**
     * Show character at the `current + offset` position without changing a state of the file
     *
     * If the end of the file is reached returns null symbol `\u0000`
     */
    private fun peek(offset: Int): Char {
        if (current + offset >= document.length) return '\u0000'
        return document[current + offset]
    }

    /**
     * Checks if next word after maybe some spacers is "list"
     */
    private fun matchList(): Boolean {
        var pseudoCurrent = 0
        var pseudoLine = line
        var pseudoCharacter = character
        while (peek(pseudoCurrent) == ' ' || peek(pseudoCurrent) == '\n'
            || peek(pseudoCurrent) == '\r'
        ) {
            pseudoCharacter++
            if (peek(pseudoCurrent++) == '\n') {
                pseudoLine++
                pseudoCharacter = 0u
            }
        }
        if (document.substring(pseudoCurrent, pseudoCurrent + 4).lowercase() == "list"
            && !isSymbol(peek(pseudoCurrent + 4))
        ) {
            current += pseudoCurrent + 4
            character = pseudoCharacter + 4u
            line = pseudoLine
            addToken(TokenType.Parenlist)
            return true
        }
        return false
    }

    /**
     * Check if the end of the file is reached
     */
    private fun isAtEnd() = (current >= document.length)
    private fun addWord(wordOffset: Int) {
        while (!isAtEnd() && isSymbol(document[current])) {
            advance()
        }
        addToken(LogoWord, document.substring(start + wordOffset, current))
    }

    private fun addVariable() {
        while (!isAtEnd() && isSymbol(document[current])) {
            advance()
        }
        addToken(Variable)
    }

    private fun addNumber() {
        while (isDigit(peek())) {
            advance()
        }
        if (peek() == '.' && isDigit(peek(1))) {
            advance()
            advance()
        }
        while (isDigit(peek())) {
            advance()
        }
        addToken(LogoNum, document.substring(start, current).toInt())
    }

    /**
     * Checks if element `char` is any used symbol apart from spacers, comments and [,]
     */
    private fun isSymbol(char: Char) =
        (char in '!'..':' || char in '<'..'Z' || char in 'a'..'z' || char == '\\')

    /**
     * Checks if element `char` is a digit
     */
    private fun isDigit(char: Char) = char in '0'..'9'
    private fun addToken(type: TokenType) {
        addToken(type, null)
    }

    private fun addToken(type: TokenType, literal: Any?) {
        tokens.add(
            Token(
                token = type,
                lexeme = document.substring(start, current),
                literal = literal,
                position = Range(
                    Position(line = startLine, character = startCharacter),
                    Position(line = line, character = character-1u)
                )
            )
        )
    }

}