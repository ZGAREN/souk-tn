package tn.souk.api.listing;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.souk.api.listing.dto.CreateVehicleListingRequest;
import tn.souk.api.listing.dto.VehicleListingResponse;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/listings")
@RequiredArgsConstructor
public class ListingController {

    private final ListingService listingService;

    @PostMapping("/vehicles")
    public ResponseEntity<VehicleListingResponse> createVehicleListing(
            @Valid @RequestBody CreateVehicleListingRequest request) {

        VehicleListingResponse created = listingService.createVehicleListing(request);

        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/v1/listings/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }
}
