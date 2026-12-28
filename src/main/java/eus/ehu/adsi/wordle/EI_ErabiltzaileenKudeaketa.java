package eus.ehu.adsi.wordle;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Map;

public class EI_ErabiltzaileenKudeaketa extends JFrame {

    private final Jokoa jokoa;

    private final JTextField bilaketaEremua = new JTextField(18);
    private final DefaultTableModel taulaModeloa;
    private final JTable erabiltzaileTaula;

    public EI_ErabiltzaileenKudeaketa(Jokoa jokoa) {
        this.jokoa = jokoa;

        setTitle("WORDLE - Erabiltzaileen Kudeaketa");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setResizable(false);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                bueltatu();
            }
        });

        JPanel edukia = new JPanel(new BorderLayout(10, 10));
        edukia.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel goikoa = new JPanel(new BorderLayout(6, 6));
        JLabel izenburua = new JLabel("ERABILTZAILEEN KUDEAKETA", SwingConstants.CENTER);
        izenburua.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));

        JPanel bilaketaPanela = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JButton bilatuBotoia = new JButton("Bilatu");
        bilatuBotoia.addActionListener(e -> bilatu());
        bilaketaEremua.addActionListener(e -> bilatu());
        bilaketaPanela.add(new JLabel("Izena:"));
        bilaketaPanela.add(bilaketaEremua);
        bilaketaPanela.add(bilatuBotoia);

        goikoa.add(izenburua, BorderLayout.NORTH);
        goikoa.add(bilaketaPanela, BorderLayout.SOUTH);

        taulaModeloa = new DefaultTableModel(
                new Object[]{"Erabiltzailea", "Posta", "Egoera", "Rola"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        erabiltzaileTaula = new JTable(taulaModeloa);
        erabiltzaileTaula.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(erabiltzaileTaula);
        scroll.setPreferredSize(new Dimension(500, 200));

        JPanel botoiak = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        JButton desaktibatuBotoia = new JButton("Desaktibatu erabiltzailea");
        JButton bueltatuBotoia = new JButton("Bueltatu");

        desaktibatuBotoia.addActionListener(e -> desaktibatuHautatua());
        bueltatuBotoia.addActionListener(e -> bueltatu());

        botoiak.add(desaktibatuBotoia);
        botoiak.add(bueltatuBotoia);

        edukia.add(goikoa, BorderLayout.NORTH);
        edukia.add(scroll, BorderLayout.CENTER);
        edukia.add(botoiak, BorderLayout.SOUTH);

        setContentPane(edukia);
        pack();
        setLocationRelativeTo(null);
    }

    public void erakutsiErabiltzaileenKudeaketa() {
        bilaketaEremua.setText("");
        eguneratuErabiltzaileZerrenda(jokoa.bilatuErabiltzaileak(""));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void eguneratuErabiltzaileZerrenda(String zerrendaJson) {
        taulaModeloa.setRowCount(0);
        List<Map<String, String>> zerrenda = JsonLaguntzailea.erabiltzaileZerrendaLortu(zerrendaJson);
        for (Map<String, String> erab : zerrenda) {
            boolean aktibo = "true".equalsIgnoreCase(erab.get("aktibo_dago"));
            boolean admin = "true".equalsIgnoreCase(erab.get("administratzailea_da"));
            taulaModeloa.addRow(new Object[]{
                    erab.get("erabiltzaile_izena"),
                    erab.get("posta_elektronikoa"),
                    aktibo ? "Aktiboa" : "Ez-aktibo",
                    admin ? "Administratzailea" : "Erabiltzailea"
            });
        }
    }

    public boolean erakutsiBaieztapenMezua(String mezua) {
        Object[] aukerak = {"Desaktibatu", "Desegin"};
        int erantzuna = JOptionPane.showOptionDialog(
                this, mezua, "Berretsi Desaktibazioa",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE,
                null, aukerak, aukerak[1]);
        return erantzuna == 0;
    }

    public void itxiBaieztapena() {
        erabiltzaileTaula.requestFocusInWindow();
    }

    public void erakutsiArrakastaMezua(String mezua) {
        JOptionPane.showMessageDialog(this, mezua, "Arrakasta", JOptionPane.INFORMATION_MESSAGE);
    }

    private void bilatu() {
        eguneratuErabiltzaileZerrenda(jokoa.bilatuErabiltzaileak(bilaketaEremua.getText()));
    }

    private void desaktibatuHautatua() {
        int errenkada = erabiltzaileTaula.getSelectedRow();
        if (errenkada < 0) {
            JOptionPane.showMessageDialog(this, "Hautatu erabiltzaile bat zerrendatik",
                    "Errorea", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String izena = String.valueOf(taulaModeloa.getValueAt(errenkada, 0));
        boolean berretsia = erakutsiBaieztapenMezua(
                "Ziur zaude \"" + izena + "\" kontua desaktibatu nahi duzula?");
        if (!berretsia) {
            itxiBaieztapena();
            return;
        }

        String json = jokoa.desaktibatuErabiltzailea(izena);
        if (JsonLaguntzailea.booleanLortu(json, "arrakasta")) {
            erakutsiArrakastaMezua("Erabiltzailea desaktibatu da");
            bilatu();
        } else {
            String errorea = JsonLaguntzailea.balioaLortu(json, "errorea");
            JOptionPane.showMessageDialog(this,
                    errorea != null ? errorea : "Ezin izan da desaktibatu",
                    "Errorea", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void bueltatu() {
        dispose();
        jokoa.itzuliMenuNagusira(jokoa.isAdministratzaileaDa());
    }
}
