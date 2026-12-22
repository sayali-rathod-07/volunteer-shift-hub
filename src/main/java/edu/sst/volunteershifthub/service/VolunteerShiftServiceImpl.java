package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;

@Service
@Transactional
public class VolunteerShiftServiceImpl implements VolunteerShiftService {

    private final VolunteerShiftRepository shiftRepository;
    private final OrganizerProfileRepository profileRepository;

    public VolunteerShiftServiceImpl(
            VolunteerShiftRepository shiftRepository,
            OrganizerProfileRepository profileRepository) {
        this.shiftRepository = shiftRepository;
        this.profileRepository = profileRepository;
    }

    @Override
    public VolunteerShiftResponse create(VolunteerShiftCreateRequest request) {
        OrganizerProfile owner = getOwner(request.ownerId());

        VolunteerShift shift = new VolunteerShift();
        shift.setTitle(request.title());
        shift.setDescription(request.description());
        shift.setTags(request.tags() == null
                ? new HashSet<>() : new HashSet<>(request.tags()));
        shift.setOwner(owner);

        return toResponse(shiftRepository.save(shift));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findAll() {
        return shiftRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VolunteerShiftResponse findById(Long id) {
        return toResponse(getShift(id));
    }

    @Override
    public VolunteerShiftResponse replace(
            Long id, VolunteerShiftReplaceRequest request) {

        VolunteerShift shift = getShift(id);
        OrganizerProfile owner = getOwner(request.ownerId());

        shift.setTitle(request.title());
        shift.setDescription(request.description());
        shift.setTags(request.tags() == null
                ? new HashSet<>() : new HashSet<>(request.tags()));
        shift.setOwner(owner);

        return toResponse(shiftRepository.save(shift));
    }

    @Override
    public VolunteerShiftResponse patch(
            Long id, VolunteerShiftPatchRequest request) {

        VolunteerShift shift = getShift(id);

        if (request.title() != null) {
            shift.setTitle(request.title());
        }
        if (request.description() != null) {
            shift.setDescription(request.description());
        }
        if (request.tags() != null) {
            shift.setTags(new HashSet<>(request.tags()));
        }
        if (request.ownerId() != null) {
            shift.setOwner(getOwner(request.ownerId()));
        }

        return toResponse(shiftRepository.save(shift));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> searchByTag(String tag) {
        return shiftRepository.findDistinctByTag(tag).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findByOwnerId(Long ownerId) {
        getOwner(ownerId);

        return shiftRepository.findByOwner_Id(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    private VolunteerShift getShift(Long id) {
        return shiftRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Volunteer shift not found"));
    }

    private OrganizerProfile getOwner(Long ownerId) {
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Organizer profile not found"));
    }

    private VolunteerShiftResponse toResponse(VolunteerShift shift) {
        return new VolunteerShiftResponse(
                shift.getId(),
                shift.getTitle(),
                shift.getDescription(),
                new HashSet<>(shift.getTags()),
                shift.getOwner().getId()
        );
    }
}
