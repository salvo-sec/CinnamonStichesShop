package model;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

import javax.sql.DataSource;

public class OrdineDAO {
	private DataSource ds = null;

	public OrdineDAO(DataSource ds) {
		this.ds = ds;
	}

	private Ordine mapOrdine(ResultSet rs, boolean includeStato) throws SQLException {
		Ordine ordine = new Ordine();
		ordine.setCodiceOrdine(rs.getInt("codice"));
		ordine.setData(rs.getDate("data").toLocalDate());
		if (includeStato) {
			ordine.setStato(rs.getString("stato"));
		}
		ordine.setIndirizzoSpedizione(rs.getString("ind_spedizione"));
		ordine.setQuantitàProdotti(rs.getInt("quantità"));
		ordine.setTot(rs.getFloat("tot"));
		ordine.setIdCliente(rs.getInt("utente_cod"));
		return ordine;
	}

	private Ordine fetchOrdineConProdotti(int codiceOrdine) {
		Ordine ordine = null;
		try (Connection connection = ds.getConnection();
			 PreparedStatement ps = connection.prepareStatement("SELECT * FROM ordine WHERE codice = ?")) {
			ps.setInt(1, codiceOrdine);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					ordine = mapOrdine(rs, false);
					try (PreparedStatement ps1 = connection
							.prepareStatement("SELECT idProdotto, quantità FROM Contiene WHERE codiceOrdine = ?")) {
						ps1.setInt(1, codiceOrdine);
						try (ResultSet rs1 = ps1.executeQuery()) {
							ProdottoDAO pDao = new ProdottoDAO(ds);
							while (rs1.next()) {
								Prodotto p = pDao.doRetrieveById(rs1.getInt("idProdotto"));
								ProdottoCarrello pc = new ProdottoCarrello(p, rs1.getInt("quantità"));
								ordine.aggiungiProdotto(pc);
							}
						}
					}
				} else {
					System.out.println("Ordine non trovato per il codice: " + codiceOrdine);
				}
			}
		} catch (Exception e) {
			System.out.println("Errore: " + e.getMessage());
		}
		return ordine;
	}

	public synchronized void doSave(Ordine o, Carrello carrello) throws SQLException {
		String insertOrdine = "INSERT INTO ordine (data, stato, quantità, tot, utente_cod, ind_spedizione) VALUES (curdate(), ?, ?, ?, ?, ?)";
		String insertContiene = "INSERT INTO Contiene (codiceOrdine, idProdotto, quantità) VALUES (?, ?, ?)";
		try (Connection connection = ds.getConnection();
			 PreparedStatement ps = connection.prepareStatement(insertOrdine, PreparedStatement.RETURN_GENERATED_KEYS)) {
			ps.setString(1, o.getStato());
			ps.setInt(2, carrello.getNumeroProdotti());
			ps.setFloat(3, carrello.getTotale());
			ps.setInt(4, o.getIdCliente());
			ps.setString(5, o.getIndirizzoSpedizione());

			if (ps.executeUpdate() != 1) {
				throw new SQLException("Errore INSERT INTO ordine");
			}

			int codiceOrdine;
			try (ResultSet rs = ps.getGeneratedKeys()) {
				if (rs.next()) {
					codiceOrdine = rs.getInt(1);
				} else {
					throw new SQLException("Errore nel recupero della chiave generata per ordine.");
				}
			}

			for (ProdottoCarrello p : carrello.getProdottiCarrello()) {
				try (PreparedStatement ps2 = connection.prepareStatement(insertContiene)) {
					ps2.setInt(1, codiceOrdine);
					ps2.setInt(2, p.getProdotto().getCodice());
					ps2.setInt(3, p.getQuantita());

					if (ps2.executeUpdate() != 1) {
						throw new SQLException("Errore INSERT INTO Contiene.");
					}
				}
			}

			carrello.setProdottiCarrello(new ArrayList<>());
		} catch (Exception e) {
			System.out.println("ErroreDao:" + e.getMessage());
		}
	}

	public synchronized ArrayList<Ordine> doRetrieveAll(String order) throws SQLException {
		ArrayList<Ordine> ordini = new ArrayList<>();
		String col = (order == null) ? "codice" : order;
		String sql = switch (col) {
			case "data" -> "SELECT * FROM ordine ORDER BY data";
			case "stato" -> "SELECT * FROM ordine ORDER BY stato";
			case "tot" -> "SELECT * FROM ordine ORDER BY tot";
			case "utente_cod" -> "SELECT * FROM ordine ORDER BY utente_cod";
			default -> "SELECT * FROM ordine ORDER BY codice";
		};
		try (Connection connection = ds.getConnection();
			 PreparedStatement ps = connection.prepareStatement(sql);
			 ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				ordini.add(mapOrdine(rs, true));
			}
		} catch (Exception e) {
			System.out.println("Errore DAO: " + e.getMessage());
		}
		return ordini;
	}

	public synchronized Ordine doRetriveByCodiceOrdine(int codice) throws SQLException {
		return fetchOrdineConProdotti(codice);
	}

	public synchronized ArrayList<Ordine> doRetrieveByIdCliente(int idUtente) throws SQLException {
		ArrayList<Ordine> ordini = new ArrayList<>();
		try (Connection connection = ds.getConnection();
			 PreparedStatement ps = connection.prepareStatement("SELECT * FROM ordine WHERE utente_cod = ?")) {
			ps.setInt(1, idUtente);
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					Ordine ordine = mapOrdine(rs, false);
					Ordine dett = doRetrieveProdottiByCodiceOrdine(ordine.getCodiceOrdine());
					if (dett != null) {
						ordine.setProdotti(dett.getProdotti());
					}
					ordini.add(ordine);
				}
			}
		} catch (Exception e) {
			System.out.println("Errore: " + e.getMessage());
		}
		return ordini;
	}

	public Ordine doRetrieveProdottiByCodiceOrdine(int codiceOrdine) throws SQLException {
		return fetchOrdineConProdotti(codiceOrdine);
	}

	public synchronized ArrayList<Ordine> doRetrieveByDateRange(LocalDate date1, LocalDate date2) throws SQLException {
		ArrayList<Ordine> ordini = new ArrayList<>();
		try (Connection connection = ds.getConnection();
			 PreparedStatement ps = connection.prepareStatement("SELECT * FROM ordine WHERE data BETWEEN ? AND ?")) {
			ps.setDate(1, Date.valueOf(date1));
			ps.setDate(2, Date.valueOf(date2));
			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					ordini.add(mapOrdine(rs, true));
				}
			}
		} catch (Exception e) {
			System.out.println("Errore DAO: " + e.getMessage());
		}
		return ordini;
	}
}