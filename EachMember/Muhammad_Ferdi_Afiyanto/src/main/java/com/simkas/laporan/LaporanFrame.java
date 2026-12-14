package com.simkas.laporan;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Jendela ekspor laporan: pilih grup dan periode, lalu unduh PDF atau XLSX. */
public class LaporanFrame extends JFrame {

    private static final Color BIRU = new Color(0x26, 0x3D, 0x66);
    private static final Color ABU = new Color(0x63, 0x6A, 0x76);
    private static final Color LATAR = new Color(0xF4, 0xF6, 0xFA);

    private final LaporanService service = new LaporanService(new Database());
    private final JComboBox<Grup> grupCombo = new JComboBox<>();
    private final JTextField mulaiField = new JTextField();
    private final JTextField selesaiField = new JTextField();
    private final JTextField namaField = new JTextField();
    private final JComboBox<String> peranCombo = new JComboBox<>(new String[]{"Admin", "Bendahara"});
    private final JLabel status = new JLabel(" ");

    public LaporanFrame() {
        super("SIMKAS - Ekspor Laporan");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(560, 420));
        setLocationRelativeTo(null);
        getContentPane().setBackground(LATAR);
        setLayout(new BorderLayout());

        add(kepala(), BorderLayout.NORTH);
        add(form(), BorderLayout.CENTER);
        add(kaki(), BorderLayout.SOUTH);

        LocalDate hariIni = Format.hariIni();
        mulaiField.setText(hariIni.withDayOfMonth(1).toString());
        selesaiField.setText(hariIni.toString());
        namaField.setText(System.getenv().getOrDefault("USER", "Pengguna"));

