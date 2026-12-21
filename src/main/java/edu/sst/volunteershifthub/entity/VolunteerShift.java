package edu.sst.volunteershifthub.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class VolunteerShift {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "text")
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    private String description;

    @ElementCollection
    @Column(nullable = false, columnDefinition = "text")
    private List<String> causeTags = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private OrganizerProfile owner;

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getCauseTags() {
        return causeTags;
    }

    public void setCauseTags(List<String> causeTags) {
        this.causeTags = new ArrayList<>(causeTags);
    }

    public OrganizerProfile getOwner() {
        return owner;
    }

    public void setOwner(OrganizerProfile owner) {
        this.owner = owner;
    }
}
