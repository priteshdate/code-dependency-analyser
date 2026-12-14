
package com.cda;

import java.util.HashSet;
import java.util.Set;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.nio.file.Path;
import java.io.IOException;

import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;

public class Main {

    public static void main(String[] args) throws IOException {

        ArrayList<JavaClass> classes = new ArrayList<>();
        HashMap<String, List<String>> dependencies = new HashMap<>();
        Set<String> classNames = new HashSet<>();
        List<ClassOrInterfaceDeclaration> allDeclarations = new ArrayList<>();

        System.out.println("Code Dependency Analyzer Started");

        ProjectScanner ps = new ProjectScanner();
        Path root = Path.of("Sample_Project");
        List<Path> javaFiles = ps.findJavaFiles(root);

        JavaSourceParser jsp = new JavaSourceParser();

        for (Path file : javaFiles) {

            List<ClassOrInterfaceDeclaration> declarations =
                    jsp.extractClasses(file);

            allDeclarations.addAll(declarations);

            for (ClassOrInterfaceDeclaration declaration : declarations) {

                String className = declaration.getNameAsString();

                classNames.add(className);

                JavaClass obj = new JavaClass(className);
                classes.add(obj);
            }
        }

        for (ClassOrInterfaceDeclaration declaration : allDeclarations) {

            String className = declaration.getNameAsString();

            List<FieldDeclaration> fieldDeclarations =
                    jsp.extractFields(declaration);

            List<String> dependenciesList = new ArrayList<>();

            for (FieldDeclaration fieldDeclaration : fieldDeclarations) {

                String dependencyType =
                        fieldDeclaration.getElementType().toString();

                if (classNames.contains(dependencyType)) {
                    dependenciesList.add(dependencyType);
                }
            }

            dependencies.put(className, dependenciesList);
        }

        System.out.println("\nDependency Mapping:");
        System.out.println(dependencies);

        System.out.println("\nTotal classes: " + classes.size());
        System.out.println("Total project class names: " + classNames.size());
    }
}
