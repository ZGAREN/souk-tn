package tn.souk.api.listing.dto;

import jakarta.validation.constraints.*;
import tn.souk.api.common.Governorate;
import tn.souk.api.listing.FuelType;
import tn.souk.api.listing.Gearbox;
import tn.souk.api.listing.TransactionType;

import java.math.BigDecimal;

/** Ce que le client envoie pour publier une annonce de véhicule. */
public record CreateVehicleListingRequest(

        @NotNull(message = "Le type de transaction est obligatoire (SALE ou RENT)")
        TransactionType transactionType,

        @NotBlank(message = "Le titre est obligatoire")
        @Size(max = 120, message = "Le titre ne doit pas dépasser 120 caractères")
        String title,

        @Size(max = 5000, message = "La description ne doit pas dépasser 5000 caractères")
        String description,

        @NotNull(message = "Le prix est obligatoire")
        @PositiveOrZero(message = "Le prix ne peut pas être négatif")
        @Digits(integer = 9, fraction = 3, message = "Prix invalide (3 décimales maximum)")
        BigDecimal price,

        @NotNull(message = "Le gouvernorat est obligatoire")
        Governorate governorate,

        @NotBlank(message = "La ville est obligatoire")
        @Size(max = 80, message = "La ville ne doit pas dépasser 80 caractères")
        String city,

        @NotBlank(message = "La marque est obligatoire")
        @Size(max = 50, message = "La marque ne doit pas dépasser 50 caractères")
        String brand,

        @NotBlank(message = "Le modèle est obligatoire")
        @Size(max = 50, message = "Le modèle ne doit pas dépasser 50 caractères")
        String model,

        @NotNull(message = "L'année est obligatoire")
        @Min(value = 1950, message = "L'année doit être supérieure ou égale à 1950")
        Integer modelYear,

        @NotNull(message = "Le kilométrage est obligatoire")
        @PositiveOrZero(message = "Le kilométrage ne peut pas être négatif")
        Integer mileageKm,

        @NotNull(message = "Le carburant est obligatoire")
        FuelType fuel,

        @NotNull(message = "La boîte de vitesses est obligatoire")
        Gearbox gearbox
) {
}
