package edu.sst.campusequipmentlending.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import java.util.Set;

public class EquipmentItemPatchRequest {
    private String assetName;
    private String description;
    private Set<String> categories;
    private Long ownerId;
    private boolean assetNameSet;
    private boolean descriptionSet;
    private boolean categoriesSet;
    private boolean ownerIdSet;

    @JsonSetter("assetName")
    public void setAssetName(String assetName) { this.assetName = assetName; this.assetNameSet = true; }
    @JsonSetter("description")
    public void setDescription(String description) { this.description = description; this.descriptionSet = true; }
    @JsonSetter("categories")
    public void setCategories(Set<String> categories) { this.categories = categories; this.categoriesSet = true; }
    @JsonSetter("ownerId")
    public void setOwnerId(Long ownerId) { this.ownerId = ownerId; this.ownerIdSet = true; }

    public String getAssetName() { return assetName; }
    public String getDescription() { return description; }
    public Set<String> getCategories() { return categories; }
    public Long getOwnerId() { return ownerId; }
    public boolean isAssetNameSet() { return assetNameSet; }
    public boolean isDescriptionSet() { return descriptionSet; }
    public boolean isCategoriesSet() { return categoriesSet; }
    public boolean isOwnerIdSet() { return ownerIdSet; }
}
