package hospital;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Main window of the hospital system.
// Left side has the buttons, the table in the middle shows the patients
// who are currently admitted, and the top bar shows beds and totals.
public class HospitalGUI extends JFrame {

    private static final Color BG = new Color(15, 23, 42);
    private static final Color CARD = new Color(30, 41, 59);
    private static final Color TEAL = new Color(13, 148, 136);
    private static final Color TEXT = new Color(241, 245, 249);
    private static final Color GRAY = new Color(148, 163, 184);

    private DefaultTableModel model;
    private JTable table;
    private JLabel lblStats;

    public HospitalGUI() {
        setTitle("Hospital Management System");
        setSize(1080, 680);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildButtons(), BorderLayout.WEST);
        add(buildTable(), BorderLayout.CENTER);

        refresh();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(TEAL);
        header.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JLabel title = new JLabel("Hospital Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(Color.WHITE);

        lblStats = new JLabel();
        lblStats.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStats.setForeground(new Color(204, 251, 241));

        header.add(title, BorderLayout.NORTH);
        header.add(lblStats, BorderLayout.SOUTH);
        return header;
    }

    private JPanel buildButtons() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 8));

        addButton(panel, "Register Patient", () -> HospitalService.registerPatient());
        addButton(panel, "Treat Next Patient", () -> HospitalService.treatNext());
        addButton(panel, "Emergency ICU", () -> HospitalService.emergencyOverride());
        addButton(panel, "Fast Track Critical", () -> HospitalService.fastTrackICU());
        addButton(panel, "Update Diagnosis", () -> HospitalService.updateDiagnosis());
        addButton(panel, "Search Patient", () -> HospitalService.searchPatient());
        addButton(panel, "Search by Disease", () -> HospitalService.searchDisease());
        addButton(panel, "Sort Patients", () -> HospitalService.promptSort());
        addButton(panel, "Undo Last Action", () -> HospitalService.undoLast());
        addButton(panel, "Treatment History", () -> HospitalService.showHistory());
        addButton(panel, "Statistics", () -> HospitalService.statistics());
        addButton(panel, "Save Data", () -> HospitalService.saveData());
        addButton(panel, "Load Data", () -> HospitalService.loadData());
        addButton(panel, "Export CSV", () -> HospitalService.exportCSV());
        return panel;
    }

    // every button does its work and then refreshes the table
    private void addButton(JPanel panel, String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(TEXT);
        btn.setBackground(CARD);
        btn.setFocusPainted(false);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(205, 34));
        btn.setPreferredSize(new Dimension(205, 34));
        btn.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        btn.addActionListener(e -> {
            action.run();
            refresh();
        });
        panel.add(btn);
        panel.add(Box.createVerticalStrut(7));
    }

    private JScrollPane buildTable() {
        String[] columns = {"Patient", "Age", "Disease", "Doctor", "Ward", "Severity", "Category"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(34);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setBackground(CARD);
        table.setForeground(TEXT);
        table.setGridColor(new Color(51, 65, 85));
        table.getTableHeader().setBackground(new Color(2, 6, 23));
        table.getTableHeader().setForeground(GRAY);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setSelectionBackground(TEAL);
        int[] widths = {130, 45, 115, 150, 60, 75, 105};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // critical patients are shown in red so they are noticed first
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean sel,
                                                           boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, sel, focus, row, col);
                String category = String.valueOf(model.getValueAt(row, 6));
                if (!sel && HospitalData.showSeverityColors && category.equals("CRITICAL")) {
                    c.setForeground(new Color(248, 113, 113));
                } else if (!sel && HospitalData.showSeverityColors && category.equals("MODERATE")) {
                    c.setForeground(new Color(251, 191, 36));
                } else if (!sel) {
                    c.setForeground(TEXT);
                }
                c.setBackground(sel ? TEAL : CARD);
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(CARD);
        scroll.setBorder(BorderFactory.createEmptyBorder(16, 8, 16, 16));
        scroll.setBackground(BG);
        return scroll;
    }

    // read the patients again from HospitalData and show them in the table
    public void refresh() {
        model.setRowCount(0);

        List<Patient> patients = new ArrayList<>(HospitalData.currentPatients.values());
        if (HospitalData.sortBySeverity) {
            patients.sort(Comparator.comparingInt(Patient::getEffectiveSeverity).reversed());
        } else {
            patients.sort(Comparator.comparingLong(p -> p.arrivalTime));
        }

        for (Patient p : patients) {
            model.addRow(new Object[]{p.name, p.age, p.disease, p.specialty,
                    p.department, p.getEffectiveSeverity(), p.getCategory()});
        }

        lblStats.setText("Beds free   OPD " + HospitalData.bedMap.get(Department.OPD)
                + "    ER " + HospitalData.bedMap.get(Department.ER)
                + "    ICU " + HospitalData.bedMap.get(Department.ICU)
                + "        Patients " + HospitalData.currentPatients.size()
                + "    Treated " + HospitalData.history.size()
                + "    Revenue Rs " + (int) HospitalData.totalRevenue);
    }
}
