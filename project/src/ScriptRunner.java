import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

//extract the .sh script inside the .jar file to exec the script using runtime exec
public class ScriptRunner {
	public static void runScriptFromJar(String resourcePath) {
		try {
			InputStream input = ScriptRunner.class.getResourceAsStream(resourcePath);
			if (input == null) {
				System.out.println("Resource not found in JAR: " + resourcePath);
				return;
			}

		    //creates a temporary file on file system to make it
			File temporaryScript = File.createTempFile("dnglab-script-", ".sh");
			Files.copy(input, temporaryScript.toPath(), StandardCopyOption.REPLACE_EXISTING);
			input.close();

			boolean executableSet = temporaryScript.setExecutable(true);
			temporaryScript.deleteOnExit();

			if (!executableSet) {
				System.out.println(
						"Impossibile because of permissions: " + temporaryScript.getAbsolutePath());
			}

			Process process = Runtime.getRuntime().exec(temporaryScript.getAbsolutePath());

			StringBuilder output = new StringBuilder();
			try (BufferedReader reader = new BufferedReader(
					new InputStreamReader(process.getInputStream()))) {
				String line;
				while ((line = reader.readLine()) != null) {
					output.append(line).append("\n");
				}
			}

			int exitVal = process.waitFor();
			System.out.println("Exit code: " + exitVal);
			if (output.length() > 0) {
				System.out.println(output);
			}
		} catch (IOException | InterruptedException exception) {
			exception.printStackTrace();
		}
	}
}
