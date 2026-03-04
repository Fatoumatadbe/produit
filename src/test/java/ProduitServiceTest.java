import isep.sn.boutique.produit_api.entity.Produit;
import isep.sn.boutique.produit_api.repository.ProduitRepository;
import isep.sn.boutique.produit_api.service.ProduitService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ProduitServiceTest {

    @Mock
    private ProduitRepository produitRepository;

    @InjectMocks
    private ProduitService produitService;

    private Produit produit1;
    private Produit produit2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        produit1 = Produit.builder()
                .id(1L)
                .nom("Produit A")
                .description("Description A")
                .prixUnitaire(10.0)
                .build();

        produit2 = Produit.builder()
                .id(2L)
                .nom("Produit B")
                .description("Description B")
                .prixUnitaire(15.0)
                .build();
    }

    @Test
    void testCreateProduit() {
        when(produitRepository.save(produit1)).thenReturn(produit1);

        Produit created = produitService.createProduit(produit1);
        assertNotNull(created);
        assertEquals(produit1.getNom(), created.getNom());
        verify(produitRepository, times(1)).save(produit1);
    }

    @Test
    void testGetAllProduits() {
        when(produitRepository.findAll()).thenReturn(Arrays.asList(produit1, produit2));

        List<Produit> produits = produitService.getAllProduits();
        assertEquals(2, produits.size());
        assertTrue(produits.contains(produit1));
        verify(produitRepository, times(1)).findAll();
    }

    @Test
    void testGetProduitByIdFound() {
        when(produitRepository.findById(1L)).thenReturn(Optional.of(produit1));

        Optional<Produit> produit = produitService.getProduitById(1L);
        assertTrue(produit.isPresent());
        assertEquals("Produit A", produit.get().getNom());
        verify(produitRepository, times(1)).findById(1L);
    }

    @Test
    void testGetProduitByIdNotFound() {
        when(produitRepository.findById(3L)).thenReturn(Optional.empty());

        Optional<Produit> produit = produitService.getProduitById(3L);
        assertFalse(produit.isPresent());
        verify(produitRepository, times(1)).findById(3L);
    }

    @Test
    void testUpdateProduit() {
        Produit updateDetails = Produit.builder()
                .nom("Produit A Updated")
                .description("Nouvelle description")
                .prixUnitaire(20.0)
                .build();

        when(produitRepository.findById(1L)).thenReturn(Optional.of(produit1));
        when(produitRepository.save(any(Produit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Produit updated = produitService.updateProduit(1L, updateDetails);
        assertEquals("Produit A Updated", updated.getNom());
        assertEquals(20.0, updated.getPrixUnitaire());
        verify(produitRepository, times(1)).findById(1L);
        verify(produitRepository, times(1)).save(updated);
    }

    @Test
    void testUpdateProduitNotFound() {
        Produit updateDetails = Produit.builder()
                .nom("Produit Inexistant")
                .description("Desc")
                .prixUnitaire(30.0)
                .build();

        when(produitRepository.findById(5L)).thenReturn(Optional.empty());

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
            produitService.updateProduit(5L, updateDetails);
        });

        assertEquals("Produit non trouvé avec id 5", thrown.getMessage());
        verify(produitRepository, times(1)).findById(5L);
        verify(produitRepository, never()).save(any());
    }

    @Test
    void testDeleteProduit() {
        doNothing().when(produitRepository).deleteById(1L);

        produitService.deleteProduit(1L);
        verify(produitRepository, times(1)).deleteById(1L);
    }
}
