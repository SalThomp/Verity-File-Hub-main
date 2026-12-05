// one row from the files table. called FileItem so it doesn't fight with java.io.File
public record FileItem(int id, String name, String path) {}
