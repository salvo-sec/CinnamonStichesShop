package security.functional.authorization;

import control.Admin.ModificaProdottoServlet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import security.functional.BaseServletH2Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@DisplayName("Functional - ModificaProdottoServlet (Admin Actions)")
public class ModificaProdottoServletH2Test extends BaseServletH2Test {

    @Test
    @DisplayName("Azione 'delete' -> elimina e forward a amministraProdotti.jsp")
    void testAzioneDelete() throws Exception {
        executeSql("INSERT INTO prodotto (codice, nome, costo, descrizione, categoria, isDisponibile) VALUES (1, 'Sciarpa', 20.0, 'Lana', 1, true)");

        ModificaProdottoServlet servlet = init(new ModificaProdottoServlet());
        when(request.getParameter("azioneAdmin")).thenReturn("delete");
        when(request.getParameter("codice")).thenReturn("1");
        when(request.getRequestDispatcher("/view/amministraProdotti.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(request).setAttribute(eq("prodotti"), any());
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("Azione 'update' -> carica prodotto e forward a modificaProdotto.jsp")
    void testAzioneUpdate() throws Exception {
        executeSql("INSERT INTO prodotto (codice, nome, costo, descrizione, categoria, isDisponibile) VALUES (1, 'Sciarpa', 20.0, 'Lana', 1, true)");

        ModificaProdottoServlet servlet = init(new ModificaProdottoServlet());
        when(request.getParameter("azioneAdmin")).thenReturn("update");
        when(request.getParameter("codice")).thenReturn("1");
        when(request.getRequestDispatcher("/view/modificaProdotto.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(request).setAttribute(eq("prodotto"), any());
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("FINDING: Azione null causa NullPointerException (Bug)")
    void testAzioneNull_BugDocumentato() throws Exception{
        ModificaProdottoServlet servlet = init(new ModificaProdottoServlet());
        when(request.getParameter("azioneAdmin")).thenReturn(null); // Null!

        // Il tuo codice fa if(azione.equals("update")), andando in crash se azione è null
        assertThatThrownBy(() -> servlet.doPost(request, response))
                .isInstanceOf(NullPointerException.class);
    }
}