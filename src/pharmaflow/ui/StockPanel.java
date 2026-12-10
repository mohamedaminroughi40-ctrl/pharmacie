package pharmaflow.ui;

import pharmaflow.dao.FournisseurDAO;
import pharmaflow.dao.MedicamentDAO;
import pharmaflow.dao.StockDAO;
import pharmaflow.model.Fournisseur;
import pharmaflow.model.Medicament;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;

/** Etat des stocks (F15, F19) et enregistrement d'un approvisionnement (F18). */
final class StockPanel extends JPanel implements Refreshable {

    private final MedicamentDAO medicaments = new MedicamentDAO();
    private final FournisseurDAO fournisseurs = new FournisseurDAO();
    private final StockDAO stock = new StockDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Médicament", "Quantité", "Seuil min.", "État"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JCheckBox lowOnly = new JCheckBox("Afficher uniquement le stock faible");
    private final JComboBox<Fournisseur> supplierBox = new JComboBox<>();
    private final JComboBox<Medicament> medBox = new JComboBox<>();
    private final JSpinner qtySpinner = new JSpinner(new SpinnerNumberModel(10, 1, 100000, 1));

    StockPanel() {
        super(new BorderLayout(0, 10));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        Ui.styleTable(table);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                boolean bad = !"Normal".equals(model.getValueAt(row, 4));
                c.setForeground(!selected && bad ? Theme.ERROR : Theme.TEXT);
                return c;
            }
        });
        lowOnly.setFont(Theme.LABEL);
        lowOnly.setOpaque(false);
        lowOnly.addActionListener(e -> reloadTable());

        Ui.render(supplierBox, Fournisseur::nom);
        Ui.render(medBox, m -> m.nom() + " (stock : " + m.quantite() + ")");
        qtySpinner.setFont(Theme.FIELD);
        var register = Ui.button("Enregistrer l'approvisionnement", true);
        register.addActionListener(e -> approvisionner());

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createTitledBorder("Approvisionnement auprès d'un fournisseur"));
        form.add(Ui.label("Fournisseur :"));
        form.add(supplierBox);
        form.add(Ui.label("Médicament :"));
        form.add(medBox);
        form.add(Ui.label("Quantité reçue :"));
        form.add(qtySpinner);
        form.add(register);

        JPanel north = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        north.setOpaque(false);
        north.add(lowOnly);

        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(form, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        reloadTable();
        Ui.attempt(this, () -> {
            supplierBox.removeAllItems();
            for (Fournisseur f : fournisseurs.search("")) supplierBox.addItem(f);
            medBox.removeAllItems();
            for (Medicament m : medicaments.search("")) medBox.addItem(m);
        });
    }

    private void reloadTable() {
        Ui.attempt(this, () -> {
            model.setRowCount(0);
            for (Medicament m : medicaments.search("")) {
                String state = m.quantite() == 0 ? "Rupture" : m.isStockFaible() ? "Faible" : "Normal";
                if (lowOnly.isSelected() && state.equals("Normal")) continue;
                model.addRow(new Object[]{m.id(), m.nom(), m.quantite(), m.seuil(), state});
            }
        });
    }

    private void approvisionner() {
        Fournisseur f = (Fournisseur) supplierBox.getSelectedItem();
        Medicament m = (Medicament) medBox.getSelectedItem();
        if (f == null || m == null) {
            Ui.error(this, "Il faut au moins un fournisseur et un médicament enregistrés.");
            return;
        }
        int qty = (Integer) qtySpinner.getValue();
        if (Ui.attempt(this, () -> stock.approvisionner(f.id(), m.id(), qty))) {
            Ui.info(this, "Stock mis à jour : +" + qty + " pour « " + m.nom() + " ».");
            refresh();
        }
    }
}
