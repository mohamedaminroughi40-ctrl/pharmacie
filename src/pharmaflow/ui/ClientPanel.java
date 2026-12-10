package pharmaflow.ui;

import pharmaflow.dao.ClientDAO;
import pharmaflow.model.Client;

import java.util.ArrayList;
import java.util.List;

/** Gestion des clients (F11 a F14). */
final class ClientPanel extends CrudPanel {

    private final ClientDAO dao = new ClientDAO();

    ClientPanel() {
        super(new String[]{"ID", "Nom", "Prénom", "Email", "Téléphone", "Adresse"},
                Field.text("Nom"), Field.text("Prénom"), Field.text("Email"),
                Field.text("Téléphone"), Field.text("Adresse"));
    }

    @Override
    protected List<Object[]> fetch(String search) throws Exception {
        List<Object[]> rows = new ArrayList<>();
        for (Client c : dao.search(search)) {
            rows.add(new Object[]{c.id(), c.nom(), c.prenom(), c.email(), c.tele(), c.adresse()});
        }
        return rows;
    }

    @Override
    protected String validate(String[] v) {
        if (v[0].isEmpty() || v[1].isEmpty()) return "Le nom et le prénom du client sont obligatoires.";
        if (!v[2].isEmpty() && !v[2].contains("@")) return "L'adresse email n'est pas valide.";
        return null;
    }

    @Override
    protected void insert(String[] v) throws Exception {
        dao.insert(new Client(0, v[0], v[1], v[2], v[3], v[4]));
    }

    @Override
    protected void update(int id, String[] v) throws Exception {
        dao.update(id, new Client(id, v[0], v[1], v[2], v[3], v[4]));
    }

    @Override
    protected void delete(int id) throws Exception {
        dao.delete(id);
    }
}
