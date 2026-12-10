package pharmaflow.ui;

import pharmaflow.model.Pharmacien;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Component;

/** Onglet "Ventes" : nouvelle vente + historique. */
final class VentesPanel extends JPanel implements Refreshable {

    private final JTabbedPane tabs = new JTabbedPane();

    VentesPanel(Pharmacien user) {
        super(new BorderLayout());
        tabs.addTab("Nouvelle vente", new NouvelleVentePanel(user));
        tabs.addTab("Historique", new HistoriquePanel());
        tabs.addChangeListener(e -> refresh());
        add(tabs, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        Component c = tabs.getSelectedComponent();
        if (c instanceof Refreshable r) r.refresh();
    }
}
