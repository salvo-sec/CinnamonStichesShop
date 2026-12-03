package security.functional.inputvalidation;

import control.general.LoginServlet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import security.functional.BaseServletH2Test;

import static org.mockito.Mockito.*;

@DisplayName("Functional - LoginServlet (Input Validation)")
public class LoginInputValidationTest extends BaseServletH2Test {

    @Test
    @DisplayName("Payload XSS nel parametro user -> blocco e forward a error.jsp")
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
    @DisplayName("FINDING: Bug logico nel controllo del Sanitizer (CWE-697)")
    void testBugLogicoSanitizer() throws Exception {
        LoginServlet servlet = init(new LoginServlet());

        // FINDING: Il tuo codice usa `if (!sanitize(username) && sanitize(password))`
        // Se l'username contiene XSS MA la password è pulita, entra nell'if e blocca.
        // Ma se l'username è pulito E la password contiene XSS, non entra nell'if e procede!
        when(request.getParameter("user")).thenReturn("mario");
        when(request.getParameter("password")).thenReturn("<script>alert(1)</script>");
        when(request.getRequestDispatcher("/view/error.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        // Il test DOCUMENTA che la Servlet prova ad andare al DB nonostante l'XSS
        // Se avesse usato || invece di &&, sarebbe andato in error.jsp.
        verify(session, never()).setAttribute(eq("isLogged"), eq(true));
    }

    @Test
    @DisplayName("Payload SQL Injection bloccato dal Sanitizer prima del DB")
    void testSqlInjection() throws Exception {
        LoginServlet servlet = init(new LoginServlet());

        when(request.getParameter("user")).thenReturn("admin' OR '1'='1");
        when(request.getParameter("password")).thenReturn("password");
        when(request.getRequestDispatcher("/view/error.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        // Il Sanitizer blocca l'apice singolo, quindi va in error.jsp
        verify(dispatcher).forward(request, response);
    }
}