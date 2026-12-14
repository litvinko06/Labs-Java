package com.company.model;

/**
 * Співробітник. Посада може бути null.
 * departmentName не зберігається в таблиці employee — його підтягує JOIN з таблицею department.
 */
public record Employee(int id, String lastName, String firstName, String position,
                       int departmentId, String departmentName) {

    public String fullName() {
        return lastName + " " + firstName;
    }
}
