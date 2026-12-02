package com.company.translator.model;

import java.util.Collections;
import java.util.List;


public final class TranslationResult {

    private final String text;
    private final List<String> unknownWords;

    public TranslationResult(String text, List<String> unknownWords) {
        this.text = text;
        this.unknownWords = Collections.unmodifiableList(unknownWords);
    }

    public String getText() {
        return text;
    }

    public List<String> getUnknownWords() {
        return unknownWords;
    }

    public boolean isComplete() {
        return unknownWords.isEmpty();
    }
}
