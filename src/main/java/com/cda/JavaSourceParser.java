package com.cda;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.ast.body.MethodDeclaration;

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
    public List<ClassOrInterfaceType> extractInheritance(ClassOrInterfaceDeclaration declaration) {
        return declaration.getExtendedTypes();
    }
    public List<ClassOrInterfaceType> extractImplementedTypes(ClassOrInterfaceDeclaration declaration){
        return declaration.getImplementedTypes();
    }
    public List<MethodDeclaration> extractMethods(ClassOrInterfaceDeclaration declaration) {
        return declaration.findAll(MethodDeclaration.class);
    }


}
