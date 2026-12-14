package com.company.journal.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Сутність «Запис в журналі куратора».
 * Модель не містить текстів інтерфейсу: як показувати запис різними мовами,
 * вирішує представлення (JournalView) за допомогою ResourceBundle.
 */
public final class JournalEntry {

    private final String lastName;
    private final String firstName;
    private final LocalDate birthDate;
    private final String phone;
    private final Address address;

    public JournalEntry(String lastName, String firstName, LocalDate birthDate, String phone, Address address) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.birthDate = birthDate;
        this.phone = phone;
        this.address = address;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getPhone() {
        return phone;
    }

    public Address getAddress() {
        return address;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof JournalEntry)) {
            return false;
        }
        JournalEntry other = (JournalEntry) o;
        return Objects.equals(lastName, other.lastName)
                && Objects.equals(firstName, other.firstName)
                && Objects.equals(birthDate, other.birthDate)
                && Objects.equals(phone, other.phone)
                && Objects.equals(address, other.address);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lastName, firstName, birthDate, phone, address);
    }

    /** Технічний вигляд для журналу подій (не для користувача). */
    @Override
    public String toString() {
        return lastName + " " + firstName + ", " + birthDate + ", " + phone;
    }
}
