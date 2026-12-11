package toc.assignment2.cot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import toc.assignment2.cot.Expr.AnonymousFun;
import toc.assignment2.cot.Expr.Assign;
import toc.assignment2.cot.Expr.Binary;
import toc.assignment2.cot.Expr.Call;
import toc.assignment2.cot.Expr.Get;
import toc.assignment2.cot.Expr.Grouping;
import toc.assignment2.cot.Expr.Literal;
import toc.assignment2.cot.Expr.Logical;
import toc.assignment2.cot.Expr.Set;
import toc.assignment2.cot.Expr.Unary;
import toc.assignment2.cot.Expr.Variable;
import toc.assignment2.cot.Stmt.Block;
import toc.assignment2.cot.Stmt.Break;
import toc.assignment2.cot.Stmt.Class;
import toc.assignment2.cot.Stmt.Expression;
import toc.assignment2.cot.Stmt.Function;
import toc.assignment2.cot.Stmt.If;
import toc.assignment2.cot.Stmt.Print;
import toc.assignment2.cot.Stmt.Return;
import toc.assignment2.cot.Stmt.Var;
import toc.assignment2.cot.Stmt.While;


class Node {
    String name;
    ArrayList<Node> children = new ArrayList<>();
    Node(String name) {
        this.name = name;
    }
    Node( String name, Node... children ) {
        this.name = name;
        this.children.addAll(Arrays.asList( children ));
    }

    void addChild(Node node) {
        this.children.add(node);
    }
}

class AstPrinterTreeStyle implements Expr.Visitor<Node>, Stmt.Visitor<Node>, Printer {


    ////////////////////////////////////////////////////////////////////////
    // this part of the code is from https://stackoverflow.com/a/43105321 //
    //////////////////////////////////////////////////////////////////////////////////////////////
                                                                                                //
     public interface Function1<R, T1> {                                                        //
         R invoke( T1 argument1 );                                                              //
     }                                                                                          //
                                                                                                //
     public interface Procedure1<T1> {                                                          //
         void invoke( T1 argument1 );                                                           //
     }                                                                                          //
                                                                                                //
     public static <T> void dump(T node, Function1<List<T>,T> breeder,                          //
                                 Function1<String,T> stringizer,                                //
                                 Procedure1<String> emitter) {                                  //
         emitter.invoke( stringizer.invoke( node ) );                                           //
         dumpRecursive( node, "", breeder, stringizer, emitter );                    //
     }                                                                                          //
                                                                                                //
     private static final String[][] PREFIXES = { { " ├─ ", " │  " }, { " └─ ", "    " } };     //
                                                                                                //
     private static <T> void dumpRecursive(T node, String parentPrefix,                         //
                                           Function1<List<T>,T> breeder,                        //
                                           Function1<String,T> stringizer,                      //
                                           Procedure1<String> emitter) {                        //
         for( Iterator<T> iterator = breeder.invoke( node ).iterator(); iterator.hasNext(); ) { //
             T childNode = iterator.next();                                                     //
             String[] prefixes = PREFIXES[iterator.hasNext()? 0 : 1];                           //
             emitter.invoke( parentPrefix + prefixes[0] + stringizer.invoke( childNode ) );     //
             dumpRecursive( childNode, parentPrefix + prefixes[1],                              //
                            breeder, stringizer, emitter );                                     //
         }                                                                                      //
     }                                                                                          //
    //////////////////////////////////////////////////////////////////////////////////////////////

    @Override
    public String print(Expr expr) {
        StringBuilder builder = new StringBuilder();
        dump(expr.accept(this), n -> n.children, n -> n.name, s -> builder.append(s));
        return builder.toString();
    }

    @Override
    public String print(Stmt stmt) {
        StringBuilder builder = new StringBuilder();
        dump(stmt.accept(this), n -> n.children, n -> n.name, s -> builder.append(s));
        return builder.toString();
    }

    @Override
    public String print(List<Stmt> stmts) {
        StringBuilder builder = new StringBuilder();
        Node top = new Node("program");
        for (Stmt stmt: stmts) {
            top.addChild(stmt.accept(this));
        }
            dump(top, n -> n.children,
                 n -> n.name, s -> builder.append(s).append("\n"));
        return builder.toString();
    }



    @Override
    public Node visitExpressionStmt(Expression stmt) {
        return stmt.expression.accept(this);
    }

    @Override
    public Node visitPrintStmt(Print stmt) {
        return new Node("print_stmt", stmt.expression.accept(this));
    }

    @Override
    public Node visitVarStmt(Var stmt) {
        Node tree = new Node("var",
                        new Node("var_name " + stmt.name.lexeme)
                       );
        Node initializer = new Node("initializer_expr ");
        if (stmt.initializer == null) initializer.addChild(new Node("nil"));
        else initializer.addChild(stmt.initializer.accept(this));

        tree.addChild(initializer);

        return tree;
    }

