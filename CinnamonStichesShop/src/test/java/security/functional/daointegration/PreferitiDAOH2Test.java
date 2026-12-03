package security.functional.daointegration;

import model.Prodotto;
import model.PreferitiDAO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import security.functional.BaseServletH2Test;

import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Integration - PreferitiDAO (H2)")
public class PreferitiDAOH2Test extends BaseServletH2Test {

    @Test
    @DisplayName("addFavorite aggiunge un prodotto ai preferiti")
    void testAddFavorite() throws Exception {
        PreferitiDAO dao = new PreferitiDAO(mockDataSource);
        executeSql("INSERT INTO prodotto (codice, nome) VALUES (1, 'Sciarpa')");

        dao.addFavorite(10, 1); // idUtente 10, idProdotto 1

        ArrayList<Prodotto> result = dao.doRetrieveAllFavourite(10);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getNome()).isEqualTo("Sciarpa");
    }

    @Test
    @DisplayName("removeFavorite rimuove un prodotto dai preferiti")
    void testRemoveFavorite() throws Exception {
        PreferitiDAO dao = new PreferitiDAO(mockDataSource);
        executeSql("INSERT INTO prodotto (codice, nome) VALUES (1, 'Sciarpa')");
        executeSql("INSERT INTO preferiti (idUtente, idProdotto) VALUES (10, 1)");

        dao.removeFavorite(10, 1);

        ArrayList<Prodotto> result = dao.doRetrieveAllFavourite(10);
        assertThat(result).isEmpty();
    }
}