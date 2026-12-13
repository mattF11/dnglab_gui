import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import javax.swing.JSpinner;

//monitor class implements a runnable interface
class Monitor implements Runnable {
	// variabili del monitor
	boolean ConversionCompletedSingle;
	boolean ConversionCompletedFolder;
	boolean embedRAW;
	boolean preview;
	boolean thumbnail;
	String outputName;
	String quality;
	// volatile is used because threads will see the correct value unlike the
	// "normal" bool
	static volatile boolean run = false;

	private JSpinner qualitySpinner;
	//private JSpinner thumbnailSpinner;
	private File targetFile;

	public Monitor(JSpinner qualitySpinner, boolean embedRAW, boolean preview, boolean thumbnail,
			File targetFile) {
		this.qualitySpinner = qualitySpinner;
		this.embedRAW = embedRAW;
		this.preview = preview;
		this.targetFile = targetFile;
	    //this.thumbnailSpinner = thumbnailSpinner;
	    this.thumbnail = thumbnail;
	    

	}

	@Override
	public void run() {
		if (targetFile == null) {
			return;
		}
		if (targetFile.isDirectory()) {
			conversionFolder(qualitySpinner, embedRAW, preview, thumbnail, targetFile);
		} else {
			conversionSingle(qualitySpinner, embedRAW, preview, thumbnail, targetFile);
		}
	}

	// single file conversion(used for every file of the folder)
	public static void conversionSingle(JSpinner quality, boolean embedRaw,
			boolean preview, boolean thumbnail, File file) {

		// main instance not there means no window
		if (Classe.mainInstance == null) {
			System.out.println("Window not initialised.");
			return;
		}

		// file is null when it doesn't exist
		if (file == null || !file.exists()) {
			// no file, no selection
			System.out.println("No file selected.");
			return;
		}

		run = true;
		try {
			// get the spinner values, the parameters selected for the conversion
			String spinnerQuality = String.valueOf(Classe.mainInstance.quality.getValue());
			String spinnerEmbedRAW = String.valueOf(Classe.mainInstance.embedRAW.getValue());
			String spinnerPreview = String.valueOf(Classe.mainInstance.preview.getValue());
			String spinnerThumbnail = String.valueOf(Classe.mainInstance.preview.getValue());

			// check if the file aleady exists
			String fileName = file.getName();
			String baseName;

			int point = fileName.lastIndexOf('.');
			if (point > 0) {
				baseName = fileName.substring(0, point);
			} else {
				baseName = fileName;
			}

			File outputFile = new File(file.getParentFile(), baseName + ".dng");

			// the conversion of the file into dng alreasy exists
			if (outputFile.exists()) {
				// skip conversion
				System.out.println("Skip: " + outputFile.getAbsolutePath());
				return;
			}
			// single string as command with the variables used as "command flags"
		    String command = "dnglab convert -c " + spinnerQuality + " " +
				     "--dng-preview" + " " + spinnerPreview + " " + "--embed-raw" +
				     " " + spinnerEmbedRAW + " " +
				     "--dng-thumbnail" + " " + spinnerThumbnail + " "
				     + file.getAbsolutePath() + " "
				     + outputFile.getAbsolutePath();

			// absolute path makes possible the usage of the command from another directory
			System.out.println("\nCommand: " + command);

			// try: process + buffer reader
			Process process = Runtime.getRuntime().exec(command);

			// output reader
			try (BufferedReader outputReader = new BufferedReader(
					new InputStreamReader(process.getInputStream()));
					BufferedReader errorReader = new BufferedReader(
							new InputStreamReader(process.getErrorStream()))) {
				String line;
				while ((line = outputReader.readLine()) != null) {
					System.out.println("dnglab " + line);
				}
				while ((line = errorReader.readLine()) != null) {
					System.out.println("dnglab " + line);
				}
			}

			// wait for the process to exit properly
			int exit = process.waitFor();
			System.out.println("Exit code: " + exit);
		} catch (Exception e) {
			// prints the stacktrace produced by running the program
			e.printStackTrace();
		} finally {
			run = false;
		}
	}

