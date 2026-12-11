package toc.assignment2.cot;

import java.util.List;

interface Printer {
    String print(Expr expr); 
    String print(Stmt stmt); 
    String print(List<Stmt> stmts);
}
