package week_05;

import java.awt.Color;
import java.nio.file.Path;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

/**
 * Bài 5.3 - Form kiểm tra tính toàn vẹn tệp tin bằng SHA-256 và tệp sidecar .sha256.
 */
public class frm_FileHash extends javax.swing.JFrame {

    public frm_FileHash() {
        initComponents();
        setLocationRelativeTo(null);
    }

    /** Tệp đang chọn; báo lỗi nếu ô đường dẫn trống. */
    private Path selectedFile() {
        if (txt_path.getText().isBlank()) {
            throw new IllegalStateException("Hãy bấm Choose File để chọn tệp.");
        }
        return Path.of(txt_path.getText().trim());
    }

    private void setBusy(boolean busy) {
        btn_choose.setEnabled(!busy);
        btn_hash.setEnabled(!busy);
        btn_save.setEnabled(!busy);
        btn_verify.setEnabled(!busy);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txt_path = new javax.swing.JTextField();
        btn_choose = new javax.swing.JButton();
        btn_hash = new javax.swing.JButton();
        btn_save = new javax.swing.JButton();
        btn_verify = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        txt_hash = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        lbl_result = new javax.swing.JLabel();
        lbl_status = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("File Hash - SHA-256");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("KIỂM TRA TÍNH TOÀN VẸN TỆP (SHA-256)");

        jLabel2.setText("Tệp:");

        btn_choose.setText("Choose File");
        btn_choose.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_chooseActionPerformed(evt);
            }
        });

        btn_hash.setText("File Hash");
        btn_hash.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_hashActionPerformed(evt);
            }
        });

        btn_save.setText("Save Hash");
        btn_save.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_saveActionPerformed(evt);
            }
        });

        btn_verify.setText("Verify Hash");
        btn_verify.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_verifyActionPerformed(evt);
            }
        });

        jLabel3.setText("SHA-256:");

        txt_hash.setEditable(false);
        txt_hash.setFont(new java.awt.Font("Monospaced", 0, 12)); // NOI18N

        jLabel4.setText("Kết quả:");

        lbl_result.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N

        lbl_status.setText("Bấm Choose File để chọn tệp.");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 630, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(txt_path, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(btn_choose, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(110, 110, 110)
                        .addComponent(btn_hash, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(btn_save, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(btn_verify, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(txt_hash, javax.swing.GroupLayout.PREFERRED_SIZE, 520, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbl_result, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbl_status, javax.swing.GroupLayout.PREFERRED_SIZE, 520, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txt_path, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_choose, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_hash, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_save, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_verify, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txt_hash, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbl_result, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(lbl_status, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btn_chooseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_chooseActionPerformed
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            txt_path.setText(chooser.getSelectedFile().getAbsolutePath());
            txt_hash.setText("");
            lbl_result.setText("");
            lbl_status.setText("Đã chọn tệp: " + chooser.getSelectedFile().getName());
        }
    }//GEN-LAST:event_btn_chooseActionPerformed

    private void btn_hashActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_hashActionPerformed
        final Path file;
        try {
            file = selectedFile();
        } catch (Exception ex) {
            lbl_result.setText("");
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        setBusy(true);
        lbl_result.setText("");
        lbl_status.setText("Đang băm tệp bằng SHA-256...");

        new SwingWorker<String[], Void>() {
            @Override
            protected String[] doInBackground() throws Exception {
                String hash = FileHashUtil.sha256(file);
                String sqlStatus = HistoryDao.tryInsertDigest("SHA-256", "FILE", file.getFileName().toString(), hash);
                return new String[]{hash, sqlStatus};
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    String[] res = get();
                    txt_hash.setText(res[0]);
                    lbl_status.setText("<html>Đã băm tệp " + file.getFileName() + ". " + res[1] + "</html>");
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    txt_hash.setText("");
                    lbl_result.setText("");
                    lbl_status.setText("Lỗi băm tệp: " + cause.getMessage());
                    JOptionPane.showMessageDialog(frm_FileHash.this, cause.getMessage(),
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }//GEN-LAST:event_btn_hashActionPerformed

    private void btn_saveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_saveActionPerformed
        final Path file;
        try {
            file = selectedFile();
        } catch (Exception ex) {
            lbl_result.setText("");
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        setBusy(true);
        lbl_result.setText("");
        lbl_status.setText("Đang tính và lưu tệp .sha256...");

        new SwingWorker<FileHashUtil.SaveResult, Void>() {
            @Override
            protected FileHashUtil.SaveResult doInBackground() throws Exception {
                return FileHashUtil.saveHashWithDigest(file);
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    FileHashUtil.SaveResult res = get();
                    txt_hash.setText(res.sha256());
                    lbl_result.setText("");
                    lbl_status.setText("<html>Đã lưu " + res.sidecarPath().getFileName() + "</html>");
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    lbl_result.setText("");
                    lbl_status.setText("Lỗi lưu hash: " + cause.getMessage());
                    JOptionPane.showMessageDialog(frm_FileHash.this, cause.getMessage(),
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }//GEN-LAST:event_btn_saveActionPerformed

    private void btn_verifyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_verifyActionPerformed
        final Path file;
        try {
            file = selectedFile();
        } catch (Exception ex) {
            lbl_result.setText("");
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        setBusy(true);
        lbl_result.setText("");
        lbl_status.setText("Đang kiểm tra toàn vẹn tệp...");

        new SwingWorker<FileHashUtil.VerifyResult, Void>() {
            @Override
            protected FileHashUtil.VerifyResult doInBackground() throws Exception {
                return FileHashUtil.verifyWithHash(file);
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    FileHashUtil.VerifyResult res = get();
                    txt_hash.setText(res.actualSha256());
                    boolean ok = res.matched();
                    lbl_result.setText(ok ? "MATCH" : "MISMATCH");
                    lbl_result.setForeground(ok ? new Color(0, 128, 0) : Color.RED);
                    lbl_status.setText(ok
                            ? "Tệp KHÔNG bị thay đổi so với lúc Save Hash."
                            : "Tệp ĐÃ BỊ THAY ĐỔI so với lúc Save Hash!");
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    lbl_result.setText("");
                    lbl_status.setText("Kiểm tra thất bại: " + cause.getMessage());
                    JOptionPane.showMessageDialog(frm_FileHash.this, cause.getMessage(),
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }//GEN-LAST:event_btn_verifyActionPerformed

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new frm_FileHash().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_choose;
    private javax.swing.JButton btn_hash;
    private javax.swing.JButton btn_save;
    private javax.swing.JButton btn_verify;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel lbl_result;
    private javax.swing.JLabel lbl_status;
    private javax.swing.JTextField txt_hash;
    private javax.swing.JTextField txt_path;
    // End of variables declaration//GEN-END:variables
}
