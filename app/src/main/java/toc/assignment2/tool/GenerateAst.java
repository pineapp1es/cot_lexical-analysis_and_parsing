package com.craftinginterpreters.tool;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;

public class GenerateAst {
    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.err.println("provide output directory as an argument");
            System.exit(64);
        }

        String outputDir = args[0];

        defineAst(
                  outputDir,
                  "Expr",
                  Arrays.asList(
                                "Assign: Token name, Expr value",
                                "Binary: Expr left, Token operator, Expr right",
                                "Grouping: Expr expression",
                                "Literal: Object value",
                                "Unary: Token operator, Expr right",
                                "Logical : Expr left, Token operator, Expr right",
                                "Call : Expr callee, Token paren, List<Expr> arguments",
                                "Variable: Token name",
                                "AnonymousFun: Token keyword, List<Token> params, List<Stmt> body",
                                "Get: Expr object, Token name",
                                "Set : Expr object, Token name, Expr value"
                               )
                 );

        defineAst(
                  outputDir,
                  "Stmt",
                  Arrays.asList(
                                "Expression: Expr expression",
                                "Print: Expr expression: Expr expression",
                                "Var: Token name, Expr initializer",
                                "Block: List<Stmt> statements",
                                "If: Expr condition, Stmt thenBranch, Stmt elseBranch",
                                "While: Expr condition, Stmt body",
                                "Break: Token keyword",
                                "Function: Token name, List<Token> params, List<Stmt> body",
                                "Return : Token keyword, Expr value",
                                "Class : Token name, List<Stmt.Function> methods"
                               )
                 );
    }

    private static void defineAst(
                                  String outputDir,
                                  String baseName,
                                  List<String> types
                                 ) throws IOException {
        String path = outputDir + "/" + baseName + ".java";
        PrintWriter writer = new PrintWriter(path, "UTF-8");

        writer.println("package toc.assignment2.cot;");
        writer.println();

        writer.println("import java.util.List;");
        writer.println();

        writer.println("abstract class " + baseName + " {");
        writer.println();

        defineVisitor(writer, baseName, types);
        writer.println();

        writer.println("    abstract <T> T accept(Visitor<T> visitor);");

        for (String type: types) {
            String[] typeSplit = type.split(":");
            String className = typeSplit[0].trim();
            String fields = typeSplit[1].trim();

            defineType(writer, baseName, className, fields);
        }

        writer.println("}");

        writer.close();
    }

    private static void defineType(
                                   PrintWriter writer,
                                   String baseName,
                                   String className,
                                   String fields
                                  ) throws IOException {

        String[] fieldsSplit = fields.split(", ");

        writer.println("    static class " + className + " extends " + baseName + " {");

        for (String field: fieldsSplit) {
            writer.println("        final " + field.trim() + ";");
        }
        writer.println();

        writer.println("        " + className + "(" + fields +") {");
        for (String field: fieldsSplit) {
            String fieldName = field.split(" ")[1];
            writer.println("            this." + fieldName + " = " + fieldName + ";");
        }
        writer.println("        }");

        writer.println();
        writer.println("        @Override");
        writer.println("        <T> T accept(Visitor<T> visitor) {");
        writer.println("            return visitor.visit" + className + baseName + "(this);");
        writer.println("        }");

        writer.println("    }");
        writer.println();
    }

    private static void defineVisitor(
                                      PrintWriter writer,
                                      String baseName,
                                      List<String> types
                                     ) {
        writer.println("    interface Visitor<T> {");

        for (String type: types) {
            String typeName = type.split(":")[0].trim();
            writer.println("        T visit" + typeName + baseName + "(" + typeName + " " + baseName.toLowerCase() + ");");
        }

        writer.println("    }");
    }
}
