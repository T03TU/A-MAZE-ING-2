package maze;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

final class ResourcePaths {
    private ResourcePaths() {
    }

    static Path projectDirectory() {
        Path startingDirectory = Paths.get(System.getProperty("user.dir", ".")).toAbsolutePath().normalize();
        for (Path directory = startingDirectory; directory != null; directory = directory.getParent()) {
            Path candidate = directory.resolve("A_MAZE_ING");
            if (Files.isDirectory(candidate.resolve("resources"))) {
                return candidate.toAbsolutePath().normalize();
            }
            if (Files.isDirectory(directory.resolve("resources"))) {
                return directory.toAbsolutePath().normalize();
            }
        }
        return startingDirectory.resolve("A_MAZE_ING").toAbsolutePath().normalize();
    }

    static String resourcePath(String fileName) {
        return projectDirectory().resolve("resources").resolve(fileName).toString();
    }
}
