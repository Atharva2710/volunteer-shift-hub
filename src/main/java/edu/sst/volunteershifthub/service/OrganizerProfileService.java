package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.*;
import edu.sst.volunteershifthub.exception.*;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class OrganizerProfileService {
    private final OrganizerProfileRepository repository;

    public OrganizerProfileService(OrganizerProfileRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {
        return update(new OrganizerProfile(), request.organizationName(), request.email(), request.mission(), request.causes());
    }

    public OrganizerProfilePageResponse findAll(int page, int size) {
        PageRequest paging = pageRequest(page, size);
        return pageResponse(Input.page(paging, repository::count, repository::findAll));
    }

    public OrganizerProfileResponse findById(Long id) {
        return response(requireRecord(id));
    }

    @Transactional
    public OrganizerProfileResponse replace(Long id, OrganizerProfileReplaceRequest request) {
        return update(requireRecord(id), request.organizationName(), request.email(), request.mission(), request.causes());
    }

    @Transactional
    public OrganizerProfileResponse patch(Long id, OrganizerProfilePatchRequest request) {
        OrganizerProfile entity = requireRecord(id);
        if (request.organizationName() != null) entity.setOrganizationName(request.organizationName());
        if (request.email() != null) setEmail(entity, request.email());
        if (request.mission() != null) entity.setMission(request.mission());
        if (request.causes() != null) entity.setCauses(Input.tags(request.causes(), "causes"));
        return save(entity);
    }

    public OrganizerProfilePageResponse searchByTag(String tag, int page, int size) {
        String searchTag = Input.required(tag, "tag");
        if (searchTag.length() > 40) {
            throw new InvalidRequestException("tag must be at most 40 characters");
        }
        PageRequest paging = pageRequest(page, size);
        return pageResponse(Input.page(paging, () -> repository.countDistinctByTag(searchTag),
                request -> repository.findDistinctByTag(searchTag, request)));
    }

    private OrganizerProfile requireRecord(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new OrganizerProfileNotFoundException("Organizer profile " + id + " not found"));
    }

    private OrganizerProfileResponse update(OrganizerProfile entity, String organizationName, String email, String mission, List<String> causes) {
        entity.setOrganizationName(Input.required(organizationName, "organizationName"));
        setEmail(entity, email);
        entity.setMission(Input.required(mission, "mission"));
        entity.setCauses(Input.tags(causes, "causes"));
        return save(entity);
    }

    private void setEmail(OrganizerProfile entity, String email) {
        String normalizedEmail = Input.required(email, "email").toLowerCase(Locale.ROOT);
        repository.findByEmailIgnoreCase(normalizedEmail)
                .filter(existing -> !existing.getId().equals(entity.getId()))
                .ifPresent(existing -> {
                    throw new DuplicateOrganizerProfileEmailException("Email already in use");
                });
        entity.setEmail(normalizedEmail);
    }

    private OrganizerProfileResponse save(OrganizerProfile entity) {
        try {
            return response(repository.saveAndFlush(entity));
        } catch (DataIntegrityViolationException exception) {
            if (exception.getMostSpecificCause() instanceof java.sql.SQLException sql
                    && "23505".equals(sql.getSQLState())) {
                throw new DuplicateOrganizerProfileEmailException("Email already in use");
            }
            throw exception;
        }
    }

    private PageRequest pageRequest(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidRequestException("page must be nonnegative and size must be between 1 and 100");
        }
        return PageRequest.of(page, size, Sort.by("id"));
    }

    private OrganizerProfilePageResponse pageResponse(Page<OrganizerProfile> page) {
        boolean noMatches = page.getTotalElements() == 0;
        return new OrganizerProfilePageResponse(page.map(this::response).getContent(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(),
                noMatches || page.isFirst(), page.getNumber() >= page.getTotalPages() - 1);
    }

    private OrganizerProfileResponse response(OrganizerProfile entity) {
        return new OrganizerProfileResponse(entity.getId(), entity.getOrganizationName(), entity.getEmail(), entity.getMission(), List.copyOf(entity.getCauses()));
    }
}
