package frontend;

import backend.entities.Grup;
import backend.interfaces.GrupRepository;
import backend.repositories.GrupRepositoryDB;
import backend.services.GrupService;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class FrmGrup extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmGrup.class.getName());

    private GrupService grupService;

    //private int idPengguna = 2;
    private int idPengguna = 1;

    private DefaultTableModel modelTabel;

    public FrmGrup() {
        initComponents();

        setTitle("SIMKAS - Daftar Grup");
        setLocationRelativeTo(null);

        GrupRepository repository = new GrupRepositoryDB();
        grupService = new GrupService(repository);

        modelTabel = (DefaultTableModel) tblGrup.getModel();

        tampilkanGrup();
    }

    private void tampilkanGrup() {

        modelTabel.setRowCount(0);

        try {
            ArrayList<Grup> daftar
                    = grupService.tampilkanGrup(idPengguna);

            for (Grup grup : daftar) {
                modelTabel.addRow(new Object[]{
                    grup.getId(),
                    grup.getNamaGrup(),
                    grup.getKodeGrup(),
                    grup.getDeskripsi()
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengambil data grup: " + e.getMessage()
            );
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblJudul = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblGrup = new javax.swing.JTable();
        btnMuat = new javax.swing.JButton();
        btnBuat = new javax.swing.JButton();
        btnGabung = new javax.swing.JButton();
        btnDetail = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblJudul.setFont(new java.awt.Font("Helvetica Neue", 1, 24)); // NOI18N
        lblJudul.setText("Daftar Grup");

        tblGrup.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID", "Nama Grup", "Kode Grup", "Deskripsi"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane1.setViewportView(tblGrup);
        if (tblGrup.getColumnModel().getColumnCount() > 0) {
            tblGrup.getColumnModel().getColumn(0).setHeaderValue("ID");
            tblGrup.getColumnModel().getColumn(1).setHeaderValue("Nama Grup");
            tblGrup.getColumnModel().getColumn(2).setHeaderValue("Kode Grup");
            tblGrup.getColumnModel().getColumn(3).setHeaderValue("Deskripsi");
        }

        btnMuat.setText("Muat Ulang");
        btnMuat.addActionListener(this::btnMuatActionPerformed);

        btnBuat.setText("Buat Grup");
        btnBuat.addActionListener(this::btnBuatActionPerformed);

        btnGabung.setText("Gabung Grup");
        btnGabung.addActionListener(this::btnGabungActionPerformed);

        btnDetail.setText("Lihat Detail");
        btnDetail.addActionListener(this::btnDetailActionPerformed);

        btnHapus.setText("Hapus Grup");
        btnHapus.addActionListener(this::btnHapusActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(btnDetail)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btnMuat))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnBuat)
                                .addGap(46, 46, 46)
                                .addComponent(btnGabung)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 42, Short.MAX_VALUE)
                                .addComponent(btnHapus))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(133, 133, 133)
                        .addComponent(lblJudul)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblJudul)
                .addGap(30, 30, 30)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnMuat)
                    .addComponent(btnDetail))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 402, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBuat)
                    .addComponent(btnGabung)
                    .addComponent(btnHapus))
                .addContainerGap(48, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBuatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuatActionPerformed

        String nama = JOptionPane.showInputDialog(
                this, "Masukkan nama grup:"
        );

        if (nama == null || nama.trim().isEmpty()) {
            return;
        }

        String kode = JOptionPane.showInputDialog(
                this, "Masukkan kode grup:"
        );

        if (kode == null || kode.trim().isEmpty()) {
            return;
        }

        String deskripsi = JOptionPane.showInputDialog(
                this, "Masukkan deskripsi grup:"
        );

        if (deskripsi == null) {
            return;
        }

        String infoPembayaran = JOptionPane.showInputDialog(
                this, "Masukkan informasi pembayaran:"
        );

        if (infoPembayaran == null) {
            return;
        }

        Grup grup = new Grup(
                nama.trim(),
                kode.trim(),
                deskripsi.trim(),
                infoPembayaran.trim()
        );

        try {
            grupService.buatGrup(grup, idPengguna);

            JOptionPane.showMessageDialog(
                    this, "Grup berhasil dibuat!"
            );

            tampilkanGrup();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal membuat grup: " + e.getMessage()
            );
        }

    }//GEN-LAST:event_btnBuatActionPerformed

    private void btnMuatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMuatActionPerformed
        tampilkanGrup();
    }//GEN-LAST:event_btnMuatActionPerformed

    private void btnGabungActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGabungActionPerformed

        String kode = JOptionPane.showInputDialog(
                this, "Masukkan kode grup:"
        );

        if (kode == null || kode.trim().isEmpty()) {
            return;
        }

        try {
            grupService.gabungGrup(kode.trim(), idPengguna);

            JOptionPane.showMessageDialog(
                    this, "Berhasil bergabung dengan grup!"
            );

            tampilkanGrup();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal bergabung: " + e.getMessage()
            );
        }
    }//GEN-LAST:event_btnGabungActionPerformed

    private void btnDetailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDetailActionPerformed

        int baris = tblGrup.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                    this, "Pilih grup terlebih dahulu."
            );
            return;
        }

        int idGrup = (int) modelTabel.getValueAt(baris, 0);

        try {
            Grup grup = grupService.detailGrup(idGrup);

            if (grup == null) {
                JOptionPane.showMessageDialog(
                        this, "Data grup tidak ditemukan."
                );
                return;
            }

            FrmDetailGrup formDetail = new FrmDetailGrup(
                    grup, idPengguna
            );
            formDetail.setVisible(true);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this, "Gagal membuka detail grup: " + e.getMessage()
            );
        }

    }//GEN-LAST:event_btnDetailActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        int baris = tblGrup.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                    this, "Pilih grup yang ingin dihapus."
            );
            return;
        }

        int idGrup = (int) modelTabel.getValueAt(baris, 0);

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus grup ini?",
                "Konfirmasi Hapus Grup",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            grupService.hapusGrup(idGrup, idPengguna);

            JOptionPane.showMessageDialog(
                    this, "Grup berhasil dihapus."
            );

            tampilkanGrup();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menghapus grup: " + e.getMessage()
            );
        }
    }//GEN-LAST:event_btnHapusActionPerformed

    public static void main(String args[]) {

        java.awt.EventQueue.invokeLater(() -> new FrmGrup().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuat;
    private javax.swing.JButton btnDetail;
    private javax.swing.JButton btnGabung;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnMuat;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JTable tblGrup;
    // End of variables declaration//GEN-END:variables
}
