package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.EquipmentItemCreateRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemPatchRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemReplaceRequest;
import edu.sst.campusequipmentlending.dto.EquipmentItemResponse;
import edu.sst.campusequipmentlending.entity.EquipmentItem;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.exception.BadRequestException;
import edu.sst.campusequipmentlending.exception.ResourceNotFoundException;
import edu.sst.campusequipmentlending.repository.EquipmentItemRepository;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EquipmentItemService {
    private final EquipmentItemRepository repository;
    private final LendingDeskProfileRepository profileRepository;

    public EquipmentItemService(EquipmentItemRepository repository,
                                LendingDeskProfileRepository profileRepository) {
        this.repository = repository;
        this.profileRepository = profileRepository;
    }

    public EquipmentItemResponse create(EquipmentItemCreateRequest request) {
        requireText(request.assetName(), "assetName");
        requireText(request.description(), "description");
        requireCategories(request.categories(), "categories");
        LendingDeskProfile owner = findOwner(request.ownerId());
        EquipmentItem item = new EquipmentItem();
        applyItem(item, request.assetName(), request.description(), request.categories(), owner);
        return toResponse(repository.save(item));
    }

    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public EquipmentItemResponse findById(Long id) {
        return toResponse(repository.findById(id).orElseThrow(() -> itemNotFound(id)));
    }

    public EquipmentItemResponse replace(Long id, EquipmentItemReplaceRequest request) {
        EquipmentItem item = repository.findById(id).orElseThrow(() -> itemNotFound(id));
        requireText(request.assetName(), "assetName");
        requireText(request.description(), "description");
        requireCategories(request.categories(), "categories");
        LendingDeskProfile owner = findOwner(request.ownerId());
        applyItem(item, request.assetName(), request.description(), request.categories(), owner);
        return toResponse(repository.save(item));
    }

    public EquipmentItemResponse patch(Long id, EquipmentItemPatchRequest request) {
        EquipmentItem item = repository.findById(id).orElseThrow(() -> itemNotFound(id));
        if (request.isAssetNameSet()) {
            requireText(request.getAssetName(), "assetName");
            item.setAssetName(request.getAssetName().trim());
        }
        if (request.isDescriptionSet()) {
            requireText(request.getDescription(), "description");
            item.setDescription(request.getDescription().trim());
        }
        if (request.isCategoriesSet()) {
            requireCategories(request.getCategories(), "categories");
            item.setCategories(request.getCategories());
        }
        if (request.isOwnerIdSet()) {
            item.setOwner(findOwner(request.getOwnerId()));
        }
        return toResponse(repository.save(item));
    }

    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> searchByTag(String tag) {
        requireText(tag, "tag");
        return repository.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<EquipmentItemResponse> findByOwnerId(Long ownerId) {
        LendingDeskProfile owner = findOwner(ownerId);
        return repository.findByOwner_Id(owner.getId()).stream().map(this::toResponse).toList();
    }

    private LendingDeskProfile findOwner(Long ownerId) {
        if (ownerId == null) throw new BadRequestException("ownerId is required");
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Lending desk owner " + ownerId + " not found"));
    }

    private void applyItem(EquipmentItem item, String assetName, String description, Set<String> categories,
                           LendingDeskProfile owner) {
        item.setAssetName(assetName.trim());
        item.setDescription(description.trim());
        item.setCategories(categories);
        item.setOwner(owner);
    }

    private void requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) throw new BadRequestException(field + " is required");
    }

    private void requireCategories(Set<String> categories, String field) {
        if (categories == null) throw new BadRequestException(field + " is required");
    }

    private ResourceNotFoundException itemNotFound(Long id) {
        return new ResourceNotFoundException("Equipment item " + id + " not found");
    }

    private EquipmentItemResponse toResponse(EquipmentItem item) {
        return new EquipmentItemResponse(item.getId(), item.getAssetName(), item.getDescription(),
                item.getCategories(), item.getOwner().getId());
    }
}
