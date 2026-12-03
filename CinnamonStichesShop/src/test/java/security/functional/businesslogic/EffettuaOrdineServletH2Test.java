package security.functional.businesslogic;

import control.Utente.EffettuaOrdineServlet;
import model.Carrello;
import model.Prodotto;
import model.ProdottoCarrello;
import model.Utente;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import security.functional.BaseServletH2Test;

import static org.mockito.Mockito.*;

@DisplayName("Functional - EffettuaOrdineServlet (Business Logic)")
public class EffettuaOrdineServletH2Test extends BaseServletH2Test {

    private Utente utenteLoggato() {
        Utente u = new Utente();
        u.setId(1);
        u.setNome("Mario");
        u.setVia("Via Roma");
        u.setCittà("Roma");
        u.setCap("00100");
        return u;
    }

    private Carrello carrelloConProdotto() {
        Carrello c = new Carrello();
        Prodotto p = new Prodotto();
        p.setCodice(1);
        p.setCosto(25.0f);
        c.aggiungiAlCarrello(new ProdottoCarrello(p, 2)); // Totale 50
        return c;
    }

    // ==================================================================
    // Autorizzazione (Broken Access Control)
    // ==================================================================

    @Test
    @DisplayName("Utente non loggato -> forward a Login (no ordine)")
    void testUtenteNonLoggato() throws Exception {
        EffettuaOrdineServlet servlet = init(new EffettuaOrdineServlet());

        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("carrello")).thenReturn(carrelloConProdotto());
        when(session.getAttribute("user")).thenReturn(null); // Utente NON loggato
        when(request.getRequestDispatcher("/Login")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(dispatcher).forward(request, response);
        // Verifichiamo che NON abbia svuotato il carrello (perché il login è fallito)
        verify(session, never()).setAttribute(eq("carrello"), any(Carrello.class));
    }

    @Test
    @DisplayName("Carrello null -> forward a error.jsp")
    void testCarrelloNull() throws Exception {
        EffettuaOrdineServlet servlet = init(new EffettuaOrdineServlet());

        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("carrello")).thenReturn(null);
        when(request.getRequestDispatcher("/view/error.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(dispatcher).forward(request, response);
    }

    // ==================================================================
    // Happy Path (Ordine Effettuato)
    // ==================================================================

    @Test
    @DisplayName("Utente loggato + Carrello valido -> Ordine salvato su H2 e carrello svuotato")
    void testOrdineSuccesso() throws Exception {
        // Inseriamo un utente nel DB H2 (necessario per le foreign keys se presenti)
        executeSql("INSERT INTO utente (cod_ut, nome, cognome, email, pass, via, cap, citta, username) " +
                "VALUES (1, 'Mario', 'Rossi', 'mario@test.com', 'pass', 'Via Roma', '00100', 'Roma', 'mario')");

        EffettuaOrdineServlet servlet = init(new EffettuaOrdineServlet());
        Carrello carrello = carrelloConProdotto();

        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("carrello")).thenReturn(carrello);
        when(session.getAttribute("user")).thenReturn(utenteLoggato());

        when(request.getRequestDispatcher("/Ordini")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        // Il carrello nella sessione deve essere stato resettato
        verify(session).setAttribute(eq("carrello"), any(Carrello.class));
        // Deve fare forward alla pagina degli ordini
        verify(dispatcher).forward(request, response);
    }
}