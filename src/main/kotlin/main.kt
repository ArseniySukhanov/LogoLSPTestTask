import interpreter.Lexer

fun main(){
    val lexer = Lexer(object {}.javaClass.classLoader.getResource("example0.txt").readText())
    for(item in lexer.initScanTokens()){
        println(item)
    }
}