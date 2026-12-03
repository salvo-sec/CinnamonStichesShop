package security.functional.businesslogic;

import control.general.VerificaCarrelloServlet;
import model.Carrello;
import model.Prodotto;
import model.ProdottoCarrello;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import security.functional.BaseServletH2Test;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@DisplayName("Functional - VerificaCarrelloServlet (Business Logic)")
public class VerificaCarrelloServletH2Test extends BaseServletH2Test {

    @Test
    @DisplayName("Tutti i prodotti sono disponibili -> JSON con check:true")
    void testProdottiDisponibili() throws Exception {
        // Inseriamo un prodotto disponibile nel DB
        executeSql("INSERT INTO prodotto (codice, nome, costo, descrizione, categoria, isDisponibile) " +
                "VALUES (1, 'Sciarpa', 20.0, 'Lana', 1, true)");

        VerificaCarrelloServlet servlet = init(new VerificaCarrelloServlet());

        // Prepariamo il carrello con quel prodotto
        Prodotto p = new Prodotto();
        p.setCodice(1);
        Carrello c = new Carrello();
        c.aggiungiAlCarrello(new ProdottoCarrello(p, 1));

        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("carrello")).thenReturn(c);

        // Prepariamo il writer per catturare il JSON
        StringWriter stringWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(stringWriter);
        when(response.getWriter()).thenReturn(writer);

        servlet.doPost(request, response);

        // Verifichiamo che il JSON contenga "check":true
        String jsonOutput = stringWriter.toString();
        assertTrue(jsonOutput.contains("\"check\":true"));
    }

    @Test
    @DisplayName("Prodotto non più disponibile -> JSON con check:false")
    void testProdottoNonDisponibile() throws Exception {
        // DB vuoto (il prodotto è stato eliminato dal catalogo)

        VerificaCarrelloServlet servlet = init(new VerificaCarrelloServlet());

        Prodotto p = new Prodotto();
        p.setCodice(99); // Prodotto fantasma
        Carrello c = new Carrello();
        c.aggiungiAlCarrello(new ProdottoCarrello(p, 1));

        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("carrello")).thenReturn(c);

        StringWriter stringWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(stringWriter);
        when(response.getWriter()).thenReturn(writer);

        servlet.doPost(request, response);

        String jsonOutput = stringWriter.toString();
        assertTrue(jsonOutput.contains("\"check\":false"));
    }
}