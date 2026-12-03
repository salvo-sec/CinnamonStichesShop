package security.functional.businesslogic;

import control.general.CarrelloServlet;
import model.Carrello;
import model.Prodotto;
import model.ProdottoCarrello;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import security.functional.BaseServletH2Test;

import static org.mockito.Mockito.*;

@DisplayName("Functional - CarrelloServlet (Business Logic)")
public class CarrelloServletH2Test extends BaseServletH2Test {

    private Carrello carrelloVuoto;

    @BeforeEach
    void setUpCart() {
        carrelloVuoto = new Carrello();
    }

    @Test
    @DisplayName("Azione 'delete' -> svuota il carrello e forward a carrelloView.jsp")
    void testSvuotaCarrello() throws Exception {
        CarrelloServlet servlet = init(new CarrelloServlet());

        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("carrello")).thenReturn(carrelloVuoto);
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getRequestDispatcher("/view/carrelloView.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        // Verifica che abbia creato un nuovo carrello vuoto
        verify(session, atLeastOnce()).setAttribute(eq("carrello"), any(Carrello.class));
        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("Azione sconosciuta -> forward a error.jsp")
    void testAzioneSconosciuta() throws Exception {
        CarrelloServlet servlet = init(new CarrelloServlet());

        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("carrello")).thenReturn(carrelloVuoto);
        when(request.getParameter("action")).thenReturn("hack_the_planet");
        when(request.getRequestDispatcher("/view/error.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("Azione 'add' con codice non numerico -> gestione eccezione e forward a error.jsp")
    void testAddCodiceNonNumerico() throws Exception {
        CarrelloServlet servlet = init(new CarrelloServlet());

        when(request.getSession()).thenReturn(session);
        when(session.getAttribute("carrello")).thenReturn(carrelloVuoto);
        when(request.getParameter("action")).thenReturn("add");
        when(request.getParameter("codice")).thenReturn("ID_INVALIDO"); // Non è un numero
        when(request.getRequestDispatcher("/view/error.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        // La Servlet cattura la NumberFormatException e va in errore
        verify(dispatcher).forward(request, response);
    }
}