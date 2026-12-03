package security.functional.inputvalidation;

import control.Utente.RegistraUtenteServlet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import security.functional.BaseServletH2Test;

import static org.mockito.Mockito.*;

@DisplayName("Functional - RegistraUtenteServlet (Input Validation)")
public class RegistrazioneInputValidationTest extends BaseServletH2Test {

    @Test
    @DisplayName("Payload XSS nel nome -> blocco e forward a error.jsp")
    void testRegistrazioneXSS() throws Exception {
        RegistraUtenteServlet servlet = init(new RegistraUtenteServlet());

        when(request.getParameter("nome")).thenReturn("<script>alert(1)</script>");
        when(request.getParameter("cognome")).thenReturn("Rossi");
        when(request.getParameter("user")).thenReturn("mario");
        when(request.getParameter("email")).thenReturn("mario@test.it");
        when(request.getParameter("password")).thenReturn("Password123");
        when(request.getParameter("via")).thenReturn("Via Roma");
        when(request.getParameter("cap")).thenReturn("00100");
        when(request.getParameter("city")).thenReturn("Roma");

        when(request.getRequestDispatcher("/view/error.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(dispatcher).forward(request, response);
        verify(session, never()).setAttribute(eq("isLogged"), eq(true));
    }

    @Test
    @DisplayName("Caratteri speciali nel CAP -> blocco e forward a error.jsp")
    void testCapNonValido() throws Exception {
        RegistraUtenteServlet servlet = init(new RegistraUtenteServlet());

        when(request.getParameter("nome")).thenReturn("Mario");
        when(request.getParameter("cognome")).thenReturn("Rossi");
        when(request.getParameter("user")).thenReturn("mario");
        when(request.getParameter("email")).thenReturn("mario@test.it");
        when(request.getParameter("password")).thenReturn("Password123");
        when(request.getParameter("via")).thenReturn("Via Roma");
        when(request.getParameter("cap")).thenReturn("00100' OR '1'='1"); // XSS/SQLi nel CAP
        when(request.getParameter("city")).thenReturn("Roma");

        when(request.getRequestDispatcher("/view/error.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(dispatcher).forward(request, response);
    }
}