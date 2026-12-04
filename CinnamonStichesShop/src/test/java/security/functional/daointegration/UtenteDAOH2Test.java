package security.functional.daointegration;

import model.Utente;
import model.UtenteDAO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import security.functional.BaseServletH2Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Integration - UtenteDAO (H2 & PreparedStatement)")
public class UtenteDAOH2Test extends BaseServletH2Test {

    @Test
    @DisplayName("doSave inserisce un utente e genera l'ID")
    void testDoSave() throws Exception {
        UtenteDAO dao = new UtenteDAO(mockDataSource);
        Utente u = new Utente();
        u.setNome("Mario");
        u.setCognome("Rossi");
        u.setEmail("mario@test.com");
        u.setUsername("mario");
        u.setPassword("hash");
        u.setVia("Via Roma");
        u.setCap("00100");
        u.setCittà("Roma");

        dao.doSave(u);

        assertThat(u.getId()).isGreaterThan(0);
    }

    @Test
    @DisplayName("doRetrieveByUserPassword restituisce l'utente se le credenziali sono corrette")
    void testDoRetrieveByUserPassword() throws Exception {
        UtenteDAO dao = new UtenteDAO(mockDataSource);
        executeSql("INSERT INTO utente (cod_ut, nome, cognome, email, pass, via, cap, citta, username) " +
                "VALUES (1, 'Mario', 'Rossi', 'mario@test.com', 'hash123', 'Via', '00', 'Roma', 'mario')");

        Utente result = dao.doRetrieveByUserPassword("mario", "hash123");

        assertThat(result).isNotNull();
        assertThat(result.getNome()).isEqualTo("Mario");
    }

    @Test
    @DisplayName("FINDING: SQL Injection su doRetrieveByUserPassword è bloccata dal PreparedStatement")
    void testSqlInjectionPrevenuta() throws Exception {
        UtenteDAO dao = new UtenteDAO(mockDataSource);
        executeSql("INSERT INTO utente (cod_ut, nome, username, pass) VALUES (1, 'Mario', 'mario', 'hash123')");

        // Tentiamo di bypassare il login
        Utente result = dao.doRetrieveByUserPassword("mario' OR '1'='1", "qualsiasi");

        // Il PreparedStatement neutralizza l'attacco, restituendo null
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("checkingUser restituisce l'utente se esiste, null altrimenti")
    void testCheckingUser() throws Exception {
        UtenteDAO dao = new UtenteDAO(mockDataSource);
        executeSql("INSERT INTO utente (cod_ut, username) VALUES (1, 'mario')");

        assertThat(dao.checkingUser("mario")).isNotNull();
        assertThat(dao.checkingUser("luigi")).isNull();
    }
    @Test
    @DisplayName("doRetrieveAll ordina correttamente ed evita SQL Injection su colonne non valide")
    void testDoRetrieveAllOrdering() throws Exception {
        UtenteDAO dao = new UtenteDAO(mockDataSource);
        executeSql("INSERT INTO utente (cod_ut, nome, cognome, email, pass, via, cap, citta, username) " +
                "VALUES (1, 'Zoe', 'Bianchi', 'zoe@test.com', 'hash', 'Via 1', '00100', 'Roma', 'zoe')");
        executeSql("INSERT INTO utente (cod_ut, nome, cognome, email, pass, via, cap, citta, username) " +
                "VALUES (2, 'Anna', 'Rossi', 'anna@test.com', 'hash', 'Via 2', '00100', 'Roma', 'anna')");

        assertThat(dao.doRetrieveAll(null)).hasSize(2);
        assertThat(dao.doRetrieveAll("nome")).extracting(Utente::getNome).containsExactly("Anna", "Zoe");
        assertThat(dao.doRetrieveAll("cognome")).extracting(Utente::getCognome).containsExactly("Bianchi", "Rossi");
        assertThat(dao.doRetrieveAll("username")).extracting(Utente::getUsername).containsExactly("anna", "zoe");
        assertThat(dao.doRetrieveAll("email")).extracting(Utente::getEmail).containsExactly("anna@test.com", "zoe@test.com");
        assertThat(dao.doRetrieveAll("cod_ut; DROP TABLE utente--")).extracting(Utente::getId).containsExactly(1, 2);
    }
}