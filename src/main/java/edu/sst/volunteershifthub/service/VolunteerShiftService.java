package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.*;
import edu.sst.volunteershifthub.exception.*;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public VolunteerShiftPageResponse findAll(int page, int size) {
        PageRequest paging = pageRequest(page, size);
        return pageResponse(Input.page(paging, repository::count, repository::findAll));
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
        if (request.title() != null) entity.setTitle(request.title());
        if (request.description() != null) entity.setDescription(request.description());
        if (request.causeTags() != null) entity.setCauseTags(Input.tags(request.causeTags(), "causeTags"));
        if (request.ownerId() != null) entity.setOwner(requireOwner(request.ownerId()));
        return response(entity);
    }

    public VolunteerShiftPageResponse searchByTag(String tag, int page, int size) {
        String searchTag = Input.required(tag, "tag");
        if (searchTag.length() > 40) {
            throw new InvalidRequestException("tag must be at most 40 characters");
        }
        PageRequest paging = pageRequest(page, size);
        return pageResponse(Input.page(paging, () -> repository.countDistinctByTag(searchTag),
                request -> repository.findDistinctByTag(searchTag, request)));
    }

    public VolunteerShiftPageResponse findByOwnerId(Long ownerId, int page, int size) {
        requireOwner(ownerId);
        PageRequest paging = pageRequest(page, size);
        return pageResponse(Input.page(paging, () -> repository.countByOwner_Id(ownerId),
                request -> repository.findByOwner_Id(ownerId, request)));
    }

    private OrganizerProfile requireOwner(Long ownerId) {
        if (ownerId == null || ownerId <= 0) {
            throw new InvalidRequestException("ownerId must be positive");
        }
        return profiles.findById(ownerId)
                .orElseThrow(() -> new OrganizerProfileNotFoundException("Organizer profile " + ownerId + " not found"));
    }

    private VolunteerShift requireRecord(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new VolunteerShiftNotFoundException("Volunteer shift " + id + " not found"));
    }

    private VolunteerShiftResponse update(VolunteerShift entity, String title, String description, List<String> causeTags, Long ownerId) {
        entity.setTitle(Input.required(title, "title"));
        entity.setDescription(Input.required(description, "description"));
        entity.setCauseTags(Input.tags(causeTags, "causeTags"));
        entity.setOwner(requireOwner(ownerId));
        return response(repository.save(entity));
    }

    private PageRequest pageRequest(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidRequestException("page must be nonnegative and size must be between 1 and 100");
        }
        return PageRequest.of(page, size, Sort.by("id"));
    }

    private VolunteerShiftPageResponse pageResponse(Page<VolunteerShift> page) {
        boolean noMatches = page.getTotalElements() == 0;
        return new VolunteerShiftPageResponse(page.map(this::response).getContent(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(),
                noMatches || page.isFirst(), page.getNumber() >= page.getTotalPages() - 1);
    }

    private VolunteerShiftResponse response(VolunteerShift entity) {
        return new VolunteerShiftResponse(entity.getId(), entity.getTitle(), entity.getDescription(), List.copyOf(entity.getCauseTags()), entity.getOwner().getId());
    }
}
