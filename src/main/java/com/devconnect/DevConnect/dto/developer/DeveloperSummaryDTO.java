package com.devconnect.DevConnect.dto.developer;


/** Bounded view of a Developer, used when a Project refers to its owner. */
public class DeveloperSummaryDTO {

    private Long id;

    private String name;

    public DeveloperSummaryDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

}
