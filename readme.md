
# Table of Contents

1.  [grammar of cot](#org7900926)
    1.  [Variables (Non-Terminals)](#org3d3e63f)
    2.  [Terminals](#org49ec7ac)
    3.  [Productions](#org7943f8d)
    4.  [Start Symbol](#org6a82024)
2.  [use the parser](#org92e9cab)
    1.  [Build](#org0df797e)
    2.  [Run](#org1f7875f)
3.  [example](#orgfe506b4)
    1.  [example cot program](#org813f60e)
    2.  [example output](#orgf10d321)
        1.  [tree style](#orgd76d752)
        2.  [lisp style? (parentheses)](#org7b0a418)

A lexical analyzer and parser for a custom language, named "cot" (reverse of "toc")


<a id="org7900926"></a>

# grammar of cot

It is a Context Free Grammar (CFG), 'G'
where G = (V, T, P, S)


<a id="org3d3e63f"></a>

## Variables (Non-Terminals)

V is the set of variables (non terminals) = { program, declaration, classDecl, funDecl, function, parameters, varDecl, statement, exprStmt, forStmt, ifStmt, printStmt, returnStmt, whileStmt, block, expression, anonyfun, assignment, logic_or, logic_and, equality, comparison, term, factor, unary, call, arguments, primary }


<a id="org49ec7ac"></a>

## Terminals

T is the set of terminals = { NUMBER, STRING, true, false, nil, IDENTIFIER, EOF, 'class', '}', '{', 'fun', '(', ')', 'var', ';', 'for', 'if', 'while', 'print', 'return', '.', '\`', 'or', 'and', '!', '=', '>', '<=', '<', '>', '-', '+', '/', '\*', '!', '-', ',' } \
where, NUMBER is a number (ex. 1, 5923, 42) \
       STRING is a collection of symbols enclosed in '"' (ex. "string", " ", "hi") \
       IDENTIFIER is non-reserved word (used for variable, function and class names) \
       EOF is the end of file symbol


<a id="org7943f8d"></a>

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


<a id="org6a82024"></a>

## Start Symbol

S is the start symbol, here S = program


<a id="org92e9cab"></a>

# use the parser


<a id="org0df797e"></a>

## Build

To build, run (from the project root):

    ./gradlew build


<a id="org1f7875f"></a>

## Run

Run the jcot shell script after build to start a REPL version of the parser \
or add a file's path as an argument to parse a full file of code

    # to run in REPL:
    ./jcot
    # to parse a file:
    ./jcot filepath

add the --tree flag as a command line argument to print the syntax tree in tree style 


<a id="orgfe506b4"></a>

# example


<a id="org813f60e"></a>

## example cot program

test/full.cot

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


<a id="orgf10d321"></a>

## example output


<a id="orgd76d752"></a>

### tree style

    
    $ ./jcot --tree test/full.cot                                                                                                                                                                                                               <<
    
    program
     ├─ class_stmt
     │   ├─ class_name Person
     │   └─ body
     │       └─ fun_def
     │           ├─ fun_name canEat
     │           ├─ params
     │           └─ fun_body
     │               ├─ if_stmt
     │               │   ├─ cond
     │               │   │   └─ <=
     │               │   │       ├─ var_access timesToEat
     │               │   │       └─ 0.0
     │               │   ├─ then
     │               │   │   └─ =
     │               │   │       ├─ isFull
     │               │   │       └─ true
     │               │   └─ else
     │               │       └─ =
     │               │           ├─ isFull
     │               │           └─ false
     │               └─ return
     │                   └─ var_access isFull
     ├─ class_stmt
     │   ├─ class_name Food
     │   └─ body
     │       ├─ fun_def
     │       │   ├─ fun_name make
     │       │   ├─ params
     │       │   └─ fun_body
     │       │       └─ print_stmt
     │       │           └─ +
     │       │               ├─ preparing
     │       │               └─ var_access name
     │       └─ fun_def
     │           ├─ fun_name eat
     │           ├─ params
     │           └─ fun_body
     │               └─ print_stmt
     │                   └─ +
     │                       ├─ eating
     │                       └─ var_access name
     ├─ fun_def
     │   ├─ fun_name countDown
     │   ├─ params
     │   │   ├─ start
     │   │   └─ end
     │   └─ fun_body
     │       ├─ if_stmt
     │       │   ├─ cond
     │       │   │   └─ >
     │       │   │       ├─ var_access end
     │       │   │       └─ var_access start
     │       │   └─ then
     │       │       └─ block_stmt
     │       │           ├─ var
     │       │           │   ├─ var_name tmp
     │       │           │   └─ initializer_expr
     │       │           │       └─ var_access end
     │       │           ├─ =
     │       │           │   ├─ end
     │       │           │   └─ var_access start
     │       │           └─ =
     │       │               ├─ start
     │       │               └─ var_access tmp
     │       └─ block_stmt
     │           ├─ var
     │           │   ├─ var_name i
     │           │   └─ initializer_expr
     │           │       └─ var_access start
     │           └─ while_stmt
     │               ├─ cond
     │               │   └─ >=
     │               │       ├─ var_access i
     │               │       └─ var_access end
     │               └─ body
     │                   └─ block_stmt
     │                       ├─ block_stmt
     │                       │   └─ print_stmt
     │                       │       └─ var_access i
     │                       └─ =
     │                           ├─ i
     │                           └─ -
     │                               ├─ var_access i
     │                               └─ 1.0
     ├─ var
     │   ├─ var_name me
     │   └─ initializer_expr
     │       └─ fun_call
     │           ├─ callee_name
     │           │   └─ var_access Person
     │           └─ args
     ├─ set
     │   ├─ object_name
     │   │   └─ var_access me
     │   ├─ attribute_name isFull
     │   └─ value
     │       └─ false
     ├─ set
     │   ├─ object_name
     │   │   └─ var_access me
     │   ├─ attribute_name timesToEat
     │   └─ value
     │       └─ 10.0
     ├─ var
     │   ├─ var_name bread
     │   └─ initializer_expr
     │       └─ fun_call
     │           ├─ callee_name
     │           │   └─ var_access Food
     │           └─ args
     ├─ set
     │   ├─ object_name
     │   │   └─ var_access bread
     │   ├─ attribute_name name
     │   └─ value
     │       └─ baguette
     ├─ print_stmt
     │   └─ Eating in..
     ├─ fun_call
     │   ├─ callee_name
     │   │   └─ var_access countDown
     │   └─ args
     │       ├─ 3.0
     │       └─ 1.0
     ├─ print_stmt
     │   └─ Eating now
     ├─ while_stmt
     │   ├─ cond
     │   │   └─ >
     │   │       ├─ get
     │   │       │   ├─ object_name
     │   │       │   │   └─ var_access me
     │   │       │   └─ attribute_name timesToEat
     │   │       └─ 0.0
     │   └─ body
     │       └─ block_stmt
     │           ├─ fun_call
     │           │   ├─ callee_name
     │           │   │   └─ get
     │           │   │       ├─ object_name
     │           │   │       │   └─ var_access bread
     │           │   │       └─ attribute_name eat
     │           │   └─ args
     │           └─ set
     │               ├─ object_name
     │               │   └─ var_access me
     │               ├─ attribute_name timesToEat
     │               └─ value
     │                   └─ -
     │                       ├─ get
     │                       │   ├─ object_name
     │                       │   │   └─ var_access me
     │                       │   └─ attribute_name timesToEat
     │                       └─ 1.0
     └─ if_stmt
         ├─ cond
         │   └─ !
         │       └─ fun_call
         │           ├─ callee_name
         │           │   └─ get
         │           │       ├─ object_name
         │           │       │   └─ var_access me
         │           │       └─ attribute_name canEat
         │           └─ args
         ├─ then
         │   └─ print_stmt
         │       └─ Done eating, belly full
         └─ else
             └─ block_stmt
                 └─ print_stmt
                     └─ Still hungry


<a id="org7b0a418"></a>

### lisp style? (parentheses)

    
    $ ./jcot test/full.cot                                                                                                                                                                                                                      <<
    
    (class Person
      (def_fun canEat( ) (block_stmt
          (if (cond (<= timesToEat 0.0))
            (then (= isFull true))
            (else (= isFull false))
          )
          (return isFull)
        )
      )
    )
    (class Food
      (def_fun make( ) (block_stmt
          (print (+ preparing  name))
        )
      )
      (def_fun eat( ) (block_stmt
          (print (+ eating  name))
        )
      )
    )
    (def_fun countDown( start end ) (block_stmt
        (if (cond (> end start))
          (then (block_stmt
            (var tmp end)
            (= end start)
            (= start tmp)
          ))
          (else null)
        )
        (block_stmt
          (var i start)
          (while (cond (>= i end))
            (block_stmt
              (block_stmt
                (print i)
              )
              (= i (- i 1.0))
            )
          )
        )
      )
    )
    (var me (call_fun Person (args)))
    (set (isFull me) false)
    (set (timesToEat me) 10.0)
    (var bread (call_fun Food (args)))
    (set (name bread) baguette)
    (print Eating in..)
    (call_fun countDown (args 3.0 1.0))
    (print Eating now)
    (while (cond (> (get timesToEat me) 0.0))
      (block_stmt
        (call_fun (get eat bread) (args))
        (set (timesToEat me) (- (get timesToEat me) 1.0))
      )
    )
    (if (cond (! (call_fun (get canEat me) (args))))
      (then (print Done eating, belly full))
      (else (block_stmt
        (print Still hungry)
      ))
    )

