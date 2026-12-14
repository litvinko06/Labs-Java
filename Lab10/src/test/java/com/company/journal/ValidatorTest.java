package com.company.journal;

import com.company.journal.service.Validator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ValidatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 28);

    @Test
    public void testValidNames() {
        assertTrue(Validator.isValidName("Петренко"));
        assertTrue(Validator.isValidName("Ольга"));
        assertTrue(Validator.isValidName("Мар'яна"));
        assertTrue(Validator.isValidName("Петренко-Іваненко"));
        assertTrue(Validator.isValidName("Smith"));
    }

    @Test
    public void testInvalidNames() {
        assertFalse(Validator.isValidName(""));
        assertFalse(Validator.isValidName("петренко"));   // з малої літери
        assertFalse(Validator.isValidName("Петр3нко"));   // цифра
        assertFalse(Validator.isValidName("П"));          // одна літера
        assertFalse(Validator.isValidName("Петренко-"));
        assertFalse(Validator.isValidName(null));
    }

    @Test
    public void testBirthDate() {
        assertTrue(Validator.isValidBirthDate("15.03.2005", TODAY));
        assertTrue(Validator.isValidBirthDate("29.02.2004", TODAY));   // високосний рік
        assertFalse(Validator.isValidBirthDate("29.02.2005", TODAY));  // невисокосний
        assertFalse(Validator.isValidBirthDate("31.04.2005", TODAY));  // у квітні 30 днів
        assertFalse(Validator.isValidBirthDate("2005-03-15", TODAY));  // інший формат
        assertFalse(Validator.isValidBirthDate("15.3.2005", TODAY));
        assertFalse(Validator.isValidBirthDate("01.01.2030", TODAY));  // у майбутньому
        assertFalse(Validator.isValidBirthDate("01.01.1899", TODAY));
        assertNull(Validator.parseDate("abc"));
    }

    @Test
    public void testPhone() {
        assertTrue(Validator.isValidPhone("+380501234567"));
        assertTrue(Validator.isValidPhone("0501234567"));
        assertTrue(Validator.isValidPhone("050 123-45-67"));
        assertTrue(Validator.isValidPhone("(050) 123 45 67"));
        assertFalse(Validator.isValidPhone("12345"));
        assertFalse(Validator.isValidPhone("+38050123456"));   // не вистачає цифри
        assertFalse(Validator.isValidPhone("05012345678"));    // зайва цифра
        assertFalse(Validator.isValidPhone("050abc4567"));
        assertEquals("+380501234567", Validator.normalizePhone("050 123-45-67"));
        assertEquals("+380501234567", Validator.normalizePhone("+380501234567"));
    }

    @Test
    public void testAddress() {
        assertTrue(Validator.isValidStreet("Хрещатик"));
        assertTrue(Validator.isValidStreet("Січових Стрільців"));
        assertTrue(Validator.isValidStreet("30-річчя Перемоги"));
        assertFalse(Validator.isValidStreet("123"));            // немає літер
        assertFalse(Validator.isValidStreet("Х"));

        assertTrue(Validator.isValidHouse("12"));
        assertTrue(Validator.isValidHouse("12А"));
        assertTrue(Validator.isValidHouse("12/3"));
        assertFalse(Validator.isValidHouse("А12"));
        assertFalse(Validator.isValidHouse(""));

        assertTrue(Validator.isValidApartment("45"));
        assertTrue(Validator.isValidApartment(""));             // приватний будинок
        assertFalse(Validator.isValidApartment("0"));
        assertFalse(Validator.isValidApartment("4а"));
    }
}
