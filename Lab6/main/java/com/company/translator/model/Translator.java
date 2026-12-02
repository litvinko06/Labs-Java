package com.company.translator.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class Translator {

    private static final String ENGLISH_WORD = "[A-Za-z]+(?:['’-][A-Za-z]+)*";
    private static final Pattern WORD = Pattern.compile(ENGLISH_WORD);

    private static final String UKRAINIAN_TEXT = "[А-ЩЬЮЯЄІЇҐа-щьюяєіїґ'’-]+( [А-ЩЬЮЯЄІЇҐа-щьюяєіїґ'’-]+)*";

    private static final Set<String> ARTICLES = Set.of("a", "an", "the");

    private final Map<String, String> dictionary = new HashMap<>();

    public String addWord(String english, String ukrainian) {
        if (!isValidEnglishWord(english)) {
            throw new IllegalArgumentException("Неправильне англійське слово: " + english);
        }
        if (!isValidTranslation(ukrainian)) {
            throw new IllegalArgumentException("Неправильний український переклад: " + ukrainian);
        }
        return dictionary.put(english.trim().toLowerCase(), ukrainian.trim().toLowerCase());
    }

    public TranslationResult translate(String phrase) {
        if (phrase == null) {
            throw new IllegalArgumentException("Фраза не може бути null");
        }
        StringBuilder result = new StringBuilder();
        List<String> unknown = new ArrayList<>();
        Matcher m = WORD.matcher(phrase);
        int last = 0;
        while (m.find()) {
            result.append(phrase, last, m.start());
            String word = m.group();
            String key = word.toLowerCase();
            if (ARTICLES.contains(key)) {

            } else if (dictionary.containsKey(key)) {
                result.append(matchCase(word, dictionary.get(key)));
            } else {
                result.append(word);
                if (!unknown.contains(key)) {
                    unknown.add(key);
                }
            }
            last = m.end();
        }
        result.append(phrase.substring(last));
        return new TranslationResult(tidy(result.toString()), unknown);
    }

    public String getTranslation(String english) {
        return english == null ? null : dictionary.get(english.trim().toLowerCase());
    }

    public boolean contains(String english) {
        return getTranslation(english) != null;
    }

    public int size() {
        return dictionary.size();
    }

    public Map<String, String> getDictionary() {
        return Collections.unmodifiableMap(new TreeMap<>(dictionary));
    }

    public static boolean isValidEnglishWord(String s) {
        return s != null && s.trim().matches(ENGLISH_WORD);
    }

    public static boolean isValidTranslation(String s) {
        return s != null && s.trim().matches(UKRAINIAN_TEXT);
    }

    static String matchCase(String original, String translation) {
        if (translation.isEmpty()) {
            return translation;
        }
        if (original.length() > 1 && original.equals(original.toUpperCase())) {
            return translation.toUpperCase();
        }
        if (Character.isUpperCase(original.charAt(0))) {
            return Character.toUpperCase(translation.charAt(0)) + translation.substring(1);
        }
        return translation;
    }

    private static String tidy(String text) {
        String s = text.replaceAll(" {2,}", " ").replaceAll(" +([,.!?;:])", "$1").trim();
        if (!s.isEmpty() && Character.isLowerCase(s.charAt(0)) && Character.isLetter(s.charAt(0))) {
            s = Character.toUpperCase(s.charAt(0)) + s.substring(1);
        }
        return s;
    }
}
