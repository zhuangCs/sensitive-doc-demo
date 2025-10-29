package com.example.sensitive.service;

import org.apache.tika.Tika;
import org.springframework.stereotype.Service;

import java.io.File;

@Service
public class TextExtractor {

    public String extractText(File file) throws Exception {
        Tika tika = new Tika();
        return tika.parseToString(file);
    }
}

