package com.company.translator.model;


public final class DictionaryData {

    static final String[][] WORDS = {
            {"hello", "привіт"}, {"world", "світ"}, {"good", "добрий"}, {"morning", "ранок"},
            {"i", "я"}, {"you", "ти"}, {"we", "ми"}, {"they", "вони"}, {"he", "він"}, {"she", "вона"},
            {"my", "мій"}, {"your", "твій"}, {"friend", "друг"}, {"teacher", "викладач"},
            {"student", "студент"}, {"university", "університет"}, {"book", "книга"},
            {"cat", "кіт"}, {"dog", "пес"}, {"city", "місто"}, {"home", "дім"},
            {"study", "вивчаю"}, {"read", "читаю"}, {"write", "пишу"}, {"love", "люблю"},
            {"like", "подобається"}, {"go", "йду"}, {"is", "є"}, {"and", "і"}, {"in", "у"},
            {"at", "в"}, {"to", "до"}, {"this", "цей"}, {"very", "дуже"}, {"big", "великий"},
            {"small", "маленький"}, {"new", "новий"}, {"today", "сьогодні"}, {"thank", "дякую"},
            {"programming", "програмування"}
    };

    private DictionaryData() {
    }

    /** Наповнює словник перекладача підготовленими парами. */
    public static void fill(Translator translator) {
        for (String[] pair : WORDS) {
            translator.addWord(pair[0], pair[1]);
        }
    }
}
