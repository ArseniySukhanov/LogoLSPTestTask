# LOGO LSP server
In this repository lies an initial stage of building LSP server for LOGO language in Kotlin made for test task.

## What is implemented 
- Lexer
## Main roadblocks
LOGO language is mostly using Polish Notation with few notable exceptions like mathematical operations `+`,`-`,`*`,`/`
and operation which defines new functions `TO ... END`. And this brings one to two important points:
1. Yes, all other operations are indeed in Polish Notation.
   
    There are three main types of values: Numbers, Words (written like `"example`), and Lists (Arrays and Strings are not 
implemented here). Lists are typeless ordered collections. They can contain numbers, words and/or lists and there are 
two ways to define them
    - ``(list ...)``
    - ``[...]``
   
    with difference between them that first list would evaluate values inside it, while the second identifies 
everything, as words, or lists of words. For example: `(list 3+2 "something "TO "END)` would be equivalent to 
`[ 5 something TO END ]` and in the same vein `[ 2+3 "something "TO "END]` is equivalent to `(list "2+3 ""something 
""TO ""END)`.

    And this leads as to operation like ``Repeat 5 [forward 50]``. It is actually not a function with parameter 5 and a 
body it is a function `Repeat`, which takes number (or a word which can be brought to number. `"5` is equal to `5` in 
LOGO) and a List. It also means that one can define variable `x` with value `[forward 50]` and then use it like `Repeat
5 :x` and it would work. In other words Lists are not only collections but also can be lambdas.
And this obviously can be generalized to most other functions, which proves that they are just statements with constant
number of parameters in Polish notation.
2. All the exceptions have analogs in Polish notation like instead of `2 + 3` one can write `sum 2 3`. Even `TO ...
END` is equivalent to `DEFINE` operation.

This brings one to the problem with lexer. Most of the meaningful parts of the program are actually inside lists, which
in case of the syntax highlighting creates pretty boring picture, because in this case they would highlight like just 
words or all would highlight like lambdas. Or one would have to parse the whole program to identify which of the lists 
are going to be executed and which are not, which as going to be discussed in part about parsing is not entirely 
possible.