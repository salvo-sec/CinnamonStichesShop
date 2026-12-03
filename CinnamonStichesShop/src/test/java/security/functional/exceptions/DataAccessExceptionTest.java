package security.functional.exceptions;

import control.Prodotto.CatalogoServlet;
import control.general.LoginServlet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import security.functional.BaseServletH2Test;

import java.sql.SQLException;

import static org.mockito.Mockito.*;

@DisplayName("Exception Handling - Database Crash (SQLException)")
public class DataAccessExceptionTest extends BaseServletH2Test {

    @Test
    @DisplayName("CatalogoServlet: il DB crasha -> mostra error.jsp o pagina vuota (no 500 non gestito)")
    void testDatabaseCrashCatalogo() throws Exception {
        CatalogoServlet servlet = init(new CatalogoServlet());

        // Simuliamo il crash del DB
        when(mockDataSource.getConnection()).thenThrow(new SQLException("DB Connection Lost"));
        when(request.getRequestDispatcher("/view/catalogo.jsp")).thenReturn(dispatcher);

        servlet.doGet(request, response);

        verify(dispatcher).forward(request, response);
    }

    @Test
    @DisplayName("LoginServlet: il DB crasha -> mostra error.jsp con messaggio generico")
    void testDatabaseCrashLogin() throws Exception {
        LoginServlet servlet = init(new LoginServlet());

        when(request.getParameter("user")).thenReturn("mario");
        when(request.getParameter("password")).thenReturn("password");

        when(mockDataSource.getConnection()).thenThrow(new SQLException("DB Connection Lost"));
        when(request.getRequestDispatcher("/view/error.jsp")).thenReturn(dispatcher);

        servlet.doPost(request, response);

        // La Servlet cattura l'eccezione e mostra la pagina d'errore (no 500)
        verify(dispatcher).forward(request, response);
        verify(request).setAttribute(eq("errorMessage"), anyString());
    }
}