        muatGrup();
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel kepala() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BIRU);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel judul = new JLabel("Ekspor Laporan Kas");
        judul.setForeground(Color.WHITE);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 20f));

        JLabel sub = new JLabel("Buat berkas PDF dan XLSX langsung dari aplikasi Java.");
        sub.setForeground(new Color(0xC9, 0xD5, 0xE6));
        sub.setFont(sub.getFont().deriveFont(12f));

        panel.add(judul, BorderLayout.NORTH);
        panel.add(sub, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel form() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(18, 20, 8, 20),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xDD, 0xE2, 0xEA)),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
            )
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 0, 4, 10);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        JButton muat = new JButton("Muat ulang");
        muat.addActionListener(e -> muatGrup());

        JPanel grupPanel = new JPanel(new BorderLayout(8, 0));
        grupPanel.setOpaque(false);
        grupPanel.add(grupCombo, BorderLayout.CENTER);
        grupPanel.add(muat, BorderLayout.EAST);

        tambahBaris(panel, g, 0, "Grup", grupPanel);
        tambahBaris(panel, g, 1, "Mulai", mulaiField);
        tambahBaris(panel, g, 2, "Selesai", selesaiField);
        tambahBaris(panel, g, 3, "Nama pencetak", namaField);
        tambahBaris(panel, g, 4, "Peran", peranCombo);

        JLabel petunjuk = new JLabel("Format tanggal: YYYY-MM-DD. Mengikuti hak akses menu Laporan (Admin/Bendahara).");
        petunjuk.setForeground(ABU);
        petunjuk.setFont(petunjuk.getFont().deriveFont(11f));
        g.gridx = 1;
        g.gridy = 5;
        g.weighty = 1;
        g.anchor = GridBagConstraints.NORTHWEST;
        panel.add(petunjuk, g);

        g.weightx = 0;
        return panel;
    }

    private void tambahBaris(JPanel panel, GridBagConstraints g, int baris, String label, java.awt.Component input) {
        g.gridx = 0;
        g.gridy = baris;
        g.weightx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        JLabel teks = new JLabel(label);
        teks.setForeground(new Color(0x1F, 0x24, 0x30));
        panel.add(teks, g);

        g.gridx = 1;
        g.weightx = 1;
        if (input instanceof JTextField field) {
            field.setPreferredSize(new Dimension(220, 28));
        }
        panel.add(input, g);
    }

    private JPanel kaki() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(LATAR);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 20, 16, 20));

        status.setForeground(ABU);
        status.setFont(status.getFont().deriveFont(11f));

        JButton pdf = new JButton("Unduh PDF");
        JButton xlsx = new JButton("Unduh XLSX");
        pdf.addActionListener(e -> ekspor("pdf"));
        xlsx.addActionListener(e -> ekspor("xlsx"));

        JPanel tombol = new JPanel(new BorderLayout(8, 0));
        tombol.setOpaque(false);
        tombol.add(pdf, BorderLayout.WEST);
        tombol.add(xlsx, BorderLayout.EAST);

        panel.add(status, BorderLayout.NORTH);
        panel.add(tombol, BorderLayout.CENTER);
        return panel;
    }

    private void muatGrup() {
        grupCombo.removeAllItems();
        try {
            List<Grup> daftar = service.daftarGrup();
            for (Grup grup : daftar) {
                grupCombo.addItem(grup);
            }
            if (daftar.isEmpty()) {
                tampilInfo("Belum ada grup pada database. Ekspor memerlukan minimal satu grup.", false);
            } else {
                tampilInfo("Terhubung ke database. Pilih grup dan periode laporan.", true);
            }
        } catch (Exception e) {
            tampilInfo("Tidak dapat memuat grup: " + e.getMessage(), false);
        }
    }

    private void ekspor(String ekstensi) {
        Grup grup = (Grup) grupCombo.getSelectedItem();
        if (grup == null) {
            JOptionPane.showMessageDialog(this, "Belum ada grup yang dipilih. Muat ulang data grup terlebih dahulu.",
                "Grup belum tersedia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String mulai = mulaiField.getText().trim();
        String selesai = selesaiField.getText().trim();
        if (!Format.tanggalValid(mulai) || !Format.tanggalValid(selesai)) {
            JOptionPane.showMessageDialog(this, "Tanggal harus berformat YYYY-MM-DD dan benar-benar ada.",
                "Tanggal tidak valid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            Laporan laporan = service.ambil(grup, mulai, selesai, namaField.getText(),
                (String) peranCombo.getSelectedItem());

            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Simpan laporan " + ekstensi.toUpperCase());
            chooser.setSelectedFile(new java.io.File(laporan.getNamaBerkas(ekstensi)));
            chooser.setFileFilter(new FileNameExtensionFilter(ekstensi.toUpperCase() + " (*." + ekstensi + ")", ekstensi));

            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                tampilInfo("Ekspor dibatalkan. " + LaporanService.ringkas(laporan), true);
                return;
            }

            Path tujuan = chooser.getSelectedFile().toPath();
            if (!tujuan.toString().toLowerCase().endsWith("." + ekstensi)) {
                tujuan = Path.of(tujuan + "." + ekstensi);
            }

            if ("pdf".equals(ekstensi)) {
                PdfExporter.tulis(laporan, tujuan);
            } else {
                XlsxExporter.tulis(laporan, tujuan);
            }

            tampilInfo("Tersimpan: " + tujuan.toAbsolutePath() + " | " + LaporanService.ringkas(laporan), true);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Laporan tidak dapat dibuat", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            String pesan2 = e instanceof IOException ? "Gagal menulis berkas: " + e.getMessage()
                : "Gagal mengambil data: " + e.getMessage();
            tampilInfo(pesan2, false);
            JOptionPane.showMessageDialog(this, pesan2, "Ekspor gagal", JOptionPane.ERROR_MESSAGE);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void tampilInfo(String teks, boolean sukses) {
        status.setText(teks);
        status.setForeground(sukses ? new Color(0x1E, 0x6B, 0x45) : new Color(0xA3, 0x2A, 0x2A));
        status.setHorizontalAlignment(SwingConstants.LEFT);
        status.setToolTipText(teks);
    }
}
