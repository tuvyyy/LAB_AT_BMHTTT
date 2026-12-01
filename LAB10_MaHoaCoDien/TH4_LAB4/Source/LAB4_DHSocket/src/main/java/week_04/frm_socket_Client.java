package week_04;

import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.concurrent.ExecutionException;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

public class frm_socket_Client extends javax.swing.JFrame {

    private SocketProtocol.Channel channel; // null = chưa kết nối

    public frm_socket_Client() {
        initComponents();
        setLocationRelativeTo(null);
        setDisconnectedState();
    }

    private void setDisconnectedState() {
        txt_host.setEnabled(true);
        txt_port.setEnabled(true);
        btn_connect.setEnabled(true);
        btn_send.setEnabled(false);
        btn_disconnect.setEnabled(false);
    }

    private void setConnectingState() {
        txt_host.setEnabled(false);
        txt_port.setEnabled(false);
        btn_connect.setEnabled(false);
        btn_send.setEnabled(false);
        btn_disconnect.setEnabled(false);
    }

    private void setConnectedState() {
        txt_host.setEnabled(false);
        txt_port.setEnabled(false);
        btn_connect.setEnabled(false);
        btn_send.setEnabled(true);
        btn_disconnect.setEnabled(true);
    }

    private void appendLog(String line) {
        txt_log.append(line + "\n");
        txt_log.setCaretPosition(txt_log.getDocument().getLength());
    }

    private void closeChannelQuietly() {
        if (channel != null) {
            try {
                channel.close();
            } catch (Exception ignored) {
            }
            channel = null;
        }
    }

