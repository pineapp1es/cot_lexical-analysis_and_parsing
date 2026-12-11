package toc.assignment2.cot;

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

class AstPrinter implements Expr.Visitor<String>, Stmt.Visitor<String> {

    private String indentSpace = "";
    private String oneIndent = "  ";

    String print(Expr expr) {
        return expr.accept(this);
    }

    String print(Stmt stmt) {
        return stmt.accept(this);
    }

    String parenthesize(String name, Expr ...exprs) {
        StringBuilder builder = new StringBuilder();

        builder.append("(").append(name);
        for (Expr expr: exprs) {
            builder.append(" ");
            if (expr == null) builder.append("null");
            else builder.append(expr.accept(this));
        }
        builder.append(")");

        return builder.toString();
    }

    String parenthesize(String name, Stmt ...stmts) {
        StringBuilder builder = new StringBuilder();

        builder.append("(").append(name);
        for (Stmt stmt: stmts) {
            builder.append(" ");
            if (stmt == null) builder.append("null");
            else builder.append(stmt.accept(this));
        }
        builder.append(")");

        return builder.toString();
    }

    @Override
    public String visitBinaryExpr(Binary expr) {
        return parenthesize(expr.operator.lexeme, expr.left, expr.right);
    }

    @Override
    public String visitGroupingExpr(Grouping expr) {
        return parenthesize("group", expr.expression);
    }

    @Override
    public String visitLiteralExpr(Literal expr) {
        if (expr.value == null) return "nil";
        return expr.value.toString();
    }

    @Override
    public String visitUnaryExpr(Unary expr) {
        return parenthesize(expr.operator.lexeme, expr.right);
    }
    // public static void main(String[] args) {
    //     Expr expression = new Expr.Binary
    //         (
    //          new Expr.Unary(
    //                         new Token(TokenType.MINUS, "-", null, 1),
    //                         new Expr.Literal(123)
    //                        ),
    //          new Token(TokenType.STAR, "*", null, 1),
    //          new Expr.Grouping(new Expr.Literal(45.67))
    //         );

    //     System.out.println(new AstPrinter().print(expression));
    // }

    @Override
    public String visitVariableExpr(Variable expr) {
        return expr.name.lexeme;
    }

    @Override
    public String visitAssignExpr(Assign expr) {
        return parenthesize("= " + expr.name.lexeme, expr.value);
    }

    @Override
    public String visitLogicalExpr(Logical expr) {
        return parenthesize(expr.operator.lexeme, expr.left, expr.right);
    }

    @Override
    public String visitCallExpr(Call expr) {
        String ret = "(call_fun " + expr.callee.accept(this) + " (args";
        for (Expr arg: expr.arguments) {
            ret += " " + arg.accept(this) ;
        }
        ret += "))";
        return ret;
    }

    @Override
    public String visitAnonymousFunExpr(AnonymousFun expr) {
        String prevIndentSpace = indentSpace;
        indentSpace += oneIndent;
        String ret = 
            "(anony_fun (params";
        for (Token param: expr.params) {
            ret += " " + param.lexeme;
        }
        ret += ") " + new Stmt.Block(expr.body).accept(this);
        indentSpace = prevIndentSpace;
        ret += "\n" + indentSpace + ")";

        return ret;
    }

    @Override
    public String visitGetExpr(Get expr) {
        return parenthesize("get " + expr.name.lexeme, expr.object);
    }

    @Override
    public String visitSetExpr(Set expr) {
        return parenthesize("set " + parenthesize(expr.name.lexeme, expr.object), expr.value);
    }


    @Override
    public String visitExpressionStmt(Expression stmt) {
        return stmt.expression.accept(this);
    }

    @Override
    public String visitPrintStmt(Print stmt) {
        return parenthesize("print", stmt.expression);
    }

    @Override
    public String visitVarStmt(Var stmt) {
        return parenthesize("var " + stmt.name.lexeme, stmt.initializer);
    }

    @Override
    public String visitBlockStmt(Block stmt) {
        StringBuilder builder = new StringBuilder();
        builder.append("(block_stmt ");
        String prevIndentSpace = indentSpace;
        indentSpace += oneIndent;
        for (Stmt statem: stmt.statements) {
            builder.append("\n" + indentSpace + statem.accept(this));
        }
        indentSpace = prevIndentSpace;
        builder.append("\n" + indentSpace + ")");

        return builder.toString();
    }

    @Override
    public String visitIfStmt(If stmt) {
        String prevIndentSpace = indentSpace;
        indentSpace += oneIndent;
        String ret = 
            "(if " + parenthesize("cond", stmt.condition) + "\n" +
            indentSpace + parenthesize("then", stmt.thenBranch) + "\n" +
            indentSpace + parenthesize("else", stmt.elseBranch) + "\n";
        indentSpace = prevIndentSpace;
        ret += indentSpace + ")";

        return ret;
    }

    @Override
    public String visitWhileStmt(While stmt) {
        String prevIndentSpace = indentSpace;
        indentSpace += oneIndent;
        String ret =
            "(while " + parenthesize("cond", stmt.condition) + "\n" +
            indentSpace + stmt.body.accept(this);
        indentSpace = prevIndentSpace;
        ret += "\n" + indentSpace + ")";

        return ret;
    }

    @Override
    public String visitBreakStmt(Break stmt) {
        return "(break)";
    }

    @Override
    public String visitFunctionStmt(Function stmt) {
        String prevIndentSpace = indentSpace;
        indentSpace += oneIndent;

        String ret =
            "(def_fun " + stmt.name.lexeme + "( ";

        for (Token param: stmt.params) {
            ret += param.lexeme + " ";
        }
        ret += ") " + new Stmt.Block(stmt.body).accept(this);

        indentSpace = prevIndentSpace;
        ret += "\n" + indentSpace + ")";

        return ret;
    }

    @Override
    public String visitReturnStmt(Return stmt) {
        return parenthesize(stmt.keyword.lexeme, stmt.value);
    }

    @Override
    public String visitClassStmt(Class stmt) {
        String prevIndentSpace = indentSpace;
        indentSpace += oneIndent;

        String ret =
            "(class " + stmt.name.lexeme ;
        for (Stmt method: stmt.methods) {
            ret += "\n" + indentSpace + method.accept(this);
        }

        indentSpace = prevIndentSpace;
        ret += "\n" + indentSpace + ")";
        return ret;
    }
}
