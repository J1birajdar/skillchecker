package com.skillchecker.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "coding_problems")
public class CodingProblem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recruiter_id")
    private Recruiter recruiter;

    @Column(name = "title", nullable = false, length = 180)
    private String title;

    @Column(name = "language", nullable = false, length = 40)
    private String language;

    @Column(name = "difficulty", nullable = false, length = 32)
    private String difficulty;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "starter_code", nullable = false, columnDefinition = "LONGTEXT")
    private String starterCode;

    @Column(name = "setup_sql", columnDefinition = "LONGTEXT")
    private String setupSql;

    @Column(name = "is_system_default", nullable = false)
    private boolean systemDefault;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "problem", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC, id ASC")
    private List<ProblemTestCase> testCases = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public void addTestCase(ProblemTestCase tc) {
        tc.setProblem(this);
        this.testCases.add(tc);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Recruiter getRecruiter() { return recruiter; }
    public void setRecruiter(Recruiter recruiter) { this.recruiter = recruiter; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStarterCode() { return starterCode; }
    public void setStarterCode(String starterCode) { this.starterCode = starterCode; }

    public String getSetupSql() { return setupSql; }
    public void setSetupSql(String setupSql) { this.setupSql = setupSql; }

    public boolean isSystemDefault() { return systemDefault; }
    public void setSystemDefault(boolean systemDefault) { this.systemDefault = systemDefault; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public List<ProblemTestCase> getTestCases() { return testCases; }
    public void setTestCases(List<ProblemTestCase> testCases) { this.testCases = testCases; }
}