    @Override
    public void dispose() {
        if (channel != null) {
            closeChannelQuietly();
            HistoryDao.tryInsert("Client", "DISCONNECT", "SUCCESS");
        }
        super.dispose();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        txt_host = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txt_port = new javax.swing.JTextField();
        btn_connect = new javax.swing.JButton();
        btn_disconnect = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txt_message = new javax.swing.JTextArea();
        btn_send = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        txt_log = new javax.swing.JTextArea();
        lbl_status = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Socket Client - DH + AES-GCM");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("TCP SOCKET CLIENT (DIFFIE-HELLMAN + AES-GCM)");

        jLabel2.setText("Server IP:");

        txt_host.setText("127.0.0.1");

        jLabel3.setText("Port:");

        txt_port.setText("12345");

        btn_connect.setText("Connect");
        btn_connect.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_connectActionPerformed(evt);
            }
        });

        btn_disconnect.setText("Disconnect");
        btn_disconnect.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_disconnectActionPerformed(evt);
            }
        });

        jLabel4.setText("Thông điệp:");

        txt_message.setColumns(20);
        txt_message.setLineWrap(true);
        txt_message.setRows(3);
        jScrollPane1.setViewportView(txt_message);

        btn_send.setText("Send to Server");
        btn_send.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_sendActionPerformed(evt);
            }
        });

        jLabel5.setText("Nhật ký phía Client:");

        txt_log.setEditable(false);
        txt_log.setColumns(20);
        txt_log.setLineWrap(true);
        txt_log.setRows(3);
        jScrollPane2.setViewportView(txt_log);

        lbl_status.setText("Chưa kết nối.");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 640, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(6, 6, 6)
                        .addComponent(txt_host, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(6, 6, 6)
                        .addComponent(txt_port, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(btn_connect, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(btn_disconnect, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane1)
                    .addComponent(btn_send, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane2)
                    .addComponent(lbl_status, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txt_host, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txt_port, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_connect, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_disconnect, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 74, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(btn_send, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(lbl_status, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btn_connectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_connectActionPerformed
        final String host = txt_host.getText().trim();
        final int port;
        try {
            if (host.isEmpty()) {
                throw new IllegalArgumentException("Server IP không được để trống.");
            }
            port = Integer.parseInt(txt_port.getText().trim());
            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException("Port phải nằm trong khoảng 1 - 65535.");
            }
        } catch (Exception ex) {
            HistoryDao.tryInsert("Client", "CONNECT", "FAIL");
            JOptionPane.showMessageDialog(this, "Thông tin kết nối không hợp lệ: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        setConnectingState();
        lbl_status.setText("Đang kết nối tới " + host + ":" + port + "...");

        new SwingWorker<SocketProtocol.Channel, Void>() {
            private String fingerprint;

            @Override
            protected SocketProtocol.Channel doInBackground() throws Exception {
                Socket socket = new Socket();
                try {
                    socket.connect(new InetSocketAddress(host, port), 5000);
                    SocketProtocol.Channel ch = SocketProtocol.client(socket); // bắt tay Diffie-Hellman
                    fingerprint = ch.keyFingerprint();
                    return ch;
                } catch (Exception ex) {
                    try {
                        socket.close();
                    } catch (Exception ignored) {
                    }
                    throw ex;
                }
            }

            @Override
            protected void done() {
                try {
                    channel = get();
                    appendLog("Đã kết nối " + host + ":" + port + " | vân tay khóa AES = " + fingerprint);
                    setConnectedState();
                    lbl_status.setText("Đã kết nối. "
                            + HistoryDao.tryInsert("Client", "CONNECT " + host + ":" + port, "SUCCESS"));
                } catch (Exception ex) {
                    Throwable cause = ex instanceof ExecutionException && ex.getCause() != null
                            ? ex.getCause() : ex;
                    closeChannelQuietly();
                    setDisconnectedState();
                    lbl_status.setText("Kết nối thất bại.");
                    HistoryDao.tryInsert("Client", "CONNECT", "FAIL");
                    JOptionPane.showMessageDialog(frm_socket_Client.this,
                            "Không kết nối được (Server đã Start chưa?): " + cause.getMessage(),
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }//GEN-LAST:event_btn_connectActionPerformed

    private void btn_sendActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_sendActionPerformed
        if (channel == null) {
            JOptionPane.showMessageDialog(this, "Chưa kết nối tới Server.");
            setDisconnectedState();
            return;
        }
        final String message = txt_message.getText();
        if (message.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy nhập thông điệp.");
            return;
        }
        final SocketProtocol.Channel currentChannel = channel;
        btn_send.setEnabled(false);
        lbl_status.setText("Đang mã hóa và gửi thông điệp...");

        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                return currentChannel.send(message);
            }

            @Override
            protected void done() {
                try {
                    String ciphertext = get();
                    appendLog("Đã gửi ciphertext: " + ciphertext);
                    if (channel != null) {
                        btn_send.setEnabled(true);
                    }
                    lbl_status.setText("Đã gửi " + message.length() + " ký tự. "
                            + HistoryDao.tryInsert("Client", "SEND", "SUCCESS"));
                } catch (Exception ex) {
                    Throwable cause = ex instanceof ExecutionException && ex.getCause() != null
                            ? ex.getCause() : ex;
                    HistoryDao.tryInsert("Client", "SEND", "FAIL");
                    if (cause instanceof java.io.IOException) {
                        closeChannelQuietly();
                        setDisconnectedState();
                        appendLog("Mất kết nối tới Server.");
                        lbl_status.setText("Mất kết nối tới Server.");
                    } else if (channel != null) {
                        btn_send.setEnabled(true);
                        lbl_status.setText("Gửi thông điệp thất bại.");
                    }
                    JOptionPane.showMessageDialog(frm_socket_Client.this, cause.getMessage(),
                            "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }//GEN-LAST:event_btn_sendActionPerformed

    private void btn_disconnectActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_disconnectActionPerformed
        closeChannelQuietly();
        appendLog("Đã ngắt kết nối.");
        setDisconnectedState();
        lbl_status.setText("Đã ngắt kết nối. " + HistoryDao.tryInsert("Client", "DISCONNECT", "SUCCESS"));
    }//GEN-LAST:event_btn_disconnectActionPerformed

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> {
            new frm_socket_Client().setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_connect;
    private javax.swing.JButton btn_disconnect;
    private javax.swing.JButton btn_send;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lbl_status;
    private javax.swing.JTextField txt_host;
    private javax.swing.JTextArea txt_log;
    private javax.swing.JTextArea txt_message;
    private javax.swing.JTextField txt_port;
    // End of variables declaration//GEN-END:variables
}