    @Override
    public Node visitBlockStmt(Block stmt) {
        Node tree = new Node("block_stmt");
        for (Stmt bstmt: stmt.statements) {
            tree.addChild(bstmt.accept(this));
        }

        return tree;
    }

    @Override
    public Node visitIfStmt(If stmt) {
        Node tree = new Node("if_stmt",
                             new Node("cond", stmt.condition.accept(this)),
                             new Node("then", stmt.thenBranch.accept(this))
                            );
        if (stmt.elseBranch != null) 
            tree.addChild(new Node("else", stmt.elseBranch.accept(this)));

        return tree;
    }

    @Override
    public Node visitWhileStmt(While stmt) {
        Node tree = new Node("while_stmt",
                             new Node("cond", stmt.condition.accept(this)),
                             new Node("body", stmt.body.accept(this))
                            );
        return tree;
    }

    @Override
    public Node visitBreakStmt(Break stmt) {
        return new Node("break");
    }

    @Override
    public Node visitFunctionStmt(Function stmt) {
        Node tree = new Node("fun_def", new Node("fun_name " + stmt.name.lexeme));
        Node paramNode = new Node("params");
        for (Token param: stmt.params) {
            paramNode.addChild(new Node(param.lexeme));
        }
        tree.addChild(paramNode);
        Node body = new Node("fun_body");
        for (Stmt bstmt: stmt.body) {
            body.addChild(bstmt.accept(this));
        }
        tree.addChild(body);

        return tree;
    }

    @Override
    public Node visitReturnStmt(Return stmt) {
        return new Node("return", stmt.value.accept(this));
    }

    @Override
    public Node visitClassStmt(Class stmt) {
        Node tree = new Node("class_stmt ", new Node("class_name " + stmt.name.lexeme));
        Node body = new Node("body");
        for (Stmt bstmt: stmt.methods) {
            body.addChild(bstmt.accept(this));
        }
        tree.addChild(body);

        return tree;
    }

    @Override
    public Node visitAssignExpr(Assign expr) {
        return new Node("=",
                        new Node(expr.name.lexeme),
                        expr.value.accept(this)
                       );
    }

    @Override
    public Node visitBinaryExpr(Binary expr) {
        return new Node(expr.operator.lexeme,
                        expr.left.accept(this),
                        expr.right.accept(this)
                       );
    }

    @Override
    public Node visitGroupingExpr(Grouping expr) {
        return new Node("group_expr",
                        expr.expression.accept(this)
                       );
    }

    @Override
    public Node visitLiteralExpr(Literal expr) {
        if (expr.value == null) return new Node("nil");
        return new Node(expr.value.toString());
    }

    @Override
    public Node visitUnaryExpr(Unary expr) {
        return new Node(expr.operator.lexeme,
                        expr.right.accept(this)
                       );
    }

    @Override
    public Node visitLogicalExpr(Logical expr) {
        return new Node(
                        expr.operator.lexeme,
                        expr.right.accept(this),
                        expr.left.accept(this)
                       );
    }

    @Override
    public Node visitCallExpr(Call expr) {
        Node tree = new Node("fun_call");
        Node callee_name = new Node("callee_name", expr.callee.accept(this));
        tree.addChild(callee_name);
        Node args = new Node("args");
        for (Expr arg: expr.arguments)
            args.addChild(arg.accept(this));
        tree.addChild(args);

        return tree;
    }

    @Override
    public Node visitVariableExpr(Variable expr) {
        return new Node("var_access " + expr.name.lexeme);
    }

    @Override
    public Node visitAnonymousFunExpr(AnonymousFun expr) {
        Node tree = new Node("anony_fun");
        Node args = new Node("args");
        for (Token arg: expr.params)
            args.addChild(new Node(arg.lexeme));
        tree.addChild(args);
        Node body = new Node("fun_body");
        for (Stmt bstmt: expr.body) {
            body.addChild(bstmt.accept(this));
        }
        tree.addChild(body);

        return tree;
    }

    @Override
    public Node visitGetExpr(Get expr) {
        Node tree =  new Node("get");
        Node object_node = new Node("object_name", expr.object.accept(this));
        tree.addChild(object_node);
        tree.addChild(new Node("attribute_name " + expr.name.lexeme));

        return tree;
    }

    @Override
    public Node visitSetExpr(Set expr) {
        Node tree =  new Node("set");
        Node object_node = new Node("object_name", expr.object.accept(this));
        tree.addChild(object_node);
        tree.addChild(new Node("attribute_name " + expr.name.lexeme));
        tree.addChild(new Node("value", expr.value.accept(this)));

        return tree;
    }

}
