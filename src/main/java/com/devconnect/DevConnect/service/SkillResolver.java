package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Turns skill names from a request into Skill entities, reusing existing rows (case-insensitive). */
@Component
public class SkillResolver {

    private static final String DEFAULT_CATEGORY = "General";

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<Skill> resolve(List<String> names) {
        if (names == null) {
            return List.of();
        }

        Map<String, String> unique = new LinkedHashMap<>();
        names.forEach(n -> unique.putIfAbsent(n.trim().toLowerCase(Locale.ROOT), n.trim()));

        return unique.values().stream()
                .map(name -> skillRepository.findFirstByNameIgnoreCaseOrderById(name)
                        .orElseGet(() -> skillRepository.save(new Skill(name, DEFAULT_CATEGORY))))
                .toList();
    }
}
