package isep.sn.boutique.produit_api;

import WitchMockUser.WithMockUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest  // test des contrôleurs seul
public class ProduitControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testGetProduitsAccessibleSansAuth() throws Exception {
        mockMvc.perform(get("/api/produits"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    public void testClientPeutAjouterProduit() throws Exception {
        String newProduitJson = """
            {
                "nom": "Produit Test",
                "description": "Test",
                "prixUnitaire": 10.0
            }
            """;

        mockMvc.perform(post("/api/produits")
                        .contentType("application/json")
                        .content(newProduitJson))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "MANAGER")
    public void testManagerPeutSupprimerProduit() throws Exception {
        mockMvc.perform(delete("/api/produits/1"))
                .andExpect(status().isNoContent());
    }
}
