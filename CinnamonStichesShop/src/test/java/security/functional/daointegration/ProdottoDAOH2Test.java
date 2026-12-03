package security.functional.daointegration;

import model.Prodotto;
import model.ProdottoDAO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import security.functional.BaseServletH2Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Integration - ProdottoDAO (H2)")
public class ProdottoDAOH2Test extends BaseServletH2Test {

    @Test
    @DisplayName("doSave inserisce un prodotto e ne genera l'ID")
    void testDoSave() throws Exception {
        ProdottoDAO dao = new ProdottoDAO(mockDataSource);
        Prodotto p = new Prodotto();
        p.setNome("Sciarpa");
        p.setCosto(20.0f);
        p.setDescrizione("Lana");
        p.setImmagine("img.jpg");

        dao.doSave(p);
        assertThat(p.getCodice()).isGreaterThan(0);
    }

    @Test
    @DisplayName("doRetrieveAll restituisce solo i prodotti disponibili")
    void testDoRetrieveAll() throws Exception {
        ProdottoDAO dao = new ProdottoDAO(mockDataSource);
        executeSql("INSERT INTO prodotto (codice, nome, isDisponibile) VALUES (1, 'Sciarpa', true)");
        executeSql("INSERT INTO prodotto (codice, nome, isDisponibile) VALUES (2, 'Cappello', false)");

        List<Prodotto> result = dao.doRetrieveAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getNome()).isEqualTo("Sciarpa");
    }

    @Test
    @DisplayName("doDelete (Soft Delete) imposta isDisponibile a false")
    void testDoDelete() throws Exception {
        ProdottoDAO dao = new ProdottoDAO(mockDataSource);
        executeSql("INSERT INTO prodotto (codice, nome, isDisponibile) VALUES (1, 'Sciarpa', true)");

        dao.doDelete(1);

        // Il prodotto non deve più apparire in doRetrieveAll (perché disponibile = false)
        List<Prodotto> result = dao.doRetrieveAll();
        assertThat(result).isEmpty();

        // Ma deve ancora esistere in doRetrieveAllSaleable (per l'admin)
        List<Prodotto> resultAdmin = dao.doRetrieveAllSaleable();
        assertThat(resultAdmin).hasSize(1);
        assertThat(resultAdmin.get(0).getIsDisp()).isFalse();
    }
}