package security.functional;

import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.sql.DataSource;
import java.sql.DriverManager;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

public abstract class BaseServletH2Test extends security.functional.BaseH2Test {

    @Mock protected HttpServletRequest request;
    @Mock protected HttpServletResponse response;
    @Mock protected HttpSession session;
    @Mock protected RequestDispatcher dispatcher;
    @Mock protected ServletContext servletContext;
    @Mock protected ServletConfig servletConfig;
    @Mock protected DataSource mockDataSource;

    @BeforeEach
    public void setUpServlet() throws Exception {
        MockitoAnnotations.openMocks(this);

        when(request.getServletContext()).thenReturn(servletContext);
        when(servletContext.getAttribute("DataSource")).thenReturn(mockDataSource);
        when(servletConfig.getServletContext()).thenReturn(servletContext);
        when(mockDataSource.getConnection()).thenAnswer(inv ->
                DriverManager.getConnection(H2_URL, "sa", ""));
        when(servletContext.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        when(request.getSession()).thenReturn(session);
        when(request.getSession(false)).thenReturn(session);
    }

    /** Inizializza la servlet con il ServletConfig mockato. */
    protected <T extends HttpServlet> T init(T servlet) throws ServletException {
        servlet.init(servletConfig);
        return servlet;
    }
}