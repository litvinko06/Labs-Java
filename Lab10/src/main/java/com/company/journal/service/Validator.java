package com.company.journal.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Перевірка правильності введених даних.
 * Усі методи повертають результат і нічого не виводять, тому легко тестуються.
 */
public final class Validator {

    /** Ім'я або прізвище: з великої літери, українські або латинські літери, апостроф;
     *  подвійне прізвище через дефіс (Петренко-Іваненко). */
    private static final String NAME_PART = "[A-ZА-ЯІЇЄҐ][a-zа-яіїєґ'’]+";
    private static final String NAME_REGEX = NAME_PART + "(-" + NAME_PART + ")?";

    /** Вулиця: літери, цифри, пробіл, крапка, дефіс, апостроф; від 2 до 50 символів. */
    private static final String STREET_REGEX = "[A-Za-zА-Яа-яІіЇїЄєҐґ0-9'’ .\\-]{2,50}";

    /** Будинок: 1–4 цифри, необов'язкова літера та корпус через дріб: 12, 12А, 12/3. */
    private static final String HOUSE_REGEX = "\\d{1,4}[A-Za-zА-Яа-яІіЇїЄєҐґ]?(/\\d{1,3})?";

    /** Квартира: 1–4 цифри. */
    private static final String APARTMENT_REGEX = "[1-9]\\d{0,3}";

    /** Телефон після видалення пробілів, дефісів і дужок: +380XXXXXXXXX або 0XXXXXXXXX. */
    private static final String PHONE_REGEX = "(\\+380|0)\\d{9}";

    public static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final int MIN_BIRTH_YEAR = 1900;

    private Validator() {
    }

    public static boolean isValidName(String s) {
        return s != null && s.length() <= 40 && s.matches(NAME_REGEX);
    }

    public static boolean isValidStreet(String s) {
        return s != null && s.trim().matches(STREET_REGEX) && containsLetter(s);
    }

    public static boolean isValidHouse(String s) {
        return s != null && s.matches(HOUSE_REGEX);
    }

    /** Порожній рядок допустимий: приватний будинок без квартири. */
    public static boolean isValidApartment(String s) {
        return s != null && (s.isEmpty() || s.matches(APARTMENT_REGEX));
    }

    public static boolean isValidPhone(String s) {
        return s != null && cleanPhone(s).matches(PHONE_REGEX);
    }

    /** Зводить телефон до єдиного вигляду +380XXXXXXXXX. */
    public static String normalizePhone(String s) {
        String digits = cleanPhone(s);
        return digits.startsWith("+380") ? digits : "+38" + digits;
    }

    /**
     * Дата народження у форматі дд.мм.рррр: реальна дата (31.02 не пройде),
     * не раніше 1900 року і не в майбутньому відносно today.
     */
    public static boolean isValidBirthDate(String s, LocalDate today) {
        LocalDate date = parseDate(s);
        return date != null && date.getYear() >= MIN_BIRTH_YEAR && !date.isAfter(today);
    }

    /** Повертає дату або null, якщо рядок не є правильною датою. */
    public static LocalDate parseDate(String s) {
        if (s == null) {
            return null;
        }
        try {
            return LocalDate.parse(s, DATE_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static String cleanPhone(String s) {
        return s.replaceAll("[\\s()\\-]", "");
    }

    private static boolean containsLetter(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (Character.isLetter(s.charAt(i))) {
                return true;
            }
        }
        return false;
    }
}