	/////////////////////////////////////////////////////////////////////////////////////////////
	// Folder conversion thanks to ExecutorService, practically the same code +
	// some differences to adapt the usage
	public synchronized static void conversionFolder(JSpinner qualitySpinner, boolean embedRaw,
			boolean preview, boolean spinner, File folder) {

		// main instance not there means no window
		if (Classe.mainInstance == null) {
			System.out.println("Window not initialised.");
			return;
		}

		// check the folder and if the folder exists or is a directory or not
		if (folder == null || !folder.exists() || !folder.isDirectory()) {
			System.out.println("No folder selected.");
			return;
		}

		// array of files made by abstract pathnames whose length must be
		// more than zero as, dir is a file and dir made up of entries
		File files[] = folder.listFiles(File::isFile);
		if (files == null || files.length == 0) {
			// equivalence to no file found which means empty folder
			System.out.println("Folder is empty.");
			return;
		}

		System.out.println("Starting conversion of: " + files.length + " file.");

		// using executor service to have a fixed number of threads limited by nproc
		int threads = Nproc.getNprocValue();
		if (threads < 1) {
			// minimum one
			threads = 1;
		}
		// threads > number
		if (threads > files.length) {
			threads = files.length;
		}
		run = true;
		// executor service to the number of threads, nproc at a time and needs
		// to change run value to true(to know what it does + future monitor
		// implementaiton/viewer)
		ExecutorService executor = Executors.newFixedThreadPool(threads);
		try {
			// process files in chunks of 16(in my case,nproc number) of
			// up to nproc threads and wait for each chunk to finish,
			// 16+1 as upper limit,end
			int i = 0;
			int upperLimit;

			while (i < files.length) {
				do {
					upperLimit = i + threads;
					int end = Math.min(i + threads, files.length);
					Collection<Callable<Void>> job = new ArrayList<>();
					// unlike intermediate versions with an if
					// that can't "go from start to end in a
					// ringle run, having only the variable i is limiting to the current i position"
					int num = i;
					while (num < end) {
						final File singleFile = files[num];
						job.add(() -> {
							// the same old conversion type with
							// input parameters passed
							conversionSingle(qualitySpinner,
									embedRaw, preview, spinner,
									singleFile);
							return null;
						});
						num++;
					}
					// restart the next chunk of jobs
					List<Future<Void>> next = executor.invokeAll(job);
					next.stream().forEach(future -> {
						try {
							future.get();
						} catch (Exception e) {
							e.printStackTrace();
						}
					});
					i += threads;
				} while (false);
			}

		} catch (Exception e) {
			// prints the stacktrace produced by running the program
			e.printStackTrace();
		} finally {
			run = false;
			// kill all the threads
			executor.shutdown();
		}
	}

	public static void main(String[] args) {
		JSpinner qualitySpinner = (Classe.mainInstance != null) ? Classe.mainInstance.quality : null;
		boolean embedRawVal = false;
		boolean previewVal = false;
	    boolean thumbnail = false;
		File targetFolder = new File("path/of/folder");

		conversionFolder(qualitySpinner, embedRawVal, previewVal, thumbnail, targetFolder);
	}
}

// OLDER CLASS: WITHOUT NPROC CORRECTION(stops at n proc images and then
// continue with another chunk)
// //monitor class implements a runnable interface
// class Monitor implements Runnable {
// // variabili del monitor
// boolean ConversionCompletedSingle;
// boolean ConversionCompletedFolder;
// boolean embedRAW;
// boolean preview;
// String outputName;
// String quality;
// // volatile is used because threads will see the correct value unlike the
// // "normal" bool
// static volatile boolean run = false;

// private JSpinner qualitySpinner;
// private File targetFile;

// public Monitor(JSpinner qualitySpinner, boolean embedRAW, boolean preview,
// File targetFile) {
// this.qualitySpinner = qualitySpinner;
// this.embedRAW = embedRAW;
// this.preview = preview;
// this.targetFile = targetFile;
// }

// @Override
// public void run() {
// if (targetFile == null) {
// return;
// }
// if (targetFile.isDirectory()) {
// conversionFolder(qualitySpinner, embedRAW, preview, targetFile);
// } else {
// conversionSingle(qualitySpinner, embedRAW, preview, targetFile);
// }
// }

// // single file conversion(used for every file of the folder)
// public synchronized static void conversionSingle(JSpinner quality, boolean
// embedRaw,
// boolean preview, File file) {

