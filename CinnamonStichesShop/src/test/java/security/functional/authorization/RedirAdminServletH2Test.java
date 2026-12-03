package security.functional.authorization;

import control.Admin.RedirAdminServlet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import security.functional.BaseServletH2Test;

import static org.mockito.Mockito.*;

@DisplayName("Functional - RedirAdminServlet (Admin Routing)")
public class RedirAdminServletH2Test extends BaseServletH2Test {

    @Test
    @DisplayName("Azione 'add' -> forward a aggiungiProdotto.jsp")
    void testAzioneAdd() throws Exception {
        RedirAdminServlet servlet = init(new RedirAdminServlet());
        when(request.getParameter("azioneAdmin")).thenReturn("add");
        when(request.getRequestDispatcher("/view/aggiungiProdotto.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("Azione 'showOrders' -> carica ordini e forward a ordiniAmministratore.jsp")
    void testAzioneShowOrders() throws Exception {
        RedirAdminServlet servlet = init(new RedirAdminServlet());
        when(request.getParameter("azioneAdmin")).thenReturn("showOrders");
        when(request.getRequestDispatcher("/view/ordiniAmministratore.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(request).setAttribute(eq("ordini"), any());
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("Azione 'showUsers' -> carica utenti e forward a amministraUtenti.jsp")
    void testAzioneShowUsers() throws Exception {
        RedirAdminServlet servlet = init(new RedirAdminServlet());
        when(request.getParameter("azioneAdmin")).thenReturn("showUsers");
        when(request.getRequestDispatcher("/view/amministraUtenti.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(request).setAttribute(eq("utenti"), any());
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("Azione null o default -> forward a amministrazione.jsp")
    void testAzioneNull() throws Exception {
        RedirAdminServlet servlet = init(new RedirAdminServlet());
        when(request.getParameter("azioneAdmin")).thenReturn(null);
        when(request.getRequestDispatcher("/view/amministrazione.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(dispatcher).forward(request, response);
    }
}