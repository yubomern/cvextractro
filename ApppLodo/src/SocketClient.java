// SocketClient.java
import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

public class SocketClient {
    private String host;
    private int port;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private volatile boolean connected;
    private ExecutorService executorService;
    private Consumer<String> messageHandler;
    
    public SocketClient(String host, int port) {
        this.host = host;
        this.port = port;
        this.executorService = Executors.newCachedThreadPool();
    }
    
    public void connect() throws IOException {
        socket = new Socket();
        socket.connect(new InetSocketAddress(host, port), 5000);
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        connected = true;
        
        // Start listener thread
        executorService.submit(this::listenForMessages);
    }
    
    public void sendMessage(String message) throws IOException {
        if (!connected || out == null) {
            throw new IOException("Not connected to server");
        }
        out.println(message);
    }
    
    public void sendFile(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IOException("File not found: " + filePath);
        }
        
        sendMessage("FILE:" + file.getName());
        
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                socket.getOutputStream().write(buffer, 0, bytesRead);
            }
            socket.getOutputStream().flush();
        }
    }
    
    public void receiveFile(String savePath) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(savePath)) {
            InputStream inputStream = socket.getInputStream();
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
                if (inputStream.available() == 0) {
                    // Check for end of file marker
                    break;
                }
            }
        }
    }
    
    private void listenForMessages() {
        try {
            String message;
            while (connected && (message = in.readLine()) != null) {
                if (messageHandler != null) {
                    messageHandler.accept(message);
                }
                
                if (message.startsWith("FILE:")) {
                    handleFileTransfer(message.substring(5));
                }
            }
        } catch (IOException e) {
            if (connected) {
                System.err.println("Connection lost: " + e.getMessage());
            }
        } finally {
            disconnect();
        }
    }
    
    private void handleFileTransfer(String fileName) {
        // Handle incoming file transfer
        String savePath = "received_" + fileName;
        try {
            receiveFile(savePath);
            if (messageHandler != null) {
                messageHandler.accept("File received: " + savePath);
            }
        } catch (IOException e) {
            System.err.println("Error receiving file: " + e.getMessage());
        }
    }
    
    public void setMessageHandler(Consumer<String> handler) {
        this.messageHandler = handler;
    }
    
    public void disconnect() {
        connected = false;
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
        executorService.shutdown();
    }
    
    public boolean isConnected() {
        return connected && socket != null && socket.isConnected() && !socket.isClosed();
    }
}