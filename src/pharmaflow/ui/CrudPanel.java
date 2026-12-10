package pharmaflow.ui;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * Ecran generique "liste + recherche + formulaire + Ajouter / Modifier / Supprimer".
 * Les ecrans Medicaments, Fournisseurs et Clients n'ont qu'a decrire leurs colonnes,
 * leurs champs et leurs requetes.
 * La premiere colonne du tableau est toujours l'identifiant ; la colonne i+1 correspond au champ i.
 */
abstract class CrudPanel extends JPanel implements Refreshable {

    /** Un champ du formulaire : texte libre ou liste de choix. */
    record Field(String label, boolean choice) {
        static Field text(String label) { return new Field(label, false); }
        static Field choice(String label) { return new Field(label, true); }
    }

    protected final DefaultTableModel model;
    protected final JTable table = new JTable();
    protected final JPanel extraButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));

    private final JTextField searchField = Ui.field();
    private final List<JComponent> inputs = new ArrayList<>();
    private Integer selectedId;

    protected CrudPanel(String[] columns, Field... fields) {
        super(new BorderLayout(0, 10));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table.setModel(model);
        Ui.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onSelect();
        });
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                c.setForeground(!selected && highlight(rowValues(row)) ? Theme.ERROR : Theme.TEXT);
                return c;
            }
        });

        add(buildSearchBar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildBottom(fields), BorderLayout.SOUTH);
    }

    // ---------- a fournir par chaque ecran ----------

    /** Lignes du tableau pour le texte recherche (vide = tout). */
    protected abstract List<Object[]> fetch(String search) throws Exception;

    /** Message d'erreur si les valeurs sont invalides, sinon null. */
    protected abstract String validate(String[] values);

    protected abstract void insert(String[] values) throws Exception;

    protected abstract void update(int id, String[] values) throws Exception;

    protected abstract void delete(int id) throws Exception;

    /** Vrai si la ligne doit s'afficher en rouge (ex. stock faible). */
    protected boolean highlight(Object[] row) { return false; }

    // ---------- interface ----------

    private JPanel buildSearchBar() {
        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.setOpaque(false);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        var search = Ui.button("Rechercher", true);
        var all = Ui.button("Tout afficher", false);
        search.addActionListener(e -> reload());
        all.addActionListener(e -> { searchField.setText(""); reload(); });
        searchField.addActionListener(e -> reload());
        buttons.add(search);
        buttons.add(all);
        bar.add(Ui.label("Rechercher (nom ou identifiant) :"), BorderLayout.WEST);
        bar.add(searchField, BorderLayout.CENTER);
        bar.add(buttons, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildBottom(Field[] fields) {
        JPanel form = new JPanel(new GridLayout(0, 3, 12, 8));
        form.setOpaque(false);
        for (Field f : fields) {
            JComponent input = f.choice() ? new JComboBox<String>() : Ui.field();
            if (input instanceof JComboBox<?> box) box.setFont(Theme.FIELD);
            inputs.add(input);
            JPanel cell = new JPanel(new BorderLayout(0, 3));
            cell.setOpaque(false);
            cell.add(Ui.label(f.label()), BorderLayout.NORTH);
            cell.add(input, BorderLayout.CENTER);
            form.add(cell);
        }

        var add = Ui.button("Ajouter", true);
        var edit = Ui.button("Modifier", false);
        var remove = Ui.button("Supprimer", false);
        var clear = Ui.button("Vider le formulaire", false);
        add.addActionListener(e -> onAdd());
        edit.addActionListener(e -> onEdit());
        remove.addActionListener(e -> onDelete());
        clear.addActionListener(e -> { table.clearSelection(); clearForm(); });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        extraButtons.setOpaque(false);
        buttons.add(add);
        buttons.add(edit);
        buttons.add(remove);
        buttons.add(clear);
        buttons.add(extraButtons);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createTitledBorder("Formulaire"));
        bottom.add(form, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);
        return bottom;
    }

    // ---------- comportement ----------

    @Override
    public void refresh() {
        reload();
    }

    protected void reload() {
        Ui.attempt(this, () -> {
            List<Object[]> rows = fetch(searchField.getText().trim());
            model.setRowCount(0);
            for (Object[] row : rows) model.addRow(row);
        });
    }

    /** Remplit les choix d'un champ de type "liste". */
    @SuppressWarnings("unchecked")
    protected void setOptions(int fieldIndex, List<String> options) {
        JComboBox<String> box = (JComboBox<String>) inputs.get(fieldIndex);
        Object previous = box.getSelectedItem();
        box.removeAllItems();
        for (String o : options) box.addItem(o);
        if (previous != null) box.setSelectedItem(previous);
    }

    private String[] values() {
        String[] v = new String[inputs.size()];
        for (int i = 0; i < v.length; i++) {
            JComponent c = inputs.get(i);
            if (c instanceof JTextField t) {
                v[i] = t.getText().trim();
            } else {
                Object item = ((JComboBox<?>) c).getSelectedItem();
                v[i] = item == null ? "" : item.toString();
            }
        }
        return v;
    }

    private void clearForm() {
        selectedId = null;
        for (JComponent c : inputs) {
            if (c instanceof JTextField t) t.setText("");
            else if (c instanceof JComboBox<?> box && box.getItemCount() > 0) box.setSelectedIndex(0);
        }
    }

    private void onSelect() {
        int row = table.getSelectedRow();
        if (row < 0) {
            selectedId = null;
            return;
        }
        selectedId = (Integer) model.getValueAt(row, 0);
        for (int i = 0; i < inputs.size(); i++) {
            Object value = model.getValueAt(row, i + 1);
            String text = value == null ? "" : value.toString();
            JComponent c = inputs.get(i);
            if (c instanceof JTextField t) t.setText(text);
            else ((JComboBox<?>) c).setSelectedItem(text);
        }
    }

    private Object[] rowValues(int row) {
        Object[] values = new Object[model.getColumnCount()];
        for (int i = 0; i < values.length; i++) values[i] = model.getValueAt(row, i);
        return values;
    }

    private void onAdd() {
        String[] v = values();
        String error = validate(v);
        if (error != null) {
            Ui.error(this, error);
            return;
        }
        if (Ui.attempt(this, () -> insert(v))) {
            clearForm();
            reload();
        }
    }

    private void onEdit() {
        if (selectedId == null) {
            Ui.info(this, "Sélectionnez d'abord une ligne dans le tableau.");
            return;
        }
        String[] v = values();
        String error = validate(v);
        if (error != null) {
            Ui.error(this, error);
            return;
        }
        int id = selectedId;
        if (Ui.attempt(this, () -> update(id, v))) {
            clearForm();
            reload();
        }
    }

    private void onDelete() {
        if (selectedId == null) {
            Ui.info(this, "Sélectionnez d'abord une ligne dans le tableau.");
            return;
        }
        if (!Ui.confirm(this, "Supprimer définitivement cet élément ?")) return;
        int id = selectedId;
        if (Ui.attempt(this, () -> delete(id))) {
            clearForm();
            reload();
        }
    }
}
