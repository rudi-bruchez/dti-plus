package com.babaluga.dtiplus.reference;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class NomenclatureRepository {
    private final Set<String> codes;
    private final boolean placeholder;

    public NomenclatureRepository() {
        this(loadCodes());
    }

    private NomenclatureRepository(Set<String> codes) {
        this.codes = Set.copyOf(codes);
        this.placeholder = codes.isEmpty();
    }

    public boolean contains(String code) {
        return codes.contains(code);
    }

    public boolean isPlaceholder() {
        return placeholder;
    }

    private static Set<String> loadCodes() {
        try (InputStream input = NomenclatureRepository.class.getResourceAsStream("/cn8/cn8-codes.txt")) {
            if (input == null) {
                return Set.of();
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
                return reader.lines()
                        .map(String::trim)
                        .filter(line -> !line.isEmpty())
                        .filter(line -> !line.startsWith("#"))
                        .collect(Collectors.toCollection(HashSet::new));
            }
        } catch (IOException e) {
            return Set.of();
        }
    }
}
