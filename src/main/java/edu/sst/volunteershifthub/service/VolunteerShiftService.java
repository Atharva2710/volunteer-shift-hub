package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.*;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class VolunteerShiftService {
    private final VolunteerShiftRepository repository;
    private final OrganizerProfileRepository profiles;

    public VolunteerShiftService(VolunteerShiftRepository repository, OrganizerProfileRepository profiles) {
        this.repository = repository;
        this.profiles = profiles;
    }

    @Transactional
    public VolunteerShiftResponse create(VolunteerShiftCreateRequest request) {
        return update(new VolunteerShift(), request.title(), request.description(), request.causeTags(), request.ownerId());
    }

    public List<VolunteerShiftResponse> findAll() {
        return repository.findAll().stream().map(this::response).toList();
    }

    public VolunteerShiftResponse findById(Long id) {
        return response(requireRecord(id));
    }

    @Transactional
    public VolunteerShiftResponse replace(Long id, VolunteerShiftReplaceRequest request) {
        return update(requireRecord(id), request.title(), request.description(), request.causeTags(), request.ownerId());
    }

    @Transactional
    public VolunteerShiftResponse patch(Long id, VolunteerShiftPatchRequest request) {
        VolunteerShift entity = requireRecord(id);
        return update(entity,
                request.title() == null ? entity.getTitle() : request.title(),
                request.description() == null ? entity.getDescription() : request.description(),
                request.causeTags() == null ? entity.getCauseTags() : request.causeTags(),
                request.ownerId() == null ? entity.getOwner().getId() : request.ownerId());
    }

    public List<VolunteerShiftResponse> searchByTag(String tag) {
        return repository.findDistinctByTag(Input.required(tag, "tag")).stream().map(this::response).toList();
    }

    public List<VolunteerShiftResponse> findByOwnerId(Long ownerId) {
        requireOwner(ownerId);
        return repository.findByOwner_Id(ownerId).stream().map(this::response).toList();
    }

    private OrganizerProfile requireOwner(Long ownerId) {
        if (ownerId == null || ownerId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId must be positive");
        }
        return profiles.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organizer not found"));
    }

    private VolunteerShift requireRecord(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "VolunteerShift not found"));
    }

    private VolunteerShiftResponse update(VolunteerShift entity, String title, String description, List<String> causeTags, Long ownerId) {
        entity.setTitle(Input.required(title, "title"));
        entity.setDescription(Input.required(description, "description"));
        entity.setCauseTags(Input.tags(causeTags, "causeTags"));
        entity.setOwner(requireOwner(ownerId));
        return response(repository.save(entity));
    }

    private VolunteerShiftResponse response(VolunteerShift entity) {
        return new VolunteerShiftResponse(entity.getId(), entity.getTitle(), entity.getDescription(), List.copyOf(entity.getCauseTags()), entity.getOwner().getId());
    }
}
