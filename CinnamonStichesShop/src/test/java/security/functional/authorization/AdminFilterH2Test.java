package security.functional.authorization;

import control.general.AdminFilter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import security.functional.BaseServletH2Test;

import javax.servlet.FilterChain;

import static org.mockito.Mockito.*;

@DisplayName("Functional - AdminFilter (RBAC)")
public class AdminFilterH2Test extends BaseServletH2Test {

    @Test
    @DisplayName("Sessione mancante -> blocco e forward a error.jsp")
    void testSessioneNull() throws Exception {
        AdminFilter filter = new AdminFilter();
        FilterChain chain = mock(FilterChain.class);

        when(request.getSession(false)).thenReturn(null);
        when(request.getRequestDispatcher("/view/error.jsp")).thenReturn(dispatcher);

        filter.doFilter(request, response, chain);

        verify(chain, never()).doFilter(request, response);
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("Utente non admin -> blocco e forward a error.jsp")
    void testUtenteNonAdmin() throws Exception {
        AdminFilter filter = new AdminFilter();
        FilterChain chain = mock(FilterChain.class);

        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("isAdmin")).thenReturn(false);
        when(request.getRequestDispatcher("/view/error.jsp")).thenReturn(dispatcher);

        filter.doFilter(request, response, chain);

        verify(chain, never()).doFilter(request, response);
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("Utente admin -> accesso consentito (chain.doFilter)")
    void testUtenteAdmin() throws Exception {
        AdminFilter filter = new AdminFilter();
        FilterChain chain = mock(FilterChain.class);

        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("isAdmin")).thenReturn(true);

        filter.doFilter(request, response, chain);

        verify(chain, times(1)).doFilter(request, response);
    }
}