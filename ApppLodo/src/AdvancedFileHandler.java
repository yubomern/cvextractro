// AdvancedFileHandler.java
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class AdvancedFileHandler implements FileOperations {
    private static final int BUFFER_SIZE = 8192;
    
    @Override
    public void writeFile(String path, String content) throws IOException {
        Path filePath = Paths.get(path);
        createDirectoriesIfNeeded(filePath);
        Files.write(filePath, content.getBytes(StandardCharsets.UTF_8), 
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }
    
    @Override
    public String readFile(String path) throws IOException {
        return new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);
    }
    
    @Override
    public List<String> readLines(String path) throws IOException {
        return Files.readAllLines(Paths.get(path), StandardCharsets.UTF_8);
    }
    
    @Override
    public void appendToFile(String path, String content) throws IOException {
        Path filePath = Paths.get(path);
        createDirectoriesIfNeeded(filePath);
        Files.write(filePath, content.getBytes(StandardCharsets.UTF_8), 
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
    
    @Override
    public void copyFile(String source, String dest) throws IOException {
        Path sourcePath = Paths.get(source);
        Path destPath = Paths.get(dest);
        createDirectoriesIfNeeded(destPath);
        Files.copy(sourcePath, destPath, StandardCopyOption.REPLACE_EXISTING);
    }
    
    @Override
    public void deleteFile(String path) throws IOException {
        Files.deleteIfExists(Paths.get(path));
    }
    
    @Override
    public boolean fileExists(String path) {
        return Files.exists(Paths.get(path));
    }
    
    private void createDirectoriesIfNeeded(Path path) throws IOException {
        Path parent = path.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }
    }
    
    // Advanced methods
    public void writeWithBuffer(String path, String content) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(path), 
                StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            writer.write(content);
            writer.flush();
        }
    }
    
    public String readWithBuffer(String path) throws IOException {
        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(path), 
                StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
        }
        return content.toString();
    }
    
    public void compressAndWrite(String path, String content) throws IOException {
        try (GZIPOutputStream gzipOut = new GZIPOutputStream(
                new FileOutputStream(path))) {
            gzipOut.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }
    
    public String readAndDecompress(String path) throws IOException {
        try (GZIPInputStream gzipIn = new GZIPInputStream(
                new FileInputStream(path));
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[BUFFER_SIZE];
            int len;
            while ((len = gzipIn.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }
            return baos.toString(StandardCharsets.UTF_8);
        }
    }
}