package frontend;

import backend.entities.AnggotaGrup;
import backend.repositories.GrupRepositoryDB;
import backend.services.GrupService;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

import backend.entities.Peran;

public class FrmAnggota extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmAnggota.class.getName());

    private GrupService grupService;
    private int idGrup;
    private int idPengguna;
    private Peran peranPengguna;
    private DefaultTableModel modelTabel;

    public FrmAnggota() {
        initComponents();

        setTitle("SIMKAS - Daftar Anggota");
        setLocationRelativeTo(null);

        grupService = new GrupService(new GrupRepositoryDB());

        modelTabel = (DefaultTableModel) tblAnggota.getModel();

        cmbPeran.setModel(new javax.swing.DefaultComboBoxModel<>(
                new String[]{"Admin", "Bendahara", "Anggota"}
        ));
    }

    public FrmAnggota(int idGrup, int idPengguna) {
        this();

        this.idGrup = idGrup;
        this.idPengguna = idPengguna;

        try {
            peranPengguna = grupService.ambilPeranPengguna(
                    idGrup, idPengguna
            );

            boolean bolehKelola
                    = peranPengguna.bolehKelolaAnggota();

            cmbPeran.setEnabled(bolehKelola);
            btnUbahPeran.setEnabled(bolehKelola);
            btnHapus.setEnabled(bolehKelola);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this, "Gagal memeriksa hak akses: " + e.getMessage()
            );
            dispose();
            return;
        }

        tampilkanAnggota();
    }

    private void tampilkanAnggota() {

        modelTabel.setRowCount(0);

        try {
            ArrayList<AnggotaGrup> daftar
                    = grupService.tampilkanAnggota(idGrup);

            for (AnggotaGrup anggota : daftar) {
                modelTabel.addRow(new Object[]{
                    anggota.getId(),
                    anggota.getIdPengguna(),
                    anggota.getNamaPengguna(),
                    anggota.getPeran()
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengambil data anggota: " + e.getMessage()
            );
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblJudul = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblAnggota = new javax.swing.JTable();
        btnMuat = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        cmbPeran = new javax.swing.JComboBox<>();
        btnUbahPeran = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        lblJudul.setFont(new java.awt.Font("Helvetica Neue", 1, 24)); // NOI18N
        lblJudul.setText("Daftar Anggota");

        tblAnggota.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID Anggota", "ID Pengguna", "Nama Anggota", "Peran"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.Integer.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        tblAnggota.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblAnggotaMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblAnggota);

        btnMuat.setText("Muat Ulang");
        btnMuat.addActionListener(this::btnMuatActionPerformed);

        jLabel1.setText("Ubah Peran");

        cmbPeran.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Admin", "Bendahara", "Anggota" }));

        btnUbahPeran.setText("Simpan Peran");
        btnUbahPeran.addActionListener(this::btnUbahPeranActionPerformed);

        btnHapus.setText("Keluarkan Anggota");
        btnHapus.addActionListener(this::btnHapusActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(lblJudul)
                                .addGap(110, 110, 110))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(btnMuat)
                                .addContainerGap())))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbPeran, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnUbahPeran, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 88, Short.MAX_VALUE)
                                .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel1)
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addContainerGap())))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblJudul)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 37, Short.MAX_VALUE)
                .addComponent(btnMuat)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 325, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(cmbPeran, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnUbahPeran)
                    .addComponent(btnHapus))
                .addGap(47, 47, 47))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnMuatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMuatActionPerformed

        tampilkanAnggota();

    }//GEN-LAST:event_btnMuatActionPerformed

    private void btnUbahPeranActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahPeranActionPerformed

        int baris = tblAnggota.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                    this, "Pilih anggota yang ingin diubah perannya."
            );
            return;
        }

        int idAnggota = (int) modelTabel.getValueAt(baris, 0);
        String peran = cmbPeran.getSelectedItem().toString();

        try {
            grupService.ubahPeran(
                    idGrup,
                    idPengguna,
                    idAnggota,
                    peran
            );

            JOptionPane.showMessageDialog(
                    this, "Peran anggota berhasil diubah."
            );

            tampilkanAnggota();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this, "Gagal mengubah peran: " + e.getMessage()
            );
        }

    }//GEN-LAST:event_btnUbahPeranActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed

        int baris = tblAnggota.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                    this, "Pilih anggota yang ingin dikeluarkan."
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin mengeluarkan anggota ini?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        int idAnggota = (int) modelTabel.getValueAt(baris, 0);

        try {
            grupService.keluarkanAnggota(
                    idGrup,
                    idPengguna,
                    idAnggota
            );

            JOptionPane.showMessageDialog(
                    this, "Anggota berhasil dikeluarkan."
            );

            tampilkanAnggota();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this, "Gagal mengeluarkan anggota: " + e.getMessage()
            );
        }

    }//GEN-LAST:event_btnHapusActionPerformed

    private void tblAnggotaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblAnggotaMouseClicked

        int baris = tblAnggota.getSelectedRow();

        if (baris != -1) {
            String peran = modelTabel.getValueAt(baris, 3).toString();
            cmbPeran.setSelectedItem(peran);
        }

    }//GEN-LAST:event_tblAnggotaMouseClicked

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new FrmAnggota().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnMuat;
    private javax.swing.JButton btnUbahPeran;
    private javax.swing.JComboBox<String> cmbPeran;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JTable tblAnggota;
    // End of variables declaration//GEN-END:variables
}
