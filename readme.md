
# Table of Contents

1.  [Example program for cot](#org9d166ae)
2.  [Grammar of cot](#orge368206)
    1.  [Variables (Non-Terminals)](#org79281b4)
    2.  [Terminals](#orge843968)
    3.  [Productions](#org84b6a0d)
    4.  [Start Symbol](#orgdc2fae7)
3.  [Use the parser](#org33decad)
    1.  [Build](#orgf15a36a)
    2.  [Run](#orgc9ee5b5)

A lexical analyzer and parser for a custom language, named "cot" (reverse of "toc")


<a id="org9d166ae"></a>

# Example program for cot

    class Person {
        canEat() {
            if (timesToEat <= 0) isFull = true;
            else isFull = false;
            return isFull;
        }
    }
    
    class Food {
        make() {
            print "preparing " + name;
        }
    
        eat() {
            print "eating " + name;
        }
    }
    
    fun countDown(start, end) {
        if (end > start) {
            var tmp = end;
            end = start;
            start = tmp;
        }
        for (var i = start; i >= end; i = i-1) {
            print i;
        }
    }
    
    var me = Person();
    me.isFull = false;
    me.timesToEat = 10;
    
    var bread = Food();
    bread.name = "baguette";
    
    print "Eating in..";
    countDown(3, 1);
    
    print "Eating now";
    
    while (me.timesToEat > 0) {
        bread.eat();
        me.timesToEat = me.timesToEat - 1;
    }
    
    if (!me.canEat())
        print "Done eating, belly full";
    else {
        print "Still hungry";
    }


<a id="orge368206"></a>

# Grammar of cot

It is a Context Free Grammar (CFG), 'G'
where G = (V, T, P, S)


<a id="org79281b4"></a>

## Variables (Non-Terminals)

V is the set of variables (non terminals) = { program, declaration, classDecl, funDecl, function, parameters, varDecl, statement, exprStmt, forStmt, ifStmt, printStmt, returnStmt, whileStmt, block, expression, anonyfun, assignment, logic<sub>or</sub>, logic<sub>and</sub>, equality, comparison, term, factor, unary, call, arguments, primary }


<a id="orge843968"></a>

## Terminals

T is the set of terminals = { NUMBER, STRING, true, false, nil, IDENTIFIER, EOF, 'class', '}', '{', 'fun', '(', ')', 'var', ';', 'for', 'if', 'while', 'print', 'return', '.', '`', 'or', 'and', '!`', '`=', '>`', '<=', '<', '>', '-', '+', '/', '\*', '!', '-', ',' }\
where, NUMBER is a number (ex. 1, 5923, 42)\
       STRING is a collection of symbols enclosed in '"' (ex. "string", " ", "hi")\
       IDENTIFIER is non-reserved word (used for variable, function and class names)\
       EOF is the end of file symbol


<a id="org84b6a0d"></a>

## Productions

P is the set of all productions

production representation in BNF:

    
    program      -> declaration* EOF ;
    
    declaration  -> classDecl
                 | funDecl
                 | varDecl
                 | statement ;
    
    classDecl    -> "class" IDENTIFIER "{" function* "}" ;
    
    funDecl      -> "fun" function ;
    function     -> IDENTIFIER "(" parameters? ")" block ;
    parameters   -> IDENTIFIER ( "," IDENTIFIER )* ;
    
    varDecl      -> "var" IDENTIFIER ( "=" expression )? ";" ;
    
    statement    -> exprStmt
                 | forStmt
                 | ifStmt
                 | printStmt
                 | returnStmt
                 | whileStmt
                 | block ;
    
    exprStmt     -> expression ";" ;
    forStmt      -> "for" "(" ( varDecl | exprStmt | ";" ) ;
    ifStmt       -> "if" "(" expression ")" statement ( "else" statement )? ;
    printStmt    -> "print" expression ";" ;
    returnStmt   -> "return" expression? ";" ;
    whileStmt    -> "while" "(" expression ")" statement ;
    block        -> "{" declaration* "}" ;
    
    
    expression   -> anonyfun ;
    
    anonyfun     -> "fun" "(" arguments? ")" block | assignment ;
    
    assignment   -> ( call "." )? IDENTIFIER "=" assignment
                 | logic_or ;
    
    logic_or     -> logic_and ( "or" logic_and )* ;
    
    logic_and    -> equality ( "and" equality )* ;
    
    equality     -> comparison ( ( "!=" | "==" ) comparison )* ;
    
    comparison   -> term ( ( ">" | ">=" | "<" | "<=" ) term )* ;
    
    term         -> factor ( ( "-" | "+" ) factor )* ;
    
    factor       -> unary ( ( "/" | "*" ) unary )* ;
    
    unary        -> ( "!" | "-" ) unary | call ;
    
    call         -> primary ( "(" arguments? ")" | "." IDENTIFIER )* ;
    arguments    -> expression ( "," expression )* ;
    
    primary      -> NUMBER | STRING | "true" | "false" | "nil"
                 | "(" expression ")" | IDENTIFIER ;


<a id="orgdc2fae7"></a>

## Start Symbol

S is the start symbol, here S = program


<a id="org33decad"></a>

# Use the parser


<a id="orgf15a36a"></a>

## Build

To build, run (from the project root):

    ./gradlew build


<a id="orgc9ee5b5"></a>

## Run

Run the jcot shell script after build to start a REPL version of the parser\
or add a file's path as an argument to parse a full file of code

    # to run in REPL:
    ./jcot
    # to parse a file:
    ./jcot [filepath]

