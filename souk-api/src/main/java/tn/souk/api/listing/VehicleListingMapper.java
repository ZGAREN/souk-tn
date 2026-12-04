package tn.souk.api.listing;

import org.springframework.stereotype.Component;
import tn.souk.api.listing.dto.CreateVehicleListingRequest;
import tn.souk.api.listing.dto.VehicleListingResponse;
import tn.souk.api.user.User;

/** Convertit DTO <-> entité. Écrit à la main pour bien comprendre (MapStruct plus tard). */
@Component
public class VehicleListingMapper {

    public VehicleListing toEntity(CreateVehicleListingRequest request, User seller) {
        VehicleListing listing = new VehicleListing();
        listing.setSeller(seller);
        listing.setTransactionType(request.transactionType());
        listing.setTitle(request.title().trim());
        listing.setDescription(request.description());
        listing.setPrice(request.price());
        listing.setGovernorate(request.governorate());
        listing.setCity(request.city().trim());
        listing.setBrand(request.brand().trim());
        listing.setModel(request.model().trim());
        listing.setModelYear(request.modelYear());
        listing.setMileageKm(request.mileageKm());
        listing.setFuel(request.fuel());
        listing.setGearbox(request.gearbox());
        return listing;
    }

    public VehicleListingResponse toResponse(VehicleListing listing) {
        return new VehicleListingResponse(
                listing.getId(),
                "VEHICLE",
                listing.getTransactionType(),
                listing.getTitle(),
                listing.getDescription(),
                listing.getPrice(),
                listing.getGovernorate(),
                listing.getCity(),
                listing.getStatus(),
                listing.getSeller().getFullName(),
                listing.getBrand(),
                listing.getModel(),
                listing.getModelYear(),
                listing.getMileageKm(),
                listing.getFuel(),
                listing.getGearbox(),
                listing.getCreatedAt()
        );
    }
}
