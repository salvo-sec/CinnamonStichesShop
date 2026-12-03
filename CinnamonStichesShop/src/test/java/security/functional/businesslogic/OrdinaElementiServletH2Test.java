package security.functional.businesslogic;

import control.Prodotto.OrdinaElementiServlet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import security.functional.BaseServletH2Test;

import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@DisplayName("Functional - OrdinaElementiServlet (Business Logic)")
public class OrdinaElementiServletH2Test extends BaseServletH2Test {

    @Test
    @DisplayName("Ordina per prezzo crescente -> JSON in ordine")
    void testOrdinaPrezzoCrescente() throws Exception {
        // Inseriamo due prodotti con prezzi diversi
        executeSql("INSERT INTO prodotto (codice, nome, costo, descrizione, categoria, isDisponibile) VALUES (1, 'Bello', 50.0, 'Desc', 1, true)");
        executeSql("INSERT INTO prodotto (codice, nome, costo, descrizione, categoria, isDisponibile) VALUES (2, 'Economico', 10.0, 'Desc', 1, true)");

        OrdinaElementiServlet servlet = init(new OrdinaElementiServlet());

        when(request.getParameter("ordine")).thenReturn("prezzocrescente");

        StringWriter stringWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(stringWriter);
        when(response.getWriter()).thenReturn(writer);

        servlet.doPost(request, response);

        String jsonOutput = stringWriter.toString();
        // L'economico (10.0) deve apparire prima del Bello (50.0) nel JSON
        int indexEconomico = jsonOutput.indexOf("Economico");
        int indexBello = jsonOutput.indexOf("Bello");

        assertTrue(indexEconomico < indexBello, "L'ordinamento per prezzo crescente non è corretto");
    }

    @Test
    @DisplayName("Ordine non valido -> restituisce lista non ordinata (default)")
    void testOrdineNonValido() throws Exception {
        executeSql("INSERT INTO prodotto (codice, nome, costo, descrizione, categoria, isDisponibile) VALUES (1, 'Bello', 50.0, 'Desc', 1, true)");

        OrdinaElementiServlet servlet = init(new OrdinaElementiServlet());

        when(request.getParameter("ordine")).thenReturn("xyz"); // Ordinamento inesistente

        StringWriter stringWriter = new StringWriter();
        PrintWriter writer = new PrintWriter(stringWriter);
        when(response.getWriter()).thenReturn(writer);

        servlet.doPost(request, response);

        // FINDING: Non viene lanciato un errore, ma viene restituito il JSON non ordinato (silent fail)
        String jsonOutput = stringWriter.toString();
        assertTrue(jsonOutput.contains("Bello"));
    }
}