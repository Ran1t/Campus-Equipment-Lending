package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.dto.LendingDeskProfileCreateRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfilePatchRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileReplaceRequest;
import edu.sst.campusequipmentlending.dto.LendingDeskProfileResponse;
import edu.sst.campusequipmentlending.entity.LendingDeskProfile;
import edu.sst.campusequipmentlending.exception.BadRequestException;
import edu.sst.campusequipmentlending.exception.ConflictException;
import edu.sst.campusequipmentlending.exception.ResourceNotFoundException;
import edu.sst.campusequipmentlending.repository.LendingDeskProfileRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LendingDeskProfileService {
    private final LendingDeskProfileRepository repository;

    public LendingDeskProfileService(LendingDeskProfileRepository repository) {
        this.repository = repository;
    }

    public LendingDeskProfileResponse create(LendingDeskProfileCreateRequest request) {
        requireText(request.name(), "name");
        requireText(request.contactEmail(), "contactEmail");
        requireText(request.equipmentSummary(), "equipmentSummary");
        requireCategories(request.supportedCategories(), "supportedCategories");
        ensureEmailAvailable(request.contactEmail(), null);

        LendingDeskProfile profile = new LendingDeskProfile();
        applyProfile(profile, request.name(), request.contactEmail(), request.equipmentSummary(), request.supportedCategories());
        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<LendingDeskProfileResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public LendingDeskProfileResponse findById(Long id) {
        return toResponse(repository.findById(id).orElseThrow(() -> notFound(id)));
    }

    public LendingDeskProfileResponse replace(Long id, LendingDeskProfileReplaceRequest request) {
        LendingDeskProfile profile = repository.findById(id).orElseThrow(() -> notFound(id));
        requireText(request.name(), "name");
        requireText(request.contactEmail(), "contactEmail");
        requireText(request.equipmentSummary(), "equipmentSummary");
        requireCategories(request.supportedCategories(), "supportedCategories");
        ensureEmailAvailable(request.contactEmail(), id);
        applyProfile(profile, request.name(), request.contactEmail(), request.equipmentSummary(), request.supportedCategories());
        return toResponse(repository.save(profile));
    }

    public LendingDeskProfileResponse patch(Long id, LendingDeskProfilePatchRequest request) {
        LendingDeskProfile profile = repository.findById(id).orElseThrow(() -> notFound(id));
        if (request.isNameSet()) {
            requireText(request.getName(), "name");
            profile.setName(request.getName().trim());
        }
        if (request.isContactEmailSet()) {
            requireText(request.getContactEmail(), "contactEmail");
            ensureEmailAvailable(request.getContactEmail(), id);
            profile.setContactEmail(request.getContactEmail().trim());
        }
        if (request.isEquipmentSummarySet()) {
            requireText(request.getEquipmentSummary(), "equipmentSummary");
            profile.setEquipmentSummary(request.getEquipmentSummary().trim());
        }
        if (request.isSupportedCategoriesSet()) {
            requireCategories(request.getSupportedCategories(), "supportedCategories");
            profile.setSupportedCategories(request.getSupportedCategories());
        }
        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<LendingDeskProfileResponse> searchByTag(String tag) {
        requireText(tag, "tag");
        return repository.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    private void ensureEmailAvailable(String email, Long excludedId) {
        repository.findByEmailIgnoreCase(email.trim()).ifPresent(existing -> {
            if (excludedId == null || !existing.getId().equals(excludedId)) {
                throw new ConflictException("Contact email already exists");
            }
        });
    }

    private void applyProfile(LendingDeskProfile profile, String name, String email, String summary,
                              java.util.Set<String> categories) {
        profile.setName(name.trim());
        profile.setContactEmail(email.trim());
        profile.setEquipmentSummary(summary.trim());
        profile.setSupportedCategories(categories);
    }

    private void requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) throw new BadRequestException(field + " is required");
    }

    private void requireCategories(java.util.Set<String> categories, String field) {
        if (categories == null) throw new BadRequestException(field + " is required");
    }

    private ResourceNotFoundException notFound(Long id) {
        return new ResourceNotFoundException("Lending desk profile " + id + " not found");
    }

    private LendingDeskProfileResponse toResponse(LendingDeskProfile profile) {
        return new LendingDeskProfileResponse(profile.getId(), profile.getName(), profile.getContactEmail(),
                profile.getEquipmentSummary(), profile.getSupportedCategories());
    }
}
