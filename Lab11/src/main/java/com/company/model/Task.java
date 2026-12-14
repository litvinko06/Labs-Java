package com.company.model;

/** Завдання. employeeName підтягує JOIN з таблицею employee. */
public record Task(int id, String description, int employeeId, String employeeName) {
}
