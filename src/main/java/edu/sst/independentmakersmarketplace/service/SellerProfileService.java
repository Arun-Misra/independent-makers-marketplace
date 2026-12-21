package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.SellerProfileCreateRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfilePatchRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileReplaceRequest;
import edu.sst.independentmakersmarketplace.dto.SellerProfileResponse;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.exception.DuplicateEmailException;
import edu.sst.independentmakersmarketplace.exception.ResourceNotFoundException;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SellerProfileService {

    private final SellerProfileRepository sellerProfileRepository;

    public SellerProfileService(SellerProfileRepository sellerProfileRepository) {
        this.sellerProfileRepository = sellerProfileRepository;
    }

    public SellerProfileResponse create(SellerProfileCreateRequest request) {
        checkEmailIsFree(request.getEmail(), null);

        SellerProfile profile = new SellerProfile();
        profile.setShopName(request.getShopName());
        profile.setEmail(request.getEmail());
        profile.setDescription(request.getDescription());
        profile.setTags(request.getTags());

        return SellerProfileResponse.from(sellerProfileRepository.save(profile));
    }

    public List<SellerProfileResponse> findAll() {
        return sellerProfileRepository.findAll()
                .stream()
                .map(SellerProfileResponse::from)
                .toList();
    }

    public SellerProfileResponse findById(Long id) {
        return SellerProfileResponse.from(getProfile(id));
    }

    public SellerProfileResponse replace(Long id, SellerProfileReplaceRequest request) {
        SellerProfile profile = getProfile(id);
        checkEmailIsFree(request.getEmail(), id);

        profile.setShopName(request.getShopName());
        profile.setEmail(request.getEmail());
        profile.setDescription(request.getDescription());
        profile.setTags(request.getTags());

        return SellerProfileResponse.from(sellerProfileRepository.save(profile));
    }

    public SellerProfileResponse patch(Long id, SellerProfilePatchRequest request) {
        SellerProfile profile = getProfile(id);

        if (request.getEmail() != null) {
            checkEmailIsFree(request.getEmail(), id);
            profile.setEmail(request.getEmail());
        }
        if (request.getShopName() != null) {
            profile.setShopName(request.getShopName());
        }
        if (request.getDescription() != null) {
            profile.setDescription(request.getDescription());
        }
        if (request.getTags() != null) {
            profile.setTags(request.getTags());
        }

        return SellerProfileResponse.from(sellerProfileRepository.save(profile));
    }

    public List<SellerProfileResponse> searchByTag(String tag) {
        return sellerProfileRepository.findDistinctByTag(tag)
                .stream()
                .map(SellerProfileResponse::from)
                .toList();
    }

    private SellerProfile getProfile(Long id) {
        return sellerProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Profile", id));
    }

    // A profile is allowed to keep its own email when it is updated
    private void checkEmailIsFree(String email, Long profileId) {
        Optional<SellerProfile> existing = sellerProfileRepository.findByEmailIgnoreCase(email);
        if (existing.isPresent() && !existing.get().getId().equals(profileId)) {
            throw new DuplicateEmailException(email);
        }
    }

}