// // main instance not there means no window
// if (Classe.mainInstance == null) {
// System.out.println("Window not initialised.");
// return;
// }

// // file is null when it doesn't exist
// if (file == null || !file.exists()) {
// // no file, no selection
// System.out.println("No file selected.");
// return;
// }

// run = true;
// try {
// // output file name needed by the command
// File outputName = file;
// // get the spinner values, the parameters selected for the conversion
// String spinnerQuality =
// String.valueOf(Classe.mainInstance.quality.getValue());
// String spinnerEmbedRAW =
// String.valueOf(Classe.mainInstance.embedRAW.getValue());
// String spinnerPreview =
// String.valueOf(Classe.mainInstance.preview.getValue());

// //check if the file aleady exists
// String fileName = file.getName();
// String baseName;

// int point = fileName.lastIndexOf('.');
// if (point > 0) {
// baseName = fileName.substring(0, point);
// } else {
// baseName = fileName;
// }

// File outputFile = new File(file.getParentFile(), baseName + ".dng");

// //the conversion of the file into dng alreasy exists
// if (outputFile.exists()) {
// //skip conversion
// System.out.println("Skip: " + outputFile.getAbsolutePath());
// return;
// }
// // single string as command with the variables used as "command flags"
// String command = "dnglab convert -c " + spinnerQuality + " " +
// "--dng-preview" + " " + spinnerPreview + " " + "--embed-raw" +
// " " + spinnerEmbedRAW + " " + file.getAbsolutePath() + " "
// + outputName.getAbsolutePath();

// // absolute path makes possible the usage of the command from another
// directory
// System.out.println("\nCommand: " + command);

// // try: process + buffer reader
// Process process = Runtime.getRuntime().exec(command);

// // output reader
// try (BufferedReader outputReader = new BufferedReader(
// new InputStreamReader(process.getInputStream()));
// BufferedReader errorReader = new BufferedReader(
// new InputStreamReader(process.getErrorStream()))) {
// String line;
// while ((line = outputReader.readLine()) != null) {
// System.out.println("dnglab " + line);
// }
// while ((line = errorReader.readLine()) != null) {
// System.out.println("dnglab " + line);
// }
// }

// // wait for the process to exit properly
// int exit = process.waitFor();
// System.out.println("Exit code: " + exit);
// } catch (Exception e) {
// // prints the stacktrace produced by running the program
// e.printStackTrace();
// } finally {
// run = false;
// }
// }

// /////////////////////////////////////////////////////////////////////////////////////////////////
// // Folder conversion thanks to ExecutorService, practically the same code +
// // some differences to adapt the usage
// public synchronized static void conversionFolder(JSpinner qualitySpinner,
// boolean embedRaw,
// boolean preview, File folder) {

// // main instance not there means no window
// if (Classe.mainInstance == null) {
// System.out.println("Window not initialised.");
// return;
// }

// // check the folder and if the folder exists or is a directory or not
// if (folder == null || !folder.exists() || !folder.isDirectory()) {
// System.out.println("No folder selected.");
// return;
// }

// // array of files made by abstract pathnames whose length must be
// // more than zero as, dir is a file and dir made up of entries
// File files[] = folder.listFiles(File::isFile);
// if (files == null || files.length == 0) {
// // equivalence to no file found which means empty folder
// System.out.println("Folder is empty.");
// return;
// }

// System.out.println("Starting conversion of: " + files.length + " file.");

// run = true;
// // using executor service to have a fixed number of threads equals to
// // the number of files, each thread for a file
// ExecutorService executor = Executors.newFixedThreadPool(files.length);

// try {
// // for single file of files, convert based on the parameters
// for (File singleFile : files) {
// executor.submit(() -> {
// conversionSingle(qualitySpinner, embedRaw, preview, singleFile);
// });
// }
// } finally {
// // kill all the threads
// executor.shutdown();
// }
// }

// public static void main(String[] args) {
// JSpinner qualitySpinner = (Classe.mainInstance != null) ?
// Classe.mainInstance.quality : null;
// boolean embedRawVal = false;
// boolean previewVal = false;
// File targetFolder = new File("path/of/folder");

// conversionFolder(qualitySpinner, embedRawVal, previewVal, targetFolder);
// }
// }
