package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.*;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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

    public List<OrganizerProfileResponse> findAll() {
        return repository.findAll().stream().map(this::response).toList();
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
        return update(entity,
                request.organizationName() == null ? entity.getOrganizationName() : request.organizationName(),
                request.email() == null ? entity.getEmail() : request.email(),
                request.mission() == null ? entity.getMission() : request.mission(),
                request.causes() == null ? entity.getCauses() : request.causes());
    }

    public List<OrganizerProfileResponse> searchByTag(String tag) {
        return repository.findDistinctByTag(Input.required(tag, "tag")).stream().map(this::response).toList();
    }

    private OrganizerProfile requireRecord(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "OrganizerProfile not found"));
    }

    private OrganizerProfileResponse update(OrganizerProfile entity, String organizationName, String email, String mission, List<String> causes) {
        String normalizedEmail = Input.required(email, "email").toLowerCase(Locale.ROOT);
        if (!normalizedEmail.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+") || normalizedEmail.length() > 255) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid email");
        }
        repository.findByEmailIgnoreCase(normalizedEmail)
                .filter(existing -> !existing.getId().equals(entity.getId()))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use");
                });
        entity.setOrganizationName(Input.required(organizationName, "organizationName"));
        entity.setEmail(normalizedEmail);
        entity.setMission(Input.required(mission, "mission"));
        entity.setCauses(Input.tags(causes, "causes"));
        try {
            return response(repository.saveAndFlush(entity));
        } catch (DataIntegrityViolationException exception) {
            if (exception.getMostSpecificCause() instanceof java.sql.SQLException sql
                    && "23505".equals(sql.getSQLState())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already in use", exception);
            }
            throw exception;
        }
    }

    private OrganizerProfileResponse response(OrganizerProfile entity) {
        return new OrganizerProfileResponse(entity.getId(), entity.getOrganizationName(), entity.getEmail(), entity.getMission(), List.copyOf(entity.getCauses()));
    }
}
