package security.functional.authorization;

import control.Utente.RegistraUtenteServlet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import security.functional.BaseServletH2Test;

import static org.mockito.Mockito.*;

@DisplayName("Functional - RegistraUtenteServlet (Authorization & Input Validation)")
public class RegistraUtenteServletH2Test extends BaseServletH2Test {

    private void setParametriBase() {
        when(request.getParameter("nome")).thenReturn("Mario");
        when(request.getParameter("cognome")).thenReturn("Rossi");
        when(request.getParameter("user")).thenReturn("mario_test");
        when(request.getParameter("email")).thenReturn("mario@test.com");
        when(request.getParameter("password")).thenReturn("Password123");
        when(request.getParameter("via")).thenReturn("Via Roma");
        when(request.getParameter("cap")).thenReturn("00100");
        when(request.getParameter("city")).thenReturn("Roma");
    }

    @Test
    @DisplayName("Registrazione fallita - Input contiene XSS nel nome")
    void testRegistrazioneBloccataPerXSS() throws Exception {
        RegistraUtenteServlet servlet = init(new RegistraUtenteServlet());
        setParametriBase();
        when(request.getParameter("nome")).thenReturn("<script>alert(1)</script>"); // XSS

        when(request.getRequestDispatcher("/view/error.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(dispatcher).forward(request, response);
        verify(session, never()).setAttribute(eq("isLogged"), eq(true));
    }

    @Test
    @DisplayName("Registrazione successo - Salva nel DB H2 e imposta sessione")
    void testRegistrazioneSuccesso() throws Exception {
        RegistraUtenteServlet servlet = init(new RegistraUtenteServlet());
        setParametriBase();

        when(request.getSession()).thenReturn(session);
        when(request.getRequestDispatcher("/view/index.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(session).setAttribute(eq("isLogged"), eq(true));
        verify(session).setAttribute(eq("user"), any());
        verify(dispatcher).forward(request, response);
    }
}