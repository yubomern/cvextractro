// FileOperations.java
import java.io.*;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Collectors;

public interface FileOperations {
    void writeFile(String path, String content) throws IOException;
    String readFile(String path) throws IOException;
    List<String> readLines(String path) throws IOException;
    void appendToFile(String path, String content) throws IOException;
    void copyFile(String source, String dest) throws IOException;
    void deleteFile(String path) throws IOException;
    boolean fileExists(String path);
}