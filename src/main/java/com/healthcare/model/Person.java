
package com.healthcare.model;

public abstract class Person {

    protected int id;
    protected String name;
    protected int age;
    protected String phone;
    protected String email;

    public Person(int id, String name, int age,
                  String phone, String email) {

        this.id = id;
        this.name = name;
        this.age = age;
        this.phone = phone;
        this.email = email;
    }

    public abstract String getRole();

    public abstract String displayDashboard();

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String toString() {
        return id + " - " + name + " (" + getRole() + ")";
    }
}

