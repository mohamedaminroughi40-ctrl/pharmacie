package pharmaflow.dao;

import pharmaflow.db.Tx;

import java.sql.PreparedStatement;

/** Approvisionnement : met a jour "stocker", "remplir" et "garantir" en une transaction. */
public class StockDAO {

    /** Le MCD prevoit plusieurs stocks ; l'application utilise le stock principal (id 1, cree par le script SQL). */
    public static final int DEFAULT_STOCK_ID = 1;

    /** RG-16 : la quantite fournie est > 0 et le stock augmente automatiquement. */
    public void approvisionner(int idFourn, int idMed, int quantite) throws java.sql.SQLException {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité fournie doit être strictement supérieure à zéro.");
        }
        Tx.run(cn -> {
            try (PreparedStatement ps = cn.prepareStatement(
                    "INSERT INTO stocker (id_stock, id_med, quantite_stock) VALUES (?,?,?) "
                  + "ON DUPLICATE KEY UPDATE quantite_stock = quantite_stock + ?")) {
                ps.setInt(1, DEFAULT_STOCK_ID);
                ps.setInt(2, idMed);
                ps.setInt(3, quantite);
                ps.setInt(4, quantite);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = cn.prepareStatement(
                    "INSERT INTO remplir (id_fourn, id_stock, quantite_fourn) VALUES (?,?,?) "
                  + "ON DUPLICATE KEY UPDATE quantite_fourn = quantite_fourn + ?")) {
                ps.setInt(1, idFourn);
                ps.setInt(2, DEFAULT_STOCK_ID);
                ps.setInt(3, quantite);
                ps.setInt(4, quantite);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = cn.prepareStatement(
                    "INSERT IGNORE INTO garantir (id_fourn, id_med) VALUES (?,?)")) {
                ps.setInt(1, idFourn);
                ps.setInt(2, idMed);
                ps.executeUpdate();
            }
            return null;
        });
    }
}
