package tn.souk.api.listing;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.souk.api.common.BusinessException;
import tn.souk.api.common.Governorate;
import tn.souk.api.listing.dto.VehicleListingResponse;

import java.math.BigDecimal;
import java.time.Instant;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ListingController.class)
class ListingControllerTest {

    private static final String URL = "/api/v1/listings/vehicles";

    private static final String VALID_JSON = """
            {"transactionType":"SALE","title":"Clio 4","price":32500,"governorate":"SOUSSE","city":"Sousse",
             "brand":"Renault","model":"Clio 4","modelYear":2019,"mileageKm":98000,"fuel":"DIESEL","gearbox":"MANUAL"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ListingService listingService;

    @Test
    @DisplayName("201 : une annonce valide est créée, avec l'en-tête Location")
    void valid_returns201WithLocation() throws Exception {
        when(listingService.createVehicleListing(any())).thenReturn(new VehicleListingResponse(
                42L, "VEHICLE", TransactionType.SALE, "Clio 4", null, new BigDecimal("32500"),
                Governorate.SOUSSE, "Sousse", ListingStatus.DRAFT, "Vendeur Démo", "Renault", "Clio 4",
                2019, 98000, FuelType.DIESEL, Gearbox.MANUAL, Instant.now()));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/listings/42")))
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    @DisplayName("400 : champs invalides → liste des erreurs, et le service n'est jamais appelé")
    void invalidFields_returns400WithErrors() throws Exception {
        String json = VALID_JSON.replace("\"title\":\"Clio 4\"", "\"title\":\"\"")
                                .replace("\"price\":32500", "\"price\":-5");

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Requête invalide"))
                .andExpect(jsonPath("$.errors", hasSize(2)))
                .andExpect(jsonPath("$.errors[0].field").value("price"))
                .andExpect(jsonPath("$.errors[1].field").value("title"));

        verifyNoInteractions(listingService);
    }

    @Test
    @DisplayName("400 : valeur d'enum inconnue → requête illisible")
    void unknownEnum_returns400() throws Exception {
        String json = VALID_JSON.replace("DIESEL", "ESSENCE");

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requête illisible"));
    }

    @Test
    @DisplayName("400 : règle métier non respectée → le message du service est renvoyé")
    void businessRule_returns400WithMessage() throws Exception {
        when(listingService.createVehicleListing(any()))
                .thenThrow(new BusinessException("L'année du véhicule (2031) ne peut pas être dans le futur"));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Règle métier non respectée"))
                .andExpect(jsonPath("$.detail").value(containsString("2031")));
    }

    @Test
    @DisplayName("404 : URL inconnue → ProblemDetail")
    void unknownUrl_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/nimporte-quoi"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    @DisplayName("500 : erreur inattendue → message neutre, aucun détail technique pour le client")
    void unexpectedError_returns500WithoutDetails() throws Exception {
        when(listingService.createVehicleListing(any()))
                .thenThrow(new RuntimeException("SQL secret : SELECT * FROM users"));

        mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(VALID_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.title").value("Erreur interne"))
                .andExpect(content().string(not(containsString("secret"))));
    }
}
