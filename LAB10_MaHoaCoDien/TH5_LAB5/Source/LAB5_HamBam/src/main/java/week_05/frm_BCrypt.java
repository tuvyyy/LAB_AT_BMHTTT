package week_05;

import java.awt.Color;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

/**
 * Bài 5.5 - Form băm và xác thực mật khẩu bằng BCrypt (cost = 12), đăng ký và đăng nhập SQL Server.
 */
public class frm_BCrypt extends javax.swing.JFrame {

    public frm_BCrypt() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void setBusy(boolean busy) {
        btn_hash.setEnabled(!busy);
        btn_verify.setEnabled(!busy);
        btn_register.setEnabled(!busy);
        btn_login.setEnabled(!busy);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txt_user = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txt_password = new javax.swing.JPasswordField();
        jLabel4 = new javax.swing.JLabel();
        btn_hash = new javax.swing.JButton();
        btn_verify = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txt_hash = new javax.swing.JTextArea();
        btn_register = new javax.swing.JButton();
        btn_login = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        lbl_result = new javax.swing.JLabel();
        lbl_status = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("BCrypt Password");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("BĂM MẬT KHẨU BẰNG BCRYPT");

        jLabel2.setText("Username:");

        txt_user.setText("sinhvien01");

        jLabel3.setText("Password:");

        jLabel4.setText("(ít nhất 8 ký tự, tối đa 72 byte UTF-8)");

        btn_hash.setText("Hash Password");
        btn_hash.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_hashActionPerformed(evt);
            }
        });

        btn_verify.setText("Verify Password");
        btn_verify.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_verifyActionPerformed(evt);
            }
        });

        jLabel5.setText("BCrypt hash:");

        txt_hash.setColumns(20);
        txt_hash.setFont(new java.awt.Font("Monospaced", 0, 12)); // NOI18N
        txt_hash.setLineWrap(true);
        txt_hash.setRows(2);
        jScrollPane1.setViewportView(txt_hash);

        btn_register.setText("Register SQL");
        btn_register.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_registerActionPerformed(evt);
            }
        });

        btn_login.setText("Login SQL");
        btn_login.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_loginActionPerformed(evt);
            }
        });

        jLabel6.setText("Kết quả:");

        lbl_result.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N

        lbl_status.setText("Nhập mật khẩu rồi bấm Hash Password.");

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
                        .addComponent(txt_user, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(txt_password, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(110, 110, 110)
                        .addComponent(btn_hash, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(btn_verify, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 520, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(110, 110, 110)
                        .addComponent(btn_register, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(btn_login, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbl_result, javax.swing.GroupLayout.PREFERRED_SIZE, 380, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(txt_user, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txt_password, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_hash, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_verify, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_register, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_login, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbl_result, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(10, 10, 10)
                .addComponent(lbl_status, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btn_hashActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_hashActionPerformed
        final char[] pwdChars = txt_password.getPassword();
        setBusy(true);
        lbl_result.setText("");
        lbl_status.setText("Đang băm mật khẩu với BCrypt (cost = 12)...");

        new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() {
                try {
                    long start = System.currentTimeMillis();
                    String hash = BCryptUtil.hash(new String(pwdChars));
                    long elapsed = System.currentTimeMillis() - start;
                    return new Object[]{hash, elapsed};
                } finally {
                    Arrays.fill(pwdChars, '\0');
                }
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    Object[] res = get();
                    txt_hash.setText((String) res[0]);
                    lbl_status.setText("Băm mất " + res[1] + " ms (cost = " + BCryptUtil.COST
                            + "). Bấm lại: chuỗi khác (salt mới).");
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    lbl_status.setText(cause.getMessage());
                    JOptionPane.showMessageDialog(frm_BCrypt.this, cause.getMessage(),
                            "Mật khẩu không hợp lệ", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }//GEN-LAST:event_btn_hashActionPerformed

    private void btn_verifyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_verifyActionPerformed
        final char[] pwdChars = txt_password.getPassword();
        final String hashText = txt_hash.getText().trim();
        setBusy(true);
        lbl_result.setText("");
        lbl_status.setText("Đang xác thực mật khẩu với chuỗi BCrypt...");

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                try {
                    return BCryptUtil.verify(new String(pwdChars), hashText);
                } finally {
                    Arrays.fill(pwdChars, '\0');
                }
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    boolean ok = get();
                    lbl_result.setText(ok ? "ĐÚNG mật khẩu" : "SAI mật khẩu");
                    lbl_result.setForeground(ok ? new Color(0, 128, 0) : Color.RED);
                    lbl_status.setText(ok
                            ? "Mật khẩu khớp với chuỗi BCrypt đã nhập."
                            : "Mật khẩu KHÔNG khớp với chuỗi BCrypt.");
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    lbl_result.setText("");
                    lbl_status.setText(cause.getMessage());
                    JOptionPane.showMessageDialog(frm_BCrypt.this, cause.getMessage(),
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }//GEN-LAST:event_btn_verifyActionPerformed

    private void btn_registerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_registerActionPerformed
        final String username = txt_user.getText();
        final char[] pwdChars = txt_password.getPassword();
        setBusy(true);
        lbl_result.setText("");
        lbl_status.setText("Đang đăng ký tài khoản lên SQL Server...");

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    UserDao.register(username, new String(pwdChars));
                    return null;
                } finally {
                    Arrays.fill(pwdChars, '\0');
                }
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    get();
                    lbl_result.setText("ĐĂNG KÝ THÀNH CÔNG");
                    lbl_result.setForeground(new Color(0, 128, 0));
                    lbl_status.setText("Đăng ký thành công (SQL Server chỉ lưu chuỗi BCrypt 60 ký tự).");
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    lbl_result.setText("");
                    lbl_status.setText(cause.getMessage());
                    if (cause instanceof SQLException) {
                        JOptionPane.showMessageDialog(frm_BCrypt.this, "Lỗi SQL Server: " + cause.getMessage(),
                                "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(frm_BCrypt.this, cause.getMessage(),
                                "Lỗi", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        }.execute();
    }//GEN-LAST:event_btn_registerActionPerformed

    private void btn_loginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_loginActionPerformed
        final String username = txt_user.getText();
        final char[] pwdChars = txt_password.getPassword();
        setBusy(true);
        lbl_result.setText("");
        lbl_status.setText("Đang kiểm tra đăng nhập trên SQL Server...");

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                try {
                    return UserDao.login(username, new String(pwdChars));
                } finally {
                    Arrays.fill(pwdChars, '\0');
                }
            }

            @Override
            protected void done() {
                setBusy(false);
                try {
                    boolean ok = get();
                    lbl_result.setText(ok ? "ĐĂNG NHẬP THÀNH CÔNG" : "SAI USERNAME/MẬT KHẨU");
                    lbl_result.setForeground(ok ? new Color(0, 128, 0) : Color.RED);
                    lbl_status.setText(ok
                            ? "Xác thực BCrypt với SQL Server thành công."
                            : "Sai Username hoặc mật khẩu.");
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    lbl_result.setText("");
                    lbl_status.setText("Lỗi SQL Server: " + cause.getMessage());
                    JOptionPane.showMessageDialog(frm_BCrypt.this, "Lỗi SQL Server: " + cause.getMessage(),
                            "Lỗi SQL Server", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }//GEN-LAST:event_btn_loginActionPerformed

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new frm_BCrypt().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_hash;
    private javax.swing.JButton btn_login;
    private javax.swing.JButton btn_register;
    private javax.swing.JButton btn_verify;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lbl_result;
    private javax.swing.JLabel lbl_status;
    private javax.swing.JTextArea txt_hash;
    private javax.swing.JPasswordField txt_password;
    private javax.swing.JTextField txt_user;
    // End of variables declaration//GEN-END:variables
}
