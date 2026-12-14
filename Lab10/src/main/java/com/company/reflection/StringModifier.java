package com.company.reflection;

import java.lang.reflect.Field;

/**
 * Завдання 10.1. Зміна значення об'єкта String через рефлексію.
 *
 * Рядки в Java незмінні: текст зберігається в закритому final-полі value.
 * Рефлексія дозволяє обійти це обмеження і записати в поле інший масив.
 *
 * До Java 8 включно поле мало тип char[]. Починаючи з Java 9 («компактні рядки»)
 * це byte[], а поруч є поле coder: 0 — LATIN1 (1 байт на символ), 1 — UTF16
 * (2 байти). Тому клас підтримує обидва варіанти: копіює в цільовий рядок
 * внутрішній масив (і coder) рядка-зразка з новим текстом.
 *
 * На Java 17+ модуль java.base закритий для рефлексії, і запускати програму треба
 * з параметром JVM: --add-opens java.base/java.lang=ALL-UNNAMED
 */
public final class StringModifier {

    private StringModifier() {
    }

    /**
     * Записує в рядок target текст newValue.
     *
     * @throws IllegalStateException якщо JVM не дозволила доступ до закритих полів
     */
    public static void setValue(String target, String newValue) {
        if (target == null || newValue == null) {
            throw new IllegalArgumentException("Рядки не можуть бути null");
        }
        try {
            Field valueField = String.class.getDeclaredField("value");
            valueField.setAccessible(true);                       // доступ до private-поля
            if (valueField.getType() == char[].class) {           // Java 8 і старіші
                valueField.set(target, newValue.toCharArray());
            } else {                                              // Java 9+: byte[] value + byte coder
                Field coderField = String.class.getDeclaredField("coder");
                coderField.setAccessible(true);
                byte[] bytes = ((byte[]) valueField.get(newValue)).clone();
                valueField.set(target, bytes);
                coderField.setByte(target, coderField.getByte(newValue));
            }
            resetHash(target);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new IllegalStateException("Не вдалося змінити рядок: " + e.getMessage(), e);
        } catch (RuntimeException e) {
            // InaccessibleObjectException (Java 9+) — модуль java.base не відкрито для рефлексії
            if (e.getClass().getSimpleName().equals("InaccessibleObjectException")) {
                throw new IllegalStateException("Доступ до полів String заборонено. Запустіть JVM з параметром "
                        + "--add-opens java.base/java.lang=ALL-UNNAMED", e);
            }
            throw e;
        }
    }

    /** Повертає назву і тип внутрішнього поля, де String зберігає текст (для виведення). */
    public static String describeValueField() {
        try {
            Field f = String.class.getDeclaredField("value");
            return f.getType().getSimpleName() + " " + f.getName();
        } catch (NoSuchFieldException e) {
            return "невідомо";
        }
    }

    /** String кешує hashCode; після зміни тексту кеш треба скинути, інакше хеш буде старий. */
    private static void resetHash(String target) throws IllegalAccessException {
        try {
            Field hash = String.class.getDeclaredField("hash");
            hash.setAccessible(true);
            hash.setInt(target, 0);
        } catch (NoSuchFieldException ignored) {
            // поля немає — нічого скидати
        }
        try {
            Field hashIsZero = String.class.getDeclaredField("hashIsZero"); // з'явилося в Java 13
            hashIsZero.setAccessible(true);
            hashIsZero.setBoolean(target, false);
        } catch (NoSuchFieldException ignored) {
            // старіша версія Java
        }
    }
}
