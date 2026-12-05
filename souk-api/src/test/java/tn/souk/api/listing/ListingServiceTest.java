package tn.souk.api.listing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.souk.api.common.BusinessException;
import tn.souk.api.common.Governorate;
import tn.souk.api.listing.dto.CreateVehicleListingRequest;
import tn.souk.api.listing.dto.VehicleListingResponse;
import tn.souk.api.user.User;
import tn.souk.api.user.UserRepository;

import java.math.BigDecimal;
import java.time.Year;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListingServiceTest {

    @Mock
    private ListingRepository listingRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private User demoSeller;

    private ListingService listingService;

    @BeforeEach
    void setUp() {
        // Injection par constructeur : on crée le service nous-mêmes, sans Spring
        listingService = new ListingService(listingRepository, userRepository, new VehicleListingMapper());
    }

    @Test
    @DisplayName("Une annonce valide est enregistrée en DRAFT et rattachée au vendeur de démo")
    void createVehicleListing_valid_savesAndReturnsResponse() {
        // GIVEN : le vendeur de démo existe, et la base "génère" l'id 42
        when(userRepository.findByEmail(ListingService.DEMO_SELLER_EMAIL)).thenReturn(Optional.of(demoSeller));
        when(demoSeller.getFullName()).thenReturn("Vendeur Démo");
        when(listingRepository.save(any(VehicleListing.class))).thenAnswer(invocation -> {
            VehicleListing listing = invocation.getArgument(0);
            listing.setId(42L);
            return listing;
        });

        // WHEN
        VehicleListingResponse response = listingService.createVehicleListing(aRequestWithYear(2019));

        // THEN : la réponse est correcte
        assertThat(response.id()).isEqualTo(42L);
        assertThat(response.category()).isEqualTo("VEHICLE");
        assertThat(response.status()).isEqualTo(ListingStatus.DRAFT);
        assertThat(response.sellerName()).isEqualTo("Vendeur Démo");
        assertThat(response.title()).isEqualTo("Renault Clio 4 diesel"); // espaces retirés par le mapper

        // THEN : ce qui a été envoyé à la base est correct
        ArgumentCaptor<VehicleListing> saved = ArgumentCaptor.forClass(VehicleListing.class);
        verify(listingRepository).save(saved.capture());
        assertThat(saved.getValue().getSeller()).isSameAs(demoSeller);
        assertThat(saved.getValue().getMileageKm()).isEqualTo(98000);
    }

    @Test
    @DisplayName("L'année en cours est acceptée (cas limite)")
    void createVehicleListing_currentYear_isAccepted() {
        when(userRepository.findByEmail(ListingService.DEMO_SELLER_EMAIL)).thenReturn(Optional.of(demoSeller));
        when(listingRepository.save(any(VehicleListing.class))).thenAnswer(invocation -> invocation.getArgument(0));
        int currentYear = Year.now().getValue();

        VehicleListingResponse response = listingService.createVehicleListing(aRequestWithYear(currentYear));

        assertThat(response.modelYear()).isEqualTo(currentYear);
    }

    @Test
    @DisplayName("Une année dans le futur est refusée, et rien n'est lu ni enregistré")
    void createVehicleListing_futureYear_throwsBusinessException() {
        int nextYear = Year.now().getValue() + 1;

        assertThatThrownBy(() -> listingService.createVehicleListing(aRequestWithYear(nextYear)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("futur");

        verifyNoInteractions(userRepository, listingRepository);
    }

    @Test
    @DisplayName("Sans vendeur de démo en base, une erreur est levée et rien n'est enregistré")
    void createVehicleListing_noDemoSeller_throwsIllegalStateException() {
        when(userRepository.findByEmail(ListingService.DEMO_SELLER_EMAIL)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> listingService.createVehicleListing(aRequestWithYear(2019)))
                .isInstanceOf(IllegalStateException.class);

        verify(listingRepository, never()).save(any());
    }

    /** Une requête valide, avec l'année choisie par le test. */
    private static CreateVehicleListingRequest aRequestWithYear(int modelYear) {
        return new CreateVehicleListingRequest(
                TransactionType.SALE,
                "  Renault Clio 4 diesel  ",
                "Première main",
                new BigDecimal("32500.000"),
                Governorate.SOUSSE,
                "Sousse",
                "Renault",
                "Clio 4",
                modelYear,
                98000,
                FuelType.DIESEL,
                Gearbox.MANUAL);
    }
}
