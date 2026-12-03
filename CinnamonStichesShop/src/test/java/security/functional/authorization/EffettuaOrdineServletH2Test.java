package security.functional.authorization;

import control.Utente.EffettuaOrdineServlet;
import model.Carrello;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import security.functional.BaseServletH2Test;

import static org.mockito.Mockito.*;

@DisplayName("Functional - EffettuaOrdineServlet (User Authorization)")
public class EffettuaOrdineServletH2Test extends BaseServletH2Test {

    @Test
    @DisplayName("Utente non loggato -> redirect al Login")
    void testUtenteNonLoggato() throws Exception {
        EffettuaOrdineServlet servlet = init(new EffettuaOrdineServlet());

        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("carrello")).thenReturn(new Carrello());
        when(session.getAttribute("user")).thenReturn(null); // Non loggato
        when(request.getRequestDispatcher("/Login")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(dispatcher).forward(request, response);
        verify(session, never()).setAttribute(eq("carrello"), any());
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
}