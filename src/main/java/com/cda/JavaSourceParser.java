package com.cda;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import com.github.javaparser.ast.body.FieldDeclaration;

public class JavaSourceParser {

    public List<ClassOrInterfaceDeclaration> extractClasses(Path file) throws IOException {

        CompilationUnit cu = StaticJavaParser.parse(file);

        return cu.findAll(ClassOrInterfaceDeclaration.class);
    }
    public List<FieldDeclaration> extractFields(ClassOrInterfaceDeclaration declaration){
        return declaration.findAll(FieldDeclaration.class);
    }

}
