package com.company.reflection;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Тести запускаються з --add-opens java.base/java.lang=ALL-UNNAMED (див. pom.xml). */
public class StringModifierTest {

    @Test
    public void testChangeNonLiteralString() {
        String s = new String("abc");            // окремий об'єкт, не з пулу літералів
        String before = s;
        StringModifier.setValue(s, "новий текст");
        assertEquals("новий текст", s);
        assertSame(before, s);                   // той самий об'єкт
        assertEquals(11, s.length());            // довжина теж змінилася
    }

    @Test
    public void testLatinAndCyrillicBothWays() {
        String s = new String("латиниця? ні");
        StringModifier.setValue(s, "latin1 only");
        assertEquals("latin1 only", s);
        StringModifier.setValue(s, "знову кирилиця");
        assertEquals("знову кирилиця", s);
    }

    @Test
    public void testHashCodeRecalculated() {
        String s = new String("old");
        int oldHash = s.hashCode();              // хеш закешовано
        StringModifier.setValue(s, "new value");
        assertEquals("new value".hashCode(), s.hashCode());
        assertEquals(oldHash, "old".hashCode());
    }

    @Test
    public void testReplacementNotShared() {
        String target = new String("aaa");
        String source = new String("bbb");
        StringModifier.setValue(target, source);
        StringModifier.setValue(source, "ccc");  // зміна джерела не зачіпає цільовий рядок
        assertEquals("bbb", target);
    }

    @Test
    public void testNullArguments() {
        assertThrows(IllegalArgumentException.class, () -> StringModifier.setValue(null, "x"));
        assertThrows(IllegalArgumentException.class, () -> StringModifier.setValue(new String("x"), null));
    }
}
