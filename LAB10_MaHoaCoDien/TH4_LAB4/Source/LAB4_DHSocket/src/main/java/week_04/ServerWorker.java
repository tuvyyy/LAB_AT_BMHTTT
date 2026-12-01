package week_04;

import java.io.EOFException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.function.Consumer;

/**
 * Chạy server socket ở LUỒNG NỀN để giao diện frm_socket_Server không bị treo.
 * Mọi thông báo được gửi về form qua hàm log (form tự đưa vào JTextArea qua EDT).
 */
public final class ServerWorker {

    private final int port;
    private final Consumer<String> log;
    private ServerSocket serverSocket;
    private volatile Socket activeClient;
    private volatile boolean running;
    private Thread workerThread;

    public ServerWorker(int port, Consumer<String> log) {
        this.port = port;
        this.log = log;
    }

    public synchronized void start() throws Exception {
        if (running) {
            return;
        }
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("Port phải nằm trong khoảng 1 - 65535.");
        }
        serverSocket = new ServerSocket(port); // lỗi ngay nếu cổng đang bị chương trình khác dùng
        running = true;
        workerThread = new Thread(this::loop, "server-" + port);
        workerThread.setDaemon(true);
        workerThread.start();
        log.accept("Server đang nghe cổng " + port + ". Chờ client...");
    }

    public synchronized void stop() {
        running = false;
        Socket client = activeClient;
        if (client != null) {
            try {
                client.close();
            } catch (Exception ignored) {
            }
        }
        if (serverSocket != null) {
            try {
                serverSocket.close(); // làm accept() thoát ra và giải phóng cổng ngay
            } catch (Exception ignored) {
            }
        }
        if (workerThread != null && workerThread != Thread.currentThread()) {
            try {
                workerThread.join(1500);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public boolean isRunning() {
        return running;
    }

    private void loop() {
        while (running) {
            try (Socket socket = serverSocket.accept()) {
                activeClient = socket;
                try (SocketProtocol.Channel ch = SocketProtocol.server(socket)) {
                    log.accept("Client kết nối: " + socket.getRemoteSocketAddress()
                            + " | vân tay khóa AES = " + ch.keyFingerprint());
                    HistoryDao.tryInsert("Server", "ACCEPT " + socket.getRemoteSocketAddress(), "SUCCESS");
                    while (running) {
                        String plain = ch.receive();
                        log.accept("Ciphertext: " + ch.lastCiphertext);
                        log.accept("Plaintext : " + plain);
                        HistoryDao.tryInsert("Server", "RECEIVE", "SUCCESS");
                    }
                } finally {
                    activeClient = null;
                }
            } catch (EOFException ex) {
                log.accept("Client đã ngắt kết nối.");
                HistoryDao.tryInsert("Server", "CLIENT_DISCONNECT", "SUCCESS");
            } catch (Exception ex) {
                if (running) {
                    log.accept("Lỗi: " + ex.getMessage());
                }
            }
        }
        log.accept("Server đã dừng.");
    }
}
