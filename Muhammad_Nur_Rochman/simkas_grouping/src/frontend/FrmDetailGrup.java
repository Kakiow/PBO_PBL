package frontend;

import backend.entities.Grup;
import backend.repositories.GrupRepositoryDB;
import backend.services.GrupService;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class FrmDetailGrup extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmDetailGrup.class.getName());

    private GrupService grupService;
    private Grup grup;
    private int idPengguna;

    public FrmDetailGrup() {
        initComponents();
        
        setLocationRelativeTo(null);

        grupService = new GrupService(new GrupRepositoryDB());
    }

    public FrmDetailGrup(Grup grup, int idPengguna) {
        this();

        this.grup = grup;
        this.idPengguna = idPengguna;

        txtNama.setText(grup.getNamaGrup());
        txtKode.setText(grup.getKodeGrup());
        txtKode.setEditable(false);
        txtDeskripsi.setText(grup.getDeskripsi());
        txtPembayaran.setText(grup.getInfoPembayaran());
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblJudul = new javax.swing.JLabel();
        lblNama = new javax.swing.JLabel();
        txtNama = new javax.swing.JTextField();
        lblKode = new javax.swing.JLabel();
        txtKode = new javax.swing.JTextField();
        lblDeskripsi = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtDeskripsi = new javax.swing.JTextArea();
        lblPembayaran = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtPembayaran = new javax.swing.JTextArea();
        btnSimpan = new javax.swing.JButton();
        btnAnggota = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("SIMKAS - Detail Grup");
        setResizable(false);

        lblJudul.setFont(new java.awt.Font("Helvetica Neue", 1, 24)); // NOI18N
        lblJudul.setText("Detail Grup");

        lblNama.setText("Nama Grup");

        lblKode.setText("Kode Grup");

        lblDeskripsi.setText("Deskripsi");

        txtDeskripsi.setColumns(20);
        txtDeskripsi.setRows(5);
        jScrollPane1.setViewportView(txtDeskripsi);

        lblPembayaran.setText("Info Pembayaran");

        txtPembayaran.setColumns(20);
        txtPembayaran.setRows(5);
        jScrollPane2.setViewportView(txtPembayaran);

        btnSimpan.setText("Simpan Perubahan");
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);

        btnAnggota.setText("Kelola Anggota");
        btnAnggota.addActionListener(this::btnAnggotaActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblDeskripsi)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtKode)
                            .addComponent(txtNama)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblKode)
                                    .addComponent(lblNama))
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addGap(8, 8, 8))))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblPembayaran, javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                        .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 86, Short.MAX_VALUE)
                        .addComponent(btnAnggota, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.LEADING))
                .addGap(8, 8, 8))
            .addGroup(layout.createSequentialGroup()
                .addGap(135, 135, 135)
                .addComponent(lblJudul)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblJudul)
                .addGap(50, 50, 50)
                .addComponent(lblNama)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(lblKode)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtKode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(lblDeskripsi)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(lblPembayaran)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpan)
                    .addComponent(btnAnggota))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed

        String nama = txtNama.getText().trim();
        String deskripsi = txtDeskripsi.getText().trim();
        String pembayaran = txtPembayaran.getText().trim();

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Nama grup harus diisi."
            );
            return;
        }

        grup.setNamaGrup(nama);
        grup.setDeskripsi(deskripsi);
        grup.setInfoPembayaran(pembayaran);

        try {
            grupService.ubahGrup(grup, idPengguna);

            JOptionPane.showMessageDialog(
                    this, "Informasi grup berhasil diperbarui."
            );

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengubah grup: " + e.getMessage()
            );
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnAnggotaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAnggotaActionPerformed

        FrmAnggota formAnggota = new FrmAnggota(
                grup.getId(), idPengguna
        );
        formAnggota.setVisible(true);

    }//GEN-LAST:event_btnAnggotaActionPerformed

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new FrmDetailGrup().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAnggota;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblDeskripsi;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JLabel lblKode;
    private javax.swing.JLabel lblNama;
    private javax.swing.JLabel lblPembayaran;
    private javax.swing.JTextArea txtDeskripsi;
    private javax.swing.JTextField txtKode;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextArea txtPembayaran;
    // End of variables declaration//GEN-END:variables
}
