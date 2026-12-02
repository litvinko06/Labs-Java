package com.company.translator;

import com.company.translator.controller.TranslatorController;
import com.company.translator.model.DictionaryData;
import com.company.translator.model.Translator;
import com.company.translator.view.TranslatorView;

import java.util.Scanner;

public class TranslatorMain {

    public static void main(String[] args) {
        Translator translator = new Translator();
        DictionaryData.fill(translator);
        new TranslatorController(translator, new TranslatorView(), new Scanner(System.in, "UTF-8")).run();
    }
}
