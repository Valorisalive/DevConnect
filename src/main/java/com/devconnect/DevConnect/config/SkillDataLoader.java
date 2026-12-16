package com.devconnect.DevConnect.config;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds a few reference skills on first start so developers/projects can be linked
 * to skills by ID. Only runs when the skills table is empty.
 * (Skills have no controller in this lab.)
 */
@Component
public class SkillDataLoader implements CommandLineRunner {

    private final SkillRepository skillRepository;

    public SkillDataLoader(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    public void run(String... args) {
        if (skillRepository.count() > 0) {
            return;
        }
        skillRepository.saveAll(List.of(
                new Skill("Java", "Language"),
                new Skill("Python", "Language"),
                new Skill("JavaScript", "Language"),
                new Skill("Spring Boot", "Framework"),
                new Skill("React", "Framework"),
                new Skill("PostgreSQL", "Database"),
                new Skill("Docker", "DevOps"),
                new Skill("AWS", "Cloud")
        ));
    }
}
