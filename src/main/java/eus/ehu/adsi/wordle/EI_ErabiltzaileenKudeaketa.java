package eus.ehu.adsi.wordle;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Map;

/**
 * EK-06: Administratzaileak erabiltzaileak bilatzeko eta desaktibatzeko pantaila (<<boundary>>).
 */
public class EI_ErabiltzaileenKudeaketa extends JFrame {

    private final Jokoa jokoa;

    private final JTextField bilaketaEremua;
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

        JPanel edukia = new JPanel(new BorderLayout(10, 12));
        edukia.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel goikoa = new JPanel(new BorderLayout(8, 8));
        JLabel izenburua = new JLabel("ERABILTZAILEEN KUDEAKETA", SwingConstants.CENTER);
        izenburua.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));

        JPanel bilaketaPanela = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bilaketaEremua = new JTextField(20);
        JButton bilatuBotoia = new JButton("Bilatu");
        bilatuBotoia.addActionListener(e -> bilatu());
        bilaketaEremua.addActionListener(e -> bilatu());

        bilaketaPanela.add(new JLabel("Erabiltzaile-izena:"));
        bilaketaPanela.add(bilaketaEremua);
        bilaketaPanela.add(bilatuBotoia);

        goikoa.add(izenburua, BorderLayout.NORTH);
        goikoa.add(bilaketaPanela, BorderLayout.SOUTH);

        taulaModeloa = new DefaultTableModel(
                new Object[]{"Erabiltzailea", "Posta elektronikoa", "Egoera", "Rola"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        erabiltzaileTaula = new JTable(taulaModeloa);
        erabiltzaileTaula.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane korritzePanela = new JScrollPane(erabiltzaileTaula);
        korritzePanela.setPreferredSize(new Dimension(540, 220));

        JPanel botoiak = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        JButton desaktibatuBotoia = new JButton("Desaktibatu erabiltzailea");
        JButton bueltatuBotoia = new JButton("Bueltatu");

        desaktibatuBotoia.addActionListener(e -> desaktibatuHautatua());
        bueltatuBotoia.addActionListener(e -> bueltatu());

        botoiak.add(desaktibatuBotoia);
        botoiak.add(bueltatuBotoia);

        edukia.add(goikoa, BorderLayout.NORTH);
        edukia.add(korritzePanela, BorderLayout.CENTER);
        edukia.add(botoiak, BorderLayout.SOUTH);

        setContentPane(edukia);
        pack();
        setLocationRelativeTo(null);
    }

    public void erakutsiErabiltzaileenKudeaketa() {
        bilaketaEremua.setText("");
        String json = jokoa.bilatuErabiltzaileak("");
        eguneratuErabiltzaileZerrenda(json);
        setLocationRelativeTo(null);
        setVisible(true);
        toFront();
    }

    public void eguneratuErabiltzaileZerrenda(String zerrendaJson) {
        taulaModeloa.setRowCount(0);
        Map<String, Object> erantzuna = JsonLaguntzailea.objektuaParseatu(zerrendaJson);
        List<Map<String, Object>> zerrenda = JsonLaguntzailea.getObjectList(erantzuna, "erabiltzaileak");

        for (Map<String, Object> erab : zerrenda) {
            String izena = JsonLaguntzailea.getString(erab, "erabiltzaile_izena");
            String posta = JsonLaguntzailea.getString(erab, "posta_elektronikoa");
            boolean aktibo = JsonLaguntzailea.getBoolean(erab, "aktibo_dago");
            boolean admin = JsonLaguntzailea.getBoolean(erab, "administratzailea_da");
            taulaModeloa.addRow(new Object[]{
                    izena,
                    posta,
                    aktibo ? "Aktiboa" : "Ez-aktibo",
                    admin ? "Administratzailea" : "Erabiltzailea"
            });
        }
    }

    public boolean erakutsiBaieztapenMezua(String mezua) {
        Object[] aukerak = {"Desaktibatu", "Desegin"};
        int erantzuna = JOptionPane.showOptionDialog(
                this,
                mezua,
                "Berretsi Desaktibazioa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                aukerak,
                aukerak[1]);
        return erantzuna == 0;
    }

    public void itxiBaieztapena() {
        // Elkarrizketa-koadroa itxita geratzen da eta zerrendara itzultzen da aldaketarik gabe.
        erabiltzaileTaula.requestFocusInWindow();
    }

    public void erakutsiArrakastaMezua(String mezua) {
        JOptionPane.showMessageDialog(this, mezua, "Arrakasta", JOptionPane.INFORMATION_MESSAGE);
    }

    public void erakutsiErrorea(String errorea) {
        JOptionPane.showMessageDialog(this, errorea, "Errorea", JOptionPane.ERROR_MESSAGE);
    }

    private void bilatu() {
        String iragazkia = bilaketaEremua.getText();
        String zerrenda = jokoa.bilatuErabiltzaileak(iragazkia);
        eguneratuErabiltzaileZerrenda(zerrenda);
    }

    private void desaktibatuHautatua() {
        int row = erabiltzaileTaula.getSelectedRow();
        if (row < 0) {
            erakutsiErrorea("Hautatu erabiltzaile bat zerrendatik");
            return;
        }
        String izena = String.valueOf(taulaModeloa.getValueAt(row, 0));
        boolean berretsia = erakutsiBaieztapenMezua(
                "Ziur zaude \"" + izena + "\" kontua desaktibatu nahi duzula?\n"
                        + "Ezin izango da sisteman sartu kontua berriro aktibatu arte.");

        if (!berretsia) {
            itxiBaieztapena();
            return;
        }

        String json = jokoa.desaktibatuErabiltzailea(izena);
        Map<String, Object> erantzuna = JsonLaguntzailea.objektuaParseatu(json);

        if (JsonLaguntzailea.getBoolean(erantzuna, "arrakasta")) {
            erakutsiArrakastaMezua("Erabiltzailea desaktibatu da");
            String zerrenda = jokoa.bilatuErabiltzaileak(bilaketaEremua.getText());
            eguneratuErabiltzaileZerrenda(zerrenda);
        } else {
            String errorea = JsonLaguntzailea.getString(erantzuna, "errorea");
            erakutsiErrorea(errorea != null ? errorea : "Ezin izan da erabiltzailea desaktibatu");
        }
    }

    private void bueltatu() {
        dispose();
        jokoa.itzuliMenuNagusira(jokoa.isAdministratzaileaDa());
    }
}
