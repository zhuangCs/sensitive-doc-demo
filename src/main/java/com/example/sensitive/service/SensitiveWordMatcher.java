package com.example.sensitive.service;

import com.example.sensitive.model.MatchResult;
import org.ahocorasick.trie.Emit;
import org.ahocorasick.trie.Trie;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
public class SensitiveWordMatcher {

    private Trie trie;

    @PostConstruct
    public void init() throws Exception {
        List<String> words = Files.readAllLines(Paths.get("src/main/resources/sensitive_words.txt"));
        Trie.TrieBuilder builder = Trie.builder().ignoreCase();
        for (String w : words) {
            builder.addKeyword(w);
        }
        trie = builder.build();
    }

    public List<MatchResult> findSensitiveWords(String text) {
        List<MatchResult> matches = new ArrayList<>();
        Collection<Emit> emits = trie.parseText(text);
        for (Emit e : emits) {
            matches.add(new MatchResult(e.getKeyword(), e.getStart(), e.getEnd()));
        }
        return matches;
    }
}
