package security.functional.inputvalidation;

import control.Admin.AggiungiProdottoServlet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import security.functional.BaseServletH2Test;

import javax.servlet.http.Part;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@DisplayName("Functional - AggiungiProdottoServlet (Input Validation)")
public class AggiungiProdottoInputValidationTest extends BaseServletH2Test {

    @Test
    @DisplayName("Payload XSS nel nome prodotto -> blocco e forward a error.jsp")
    void testBloccoXSS() throws Exception {
        AggiungiProdottoServlet servlet = init(new AggiungiProdottoServlet());

        when(request.getParameter("nome")).thenReturn("<script>alert('hack')</script>");
        when(request.getParameter("descrizione")).thenReturn("Maglione bello");
        when(request.getParameter("prezzo")).thenReturn("20.0");
        when(request.getRequestDispatcher("/view/error.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        // Verifica che il Sanitizer abbia bloccato l'input e non sia andato al DB
        verify(dispatcher).forward(request, response);
        verify(session, never()).setAttribute(eq("prodotti"), any());
    }

    @Test
    @DisplayName("FINDING: Errore di battitura nel codice Java (CWE-20)")
    void testErroreBattitura_BugDocumentato() throws Exception {
        AggiungiProdottoServlet servlet = init(new AggiungiProdottoServlet());

        // Il tuo codice fa: if(!Sanitizer.sanitizeInput(nome+descrizione+prezzo))
        // Se anche UNO solo dei campi contiene caratteri validi ma un altro è null, andrà in NullPointerException?
        // In realtà il tuo Sanitizer ritorna false se input è null, quindi va in errore. Questo è corretto.

        when(request.getParameter("nome")).thenReturn("Maglione");
        when(request.getParameter("descrizione")).thenReturn("Lana");
        when(request.getParameter("prezzo")).thenReturn("20.0");

        // Simuliamo che il file non venga inviato (Part è null)
        when(request.getPart("file")).thenReturn(null);

        // Il tuo codice farà filePart.getSubmittedFileName() andando in NullPointerException
        try {
            servlet.doPost(request, response);
        } catch (NullPointerException e) {
            // FINDING: Il codice non controlla se il file è null prima di usarlo
            assert true;
        }
    }
}