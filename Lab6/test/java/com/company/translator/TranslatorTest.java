package com.company.translator;

import com.company.translator.model.DictionaryData;
import com.company.translator.model.TranslationResult;
import com.company.translator.model.Translator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TranslatorTest {

    private Translator translator;

    @BeforeEach
    public void setUp() {
        translator = new Translator();
        DictionaryData.fill(translator);
    }

    @Test
    public void testSimplePhrase() {
        TranslationResult r = translator.translate("hello world");
        assertEquals("Привіт світ", r.getText());
        assertTrue(r.isComplete());
    }

    @Test
    public void testPunctuationAndCaseKept() {
        assertEquals("Привіт, світ!", translator.translate("Hello, world!").getText());
        assertEquals("ПРИВІТ", translator.translate("HELLO").getText());
        assertEquals("Я люблю програмування.", translator.translate("I love programming.").getText());
    }

    @Test
    public void testUnknownWordsKept() {
        TranslationResult r = translator.translate("I study Java and Kotlin, Java is cool");
        assertEquals("Я вивчаю Java і Kotlin, Java є cool", r.getText());
        assertEquals(List.of("java", "kotlin", "cool"), r.getUnknownWords());   // кожне слово один раз
        assertFalse(r.isComplete());
    }

    @Test
    public void testArticlesSkipped() {
        assertEquals("Кіт є дуже великий", translator.translate("The cat is very big").getText());
        assertEquals("Я читаю книга.", translator.translate("I read a book.").getText());
    }

    @Test
    public void testAddAndReplaceWord() {
        assertNull(translator.addWord("Coffee", "кава"));
        assertEquals("кава", translator.getTranslation("coffee"));    // ключі зберігаються в нижньому регістрі
        assertEquals("кава", translator.addWord("coffee", "кавуся"));  // повертається старий переклад
        assertEquals("кавуся", translator.getTranslation("COFFEE"));
        int size = translator.size();
        translator.addWord("tea", "чай");
        assertEquals(size + 1, translator.size());
    }

    @Test
    public void testMultiWordTranslationAndApostrophe() {
        translator.addWord("goodbye", "до побачення");
        translator.addWord("don't", "не");
        assertEquals("До побачення, друг", translator.translate("Goodbye, friend").getText());
        assertEquals("Я не люблю пес", translator.translate("I don't love dog").getText());
    }

    @Test
    public void testInvalidPairs() {
        assertThrows(IllegalArgumentException.class, () -> translator.addWord("кіт", "кіт"));
        assertThrows(IllegalArgumentException.class, () -> translator.addWord("cat1", "кіт"));
        assertThrows(IllegalArgumentException.class, () -> translator.addWord("cat", "cat"));
        assertThrows(IllegalArgumentException.class, () -> translator.addWord("cat", ""));
        assertThrows(IllegalArgumentException.class, () -> translator.addWord(null, "кіт"));
    }

    @Test
    public void testEmptyAndNonWordInput() {
        assertEquals("", translator.translate("").getText());
        assertEquals("2026!", translator.translate("2026!").getText());
        assertThrows(IllegalArgumentException.class, () -> translator.translate(null));
    }

    @Test
    public void testDictionaryCopyIsSortedAndReadOnly() {
        var dict = translator.getDictionary();
        assertEquals(translator.size(), dict.size());
        assertEquals("and", dict.keySet().iterator().next());
        assertThrows(UnsupportedOperationException.class, () -> dict.put("x", "y"));
    }
}
