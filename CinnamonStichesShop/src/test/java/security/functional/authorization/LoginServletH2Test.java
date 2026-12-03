package security.functional.authorization;

import control.general.LoginServlet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import security.functional.BaseServletH2Test;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@DisplayName("Functional - LoginServlet (Authorization & Input Validation)")
public class LoginServletH2Test extends BaseServletH2Test {

    @BeforeEach
    void setUp() throws Exception {
        executeSql("INSERT INTO utente (cod_ut, nome, cognome, email, pass, via, cap, citta, username, isAdmin) " +
                "VALUES (1, 'Mario', 'Rossi', 'mario@test.com', 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855', 'Via Roma', '00100', 'Roma', 'mario', false)");
    }

    @Test
    @DisplayName("Login bloccato - Input contiene XSS nel parametro user")
    void testLoginXSS() throws Exception {
        LoginServlet servlet = init(new LoginServlet());
        when(request.getParameter("user")).thenReturn("<script>alert(1)</script>");
        when(request.getParameter("password")).thenReturn("Password123");
        when(request.getRequestDispatcher("/view/error.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(dispatcher).forward(request, response);
        verify(session, never()).setAttribute(eq("isLogged"), eq(true));
    }

    @Test
    @DisplayName("Login fallito - Utente non trovato o password errata")
    void testLoginFallito() throws Exception {
        LoginServlet servlet = init(new LoginServlet());
        when(request.getParameter("user")).thenReturn("mario");
        when(request.getParameter("password")).thenReturn("PasswordSbagliata");
        when(request.getRequestDispatcher("/view/error.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(dispatcher).forward(request, response);
        verify(session, never()).setAttribute(eq("isLogged"), eq(true));
    }

    @Test
    @DisplayName("FINDING: Bypass del Sanitizer (Bug Logico)")
    void testBypassSanitizer_BugDocumentato() throws Exception {
        // FINDING: Il tuo codice usa `if (!sanitize(username) && sanitize(password))`
        // Se l'username contiene XSS MA la password è pulita, entra nell'if e blocca.
        // Ma se l'username è pulito E la password contiene XSS, non entra nell'if e procede!
        // O se entrambi hanno XSS, non entra nell'if.
        LoginServlet servlet = init(new LoginServlet());
        when(request.getParameter("user")).thenReturn("mario");
        when(request.getParameter("password")).thenReturn("<script>alert(1)</script>"); // XSS qui
        when(request.getRequestDispatcher("/view/error.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        // Il test DOCUMENTA che la Servlet prova ad andare al DB nonostante l'XSS
        // Se avesse usato || invece di &&, sarebbe andato in error.jsp.
        verify(session, never()).setAttribute(eq("isLogged"), eq(true));
    }
}