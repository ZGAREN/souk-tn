package tn.souk.api.listing.dto;

import tn.souk.api.common.Governorate;
import tn.souk.api.listing.FuelType;
import tn.souk.api.listing.Gearbox;
import tn.souk.api.listing.ListingStatus;
import tn.souk.api.listing.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

/** Ce que l'API renvoie : jamais l'entité, jamais de données sensibles du vendeur. */
public record VehicleListingResponse(
        Long id,
        String category,
        TransactionType transactionType,
        String title,
        String description,
        BigDecimal price,
        Governorate governorate,
        String city,
        ListingStatus status,
        String sellerName,
        String brand,
        String model,
        Integer modelYear,
        Integer mileageKm,
        FuelType fuel,
        Gearbox gearbox,
        Instant createdAt
) {
}
