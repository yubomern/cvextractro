// FileTransferApplication.java
import java.io.*;
import java.util.Scanner;

public class FileTransferApplication {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 8888;
    
    public static void main(String[] args) {
        FileTransferManager transferManager = new FileTransferManager(SERVER_HOST, SERVER_PORT);
        AdvancedFileHandler fileHandler = new AdvancedFileHandler();
        Scanner scanner = new Scanner(System.in);
        
        try {
            // Connect to server
            transferManager.connectToServer();
            System.out.println("Connected to server at " + SERVER_HOST + ":" + SERVER_PORT);
            
            // Create a sample file
            String sampleFile = "sample.txt";
            fileHandler.writeFile(sampleFile, "Hello, this is a test file!\nLine 2\nLine 3");
            System.out.println("Created sample file: " + sampleFile);
            
            // Read and display file
            String content = fileHandler.readFile(sampleFile);
            System.out.println("File content:\n" + content);
            
            // Append to file
            fileHandler.appendToFile(sampleFile, "\nAppended line");
            System.out.println("Appended to file");
            
            // Send file via socket
            transferManager.sendTextFile(sampleFile);
            System.out.println("File sent to server");
            
            // Read file line by line
            System.out.println("\nReading file line by line:");
            for (String line : fileHandler.readLines(sampleFile)) {
                System.out.println("> " + line);
            }
            
            // Compress and send
            String largeFile = "large_data.txt";
            StringBuilder largeContent = new StringBuilder();
            for (int i = 0; i < 1000; i++) {
                largeContent.append("Line ").append(i).append(": Sample data\n");
            }
            fileHandler.writeFile(largeFile, largeContent.toString());
            transferManager.transferLargeFileWithCompression(largeFile, "received_large.txt");
            System.out.println("Compressed file transfer initiated");
            
            // Copy file
            fileHandler.copyFile(sampleFile, "sample_copy.txt");
            System.out.println("File copied");
            
            // Clean up
            System.out.println("\nPress Enter to clean up and exit...");
            scanner.nextLine();
            
            fileHandler.deleteFile(sampleFile);
            fileHandler.deleteFile("sample_copy.txt");
            fileHandler.deleteFile(largeFile);
            
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            transferManager.disconnect();
            scanner.close();
        }
    }
}