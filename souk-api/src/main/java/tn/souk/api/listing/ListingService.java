package tn.souk.api.listing;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.souk.api.common.BusinessException;
import tn.souk.api.listing.dto.CreateVehicleListingRequest;
import tn.souk.api.listing.dto.VehicleListingResponse;
import tn.souk.api.user.User;
import tn.souk.api.user.UserRepository;

import java.time.Year;

@Service
@RequiredArgsConstructor
public class ListingService {

    /** TODO ticket #8 : remplacer par l'utilisateur connecté (JWT). */
    static final String DEMO_SELLER_EMAIL = "demo@souk.tn";

    private final ListingRepository listingRepository;
    private final UserRepository userRepository;
    private final VehicleListingMapper mapper;

    @Transactional
    public VehicleListingResponse createVehicleListing(CreateVehicleListingRequest request) {
        checkModelYearNotInFuture(request.modelYear());

        User seller = userRepository.findByEmail(DEMO_SELLER_EMAIL)
                .orElseThrow(() -> new IllegalStateException("Vendeur de démo introuvable (migration V2 ?)"));

        VehicleListing saved = listingRepository.save(mapper.toEntity(request, seller));
        return mapper.toResponse(saved);
    }

    private void checkModelYearNotInFuture(int modelYear) {
        int currentYear = Year.now().getValue();
        if (modelYear > currentYear) {
            throw new BusinessException(
                    "L'année du véhicule (" + modelYear + ") ne peut pas être dans le futur");
        }
    }
}
