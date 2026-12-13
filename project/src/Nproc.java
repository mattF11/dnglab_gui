// Run a simple command using the RunTime class,nproc command for the number of threads
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

//class that runs the nproc command
public class Nproc {

	public static int getNprocValue() {
		int nprocValue = 1;
		//try Process with runtime
		try {
			Process process = Runtime.getRuntime().exec("nproc");
			//output string
			StringBuilder outputNproc = new StringBuilder();
			//stream reader
			BufferedReader readerNproc = new BufferedReader(
					new InputStreamReader(process.getInputStream()));
			//define line as a string, then read the strings(lines) until finished(!= null)
			String line;
			while ((line = readerNproc.readLine()) != null) {
				outputNproc.append(line).append("\n");
			}
			//close reader action
			readerNproc.close();
			//exit value
			int exitVal = process.waitFor();
			if (exitVal == 0) {
				System.out.println("**************************** The Output is ******************************");
				System.out.println(outputNproc);
				nprocValue = Integer.parseInt(outputNproc.toString().trim());
			}
		}
		//handling all possibile exceptions
		catch (IOException exception) {
			exception.printStackTrace();
		} catch (InterruptedException exception) {
			exception.printStackTrace();
		} catch (NumberFormatException exception) {
			exception.printStackTrace();
		}
		//return nproc value
		return nprocValue;
	}

	//get nproc value then exit
	public static void main(String[] args) {
		getNprocValue();
		System.exit(0);
	}
}
