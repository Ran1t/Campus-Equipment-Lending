package edu.sst.campusequipmentlending.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "lending_desk_profiles")
public class LendingDeskProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String contactEmail;

    @Column(nullable = false)
    private String equipmentSummary;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "lending_desk_supported_categories", joinColumns = @JoinColumn(name = "desk_id"))
    @Column(name = "category", nullable = false)
    private Set<String> supportedCategories = new HashSet<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
    public String getEquipmentSummary() { return equipmentSummary; }
    public void setEquipmentSummary(String equipmentSummary) { this.equipmentSummary = equipmentSummary; }
    public Set<String> getSupportedCategories() { return supportedCategories; }
    public void setSupportedCategories(Set<String> supportedCategories) {
        this.supportedCategories = supportedCategories == null ? new HashSet<>() : new HashSet<>(supportedCategories);
    }
}
