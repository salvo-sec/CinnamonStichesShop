package security.functional.daointegration;

import model.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import security.functional.BaseServletH2Test;

import java.time.LocalDate;
import java.util.ArrayList;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Integration - OrdineDAO (H2)")
public class OrdineDAOH2Test extends BaseServletH2Test {

    @Test
    @DisplayName("doSave inserisce l'ordine e i prodotti nella tabella 'contiene'")
    void testDoSaveOrdine() throws Exception {
        OrdineDAO dao = new OrdineDAO(mockDataSource);
        executeSql("INSERT INTO utente (cod_ut) VALUES (1)");
        executeSql("INSERT INTO prodotto (codice) VALUES (10)");

        // Prepariamo il carrello
        Prodotto p = new Prodotto();
        p.setCodice(10);
        p.setCosto(25.0f);
        ProdottoCarrello pc = new ProdottoCarrello(p, 2);
        Carrello c = new Carrello();
        c.aggiungiAlCarrello(pc);

        Ordine o = new Ordine();
        o.setIdCliente(1);
        o.setStato("In Lavorazione");
        o.setIndirizzoSpedizione("Via Roma 1");
        o.setData(LocalDate.now());

        dao.doSave(o, c);

        // Verifichiamo che l'ordine esista nel DB
        assertThat(dao.doRetrieveAll(null)).hasSize(1);
        // Verifichiamo che i prodotti dell'ordine siano stati salvati
        assertThat(dao.doRetrieveProdottiByCodiceOrdine(1).getProdotti()).hasSize(1);
    }

    @Test
    @DisplayName("doRetrieveByIdCliente restituisce solo gli ordini di quel cliente")
    void testDoRetrieveByIdCliente() throws Exception {
        OrdineDAO dao = new OrdineDAO(mockDataSource);
        executeSql("INSERT INTO ordine (codice, utente_cod, data) VALUES (1, 1, '2026-01-01')");
        executeSql("INSERT INTO ordine (codice, utente_cod, data) VALUES (2, 2, '2026-01-01')");

        ArrayList<Ordine> result = dao.doRetrieveByIdCliente(1);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCodiceOrdine()).isEqualTo(1);
    }
}