
// FileTransferManager.java
import java.io.*;
import java.nio.file.*;
import java.util.concurrent.*;
import java.util.logging.*;

public class FileTransferManager {
    private static final Logger LOGGER = Logger.getLogger(FileTransferManager.class.getName());
    private final AdvancedFileHandler fileHandler;
    private final SocketClient socketClient;
    private final ExecutorService transferExecutor;
    
    public FileTransferManager(String serverHost, int serverPort) {
        this.fileHandler = new AdvancedFileHandler();
        this.socketClient = new SocketClient(serverHost, serverPort);
        this.transferExecutor = Executors.newFixedThreadPool(3);
        
        setupMessageHandling();
    }
    
    private void setupMessageHandling() {
        socketClient.setMessageHandler(message -> {
            LOGGER.info("Received: " + message);
            // Process different message types
            if (message.startsWith("TRANSFER:")) {
                handleTransferRequest(message.substring(9));
            }
        });
    }
    
    public void connectToServer() throws IOException {
        socketClient.connect();
        LOGGER.info("Connected to server");
    }
    
    public void sendTextFile(String filePath) throws IOException {
        if (!fileHandler.fileExists(filePath)) {
            throw new IOException("File does not exist: " + filePath);
        }
        
        String content = fileHandler.readFile(filePath);
        socketClient.sendMessage("TEXT:" + new File(filePath).getName());
        socketClient.sendMessage(content);
        LOGGER.info("Text file sent: " + filePath);
    }
    
    public void sendBinaryFile(String filePath) throws IOException {
        transferExecutor.submit(() -> {
            try {
                socketClient.sendFile(filePath);
                LOGGER.info("Binary file sent: " + filePath);
            } catch (IOException e) {
                LOGGER.severe("Failed to send file: " + e.getMessage());
            }
        });
    }
    
    public void receiveAndSaveFile(String fileName, String savePath) throws IOException {
        socketClient.receiveFile(savePath);
        LOGGER.info("File saved: " + savePath);
    }
    
    public void transferLargeFileWithCompression(String sourcePath, String destPath) 
            throws IOException {
        transferExecutor.submit(() -> {
            try {
                // Compress before sending
                String tempPath = sourcePath + ".gz";
                String content = fileHandler.readFile(sourcePath);
                fileHandler.compressAndWrite(tempPath, content);
                
                // Send compressed file
                socketClient.sendFile(tempPath);
                
                // Clean up temp file
                fileHandler.deleteFile(tempPath);
                
                LOGGER.info("Compressed file transferred: " + sourcePath);
            } catch (IOException e) {
                LOGGER.severe("Compressed transfer failed: " + e.getMessage());
            }
        });
    }
    
    private void handleTransferRequest(String fileName) {
        LOGGER.info("Transfer request received for: " + fileName);
        // Implement custom transfer logic here
    }
    
    public void disconnect() {
        socketClient.disconnect();
        transferExecutor.shutdown();
        try {
            if (!transferExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                transferExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            transferExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        LOGGER.info("Disconnected from server");
    }
}