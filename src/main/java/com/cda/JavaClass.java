package com.cda;

public class JavaClass {
    private String classname;

    JavaClass(String name){

        classname=name;
    }
    void displayname(){

        System.out.println(classname);
    }
    public String getClassname(){
        return classname;
    }
    public void setClassname(String name) {

        classname = name;
    }
}
