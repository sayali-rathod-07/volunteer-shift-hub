package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;

@Service
@Transactional
public class OrganizerProfileServiceImpl implements OrganizerProfileService {

    private final OrganizerProfileRepository repository;

    public OrganizerProfileServiceImpl(OrganizerProfileRepository repository) {
        this.repository = repository;
    }

    @Override
    public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {
        if (repository.findByEmailIgnoreCase(request.contactEmail()).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Contact email already exists");
        }

        OrganizerProfile profile = new OrganizerProfile();
        profile.setOrganizationName(request.organizationName());
        profile.setContactEmail(request.contactEmail());
        profile.setMission(request.mission());
        profile.setTags(request.tags() == null
                ? new HashSet<>() : new HashSet<>(request.tags()));

        return toResponse(repository.save(profile));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> findAll() {
        return repository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrganizerProfileResponse findById(Long id) {
        return toResponse(getProfile(id));
    }

    @Override
    public OrganizerProfileResponse replace(
            Long id, OrganizerProfileReplaceRequest request) {

        OrganizerProfile profile = getProfile(id);

        repository.findByEmailIgnoreCase(request.contactEmail())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "Contact email already exists");
                });

        profile.setOrganizationName(request.organizationName());
        profile.setContactEmail(request.contactEmail());
        profile.setMission(request.mission());
        profile.setTags(request.tags() == null
                ? new HashSet<>() : new HashSet<>(request.tags()));

        return toResponse(repository.save(profile));
    }

    @Override
    public OrganizerProfileResponse patch(
            Long id, OrganizerProfilePatchRequest request) {

        OrganizerProfile profile = getProfile(id);

        if (request.contactEmail() != null) {
            repository.findByEmailIgnoreCase(request.contactEmail())
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT, "Contact email already exists");
                    });
            profile.setContactEmail(request.contactEmail());
        }

        if (request.organizationName() != null) {
            profile.setOrganizationName(request.organizationName());
        }
        if (request.mission() != null) {
            profile.setMission(request.mission());
        }
        if (request.tags() != null) {
            profile.setTags(new HashSet<>(request.tags()));
        }

        return toResponse(repository.save(profile));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> searchByTag(String tag) {
        return repository.findDistinctByTag(tag).stream()
                .map(this::toResponse)
                .toList();
    }

    private OrganizerProfile getProfile(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Organizer profile not found"));
    }

    private OrganizerProfileResponse toResponse(OrganizerProfile profile) {
        return new OrganizerProfileResponse(
                profile.getId(),
                profile.getOrganizationName(),
                profile.getContactEmail(),
                profile.getMission(),
                new HashSet<>(profile.getTags())
        );
    }
}
