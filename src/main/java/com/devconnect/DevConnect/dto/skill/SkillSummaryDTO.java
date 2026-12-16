package com.devconnect.DevConnect.dto.skill;


/** Bounded view of a Skill: no back-references to developers/projects. */
public class SkillSummaryDTO {

    private Long id;

    private String name;

    private String category;

    public SkillSummaryDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

}
