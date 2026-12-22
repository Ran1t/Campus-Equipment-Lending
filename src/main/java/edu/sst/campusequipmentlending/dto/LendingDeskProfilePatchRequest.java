package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import java.util.Set;

public class LendingDeskProfilePatchRequest {
    private String name;
    private String contactEmail;
    private String equipmentSummary;
    private Set<String> supportedCategories;
    private boolean nameSet;
    private boolean contactEmailSet;
    private boolean equipmentSummarySet;
    private boolean supportedCategoriesSet;

    @JsonSetter("name")
    public void setName(String name) { this.name = name; this.nameSet = true; }
    @JsonSetter("contactEmail")
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; this.contactEmailSet = true; }
    @JsonSetter("equipmentSummary")
    public void setEquipmentSummary(String equipmentSummary) { this.equipmentSummary = equipmentSummary; this.equipmentSummarySet = true; }
    @JsonSetter("supportedCategories")
    public void setSupportedCategories(Set<String> supportedCategories) { this.supportedCategories = supportedCategories; this.supportedCategoriesSet = true; }

    public String getName() { return name; }
    public String getContactEmail() { return contactEmail; }
    public String getEquipmentSummary() { return equipmentSummary; }
    public Set<String> getSupportedCategories() { return supportedCategories; }
    public boolean isNameSet() { return nameSet; }
    public boolean isContactEmailSet() { return contactEmailSet; }
    public boolean isEquipmentSummarySet() { return equipmentSummarySet; }
    public boolean isSupportedCategoriesSet() { return supportedCategoriesSet; }
}
