// Run a simple command using the RunTime class, modified from geeks for geeks
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;


// class that runs INSTALL script
// public class InstallationClass {

//     public static void installation() {
//         ScriptRunner.runScriptFromJar("/scripts/install.sh");
//     }

//     public static void main(String[] args) {
//         installation();
//     }
// }


//complete version prior to the ScriptRunner.java
//class that runs INSTALL script
public class InstallationClass {
    public static void main(String[] args)
    {
	//try Process with runtime
        try {
            Process process = Runtime.getRuntime().exec("scripts/install.sh");
	    //Process process = Runtime.getRuntime().exec("install.sh");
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
                System.out.println("**************************** The Output is ******************************");
                System.out.println(output);
                System.exit(0);
            }
        }

//handling all possibile exceptions
        catch (IOException exception) {
            exception.printStackTrace();
        }
        catch (InterruptedException exception) {
            exception.printStackTrace();
        }
    }
}
