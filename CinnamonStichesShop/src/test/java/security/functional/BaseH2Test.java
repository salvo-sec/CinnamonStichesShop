package security.functional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public abstract class BaseH2Test {
    protected Connection connection;
    protected static final String H2_URL =
            "jdbc:h2:mem:testdb;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";

    @BeforeEach
    public void setUpDatabase() throws Exception {
        connection = DriverManager.getConnection(H2_URL, "sa", "");

        try (Statement stmt = connection.createStatement()) {
            // Tabella Utente (dal tuo UtenteDAO)
            stmt.execute("DROP TABLE IF EXISTS utente");
            stmt.execute("CREATE TABLE utente (" +
                    "cod_ut INT PRIMARY KEY AUTO_INCREMENT, " +
                    "nome VARCHAR(100), " +
                    "cognome VARCHAR(100), " +
                    "email VARCHAR(100), " +
                    "pass VARCHAR(255), " +
                    "via VARCHAR(100), " +
                    "cap VARCHAR(10), " +
                    "citta VARCHAR(100), " +
                    "username VARCHAR(100), " +
                    "isAdmin BOOLEAN DEFAULT FALSE)");

            // Tabella Prodotto (dal tuo ProdottoDAO)
            stmt.execute("DROP TABLE IF EXISTS prodotto");
            stmt.execute("CREATE TABLE prodotto (" +
                    "codice INT PRIMARY KEY AUTO_INCREMENT, " +
                    "costo FLOAT, " +
                    "descrizione VARCHAR(255), " +
                    "nome VARCHAR(100), " +
                    "immagine VARCHAR(255), " +
                    "categoria INT, " +
                    "isDisponibile BOOLEAN DEFAULT TRUE)");

            // Tabella Ordine (dal tuo OrdineDAO)
            stmt.execute("DROP TABLE IF EXISTS ordine");
            stmt.execute("CREATE TABLE ordine (" +
                    "codice INT PRIMARY KEY AUTO_INCREMENT, " +
                    "data DATE, " +
                    "stato VARCHAR(50), " +
                    "quantità INT, " +
                    "tot FLOAT, " +
                    "utente_cod INT, " +
                    "ind_spedizione VARCHAR(255))");

            // Tabella Contiene (dal tuo OrdineDAO)
            stmt.execute("DROP TABLE IF EXISTS contiene");
            stmt.execute("CREATE TABLE contiene (" +
                    "codiceOrdine INT, " +
                    "idProdotto INT, " +
                    "quantità INT)");

            // Tabella Preferiti (dal tuo PreferitiDAO)
            stmt.execute("DROP TABLE IF EXISTS preferiti");
            stmt.execute("CREATE TABLE preferiti (" +
                    "idUtente INT, " +
                    "idProdotto INT)");
        }
    }

    @AfterEach
    public void tearDownDatabase() throws Exception {
        if (connection != null) {
            connection.close();
        }
    }

    protected void executeSql(String sql) throws Exception {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
        }
    }
}