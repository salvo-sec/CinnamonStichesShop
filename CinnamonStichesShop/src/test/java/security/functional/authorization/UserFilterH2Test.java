package security.functional.authorization;

import control.general.UserFilter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import security.functional.BaseServletH2Test;

import javax.servlet.FilterChain;

import static org.mockito.Mockito.*;

@DisplayName("Functional - UserFilter (RBAC)")
public class UserFilterH2Test extends BaseServletH2Test {

    @Test
    @DisplayName("Sessione mancante -> blocco e forward a error.jsp")
    void testSessioneNull() throws Exception {
        UserFilter filter = new UserFilter();
        FilterChain chain = mock(FilterChain.class);

        when(request.getSession(false)).thenReturn(null);
        when(request.getRequestDispatcher("/view/error.jsp")).thenReturn(dispatcher);

        filter.doFilter(request, response, chain);

        verify(chain, never()).doFilter(request, response);
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("Utente non loggato (isLogged=false) -> blocco e forward a error.jsp")
    void testUtenteNonLoggato() throws Exception {
        UserFilter filter = new UserFilter();
        FilterChain chain = mock(FilterChain.class);

        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("isLogged")).thenReturn(false);
        when(request.getRequestDispatcher("/view/error.jsp")).thenReturn(dispatcher);

        filter.doFilter(request, response, chain);

        verify(chain, never()).doFilter(request, response);
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("Utente loggato (isLogged=true) -> accesso consentito")
    void testUtenteLoggato() throws Exception {
        UserFilter filter = new UserFilter();
        FilterChain chain = mock(FilterChain.class);

        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("isLogged")).thenReturn(true);

        filter.doFilter(request, response, chain);

        verify(chain, times(1)).doFilter(request, response);
    }
}