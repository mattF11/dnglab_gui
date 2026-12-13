// Run a simple command using the RunTime class, modified from geeks for geeks
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;


// class that runs REMOVE script
// public class RemoveClass {
//     public static void remove() {
//         ScriptRunner.runScriptFromJar("/scripts/remove.sh");
//     }

//     public static void main(String[] args) {
//         remove();
//     }
// }

//class that runs REMOVE script
public class RemoveClass {
    public static void main(String[] args)
    {
	//try Process with runtime
        try {
            //Process process = Runtime.getRuntime().exec("scripts/remove.sh");
	    Process process = Runtime.getRuntime().exec("remove.sh");
	    //output string
            StringBuilder output = new StringBuilder();
	    //stream reader 
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
	    //define line as a string, then read the strings(lines) until finished(!= null)
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line + "\n");
            }

	    //exit value
            int exitVal = process.waitFor();
            if (exitVal == 0) {
                IO.println("**************************** The Output is ******************************");
                IO.println(output);
                System.exit(0);
            }
        }

//handling exceptions
        catch (IOException exception) {
            exception.printStackTrace();
        }
        catch (InterruptedException exception) {
            exception.printStackTrace();
        }
    }
}
