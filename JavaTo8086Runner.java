import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class JavaTo8086Runner {

    public static void main(String[] args) {
        if (args.length < 2) {
            System.err.println("Usage: java JavaTo8086Runner <input.java> <output.asm>");
            System.exit(1);
        }

        Path inputPath = Paths.get(args[0]);
        Path outputPath = Paths.get(args[1]);

        try {
            byte[] rawBytes = Files.readAllBytes(inputPath);
            String javaSource = new String(rawBytes, StandardCharsets.UTF_8);

            MiniJavaTo8086 translator = new MiniJavaTo8086();
            String asmCode = translator.translate(javaSource);

            if (outputPath.getParent() != null) {
                Files.createDirectories(outputPath.getParent());
            }

            Files.write(outputPath, asmCode.getBytes(StandardCharsets.UTF_8));
            System.out.println("Successfully generated: " + outputPath.toAbsolutePath());
        } catch (IOException ex) {
            System.err.println("File error: " + ex.getMessage());
            System.exit(1);
        } catch (IllegalArgumentException ex) {
            System.err.println("Translation error: " + ex.getMessage());
            System.exit(1);
        }
    }
}