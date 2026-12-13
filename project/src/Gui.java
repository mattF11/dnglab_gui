//gui and file selection class
import java.awt.AWTException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.ImageCapabilities;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.image.VolatileImage;
import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.swing.JOptionPane;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerListModel;
import javax.swing.border.Border;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.filechooser.FileNameExtensionFilter;

//Classe di supporto per i colori (se non definita altrove)
// class VisioneStato {
// 	static final Color green = new Color(46, 139, 87);
// 	static final Color greenBackground = new Color(220, 245, 230);
// 	static final Color black = new Color(0, 0, 0);
// 	static final Color blackBackground = new Color(0, 0, 0);
// }

class Classe extends JFrame implements ActionListener, ChangeListener {

	// Jmenu items and Jmenu variables
	JMenuBar menuBar;
	JMenu fileMenu;
	JMenu conversionMenu;
	//JMenu helpMenu;

	// menu items
	JMenuItem loadItem;
	JMenuItem exitItem;
	JMenuItem fileItem;
//	JMenuItem installItem;
//	JMenuItem removeItem;

	// conversion
	JMenuItem startConversionItem;

	// nomi per pannello controllo
	private final JLabel Available = new JLabel("0");
	private final JLabel Finished = new JLabel("0");

	// colori del pannello
	// static final Color green = VisioneStato.green;
	// static final Color greenBackground = VisioneStato.greenBackground;
	// static final Color black = VisioneStato.black;
	// static final Color blackBackground = VisioneStato.blackBackground;

	// spinner's listed options
	final String[] valIQ = { "uncompressed", "lossless" };
	final String[] valOGR = { "true", "false" };
        final String[] valIP = { "true", "false" };
    	final String[] valThumb = { "true", "false" };

	// spinners + listed options
	final JSpinner quality = new JSpinner(new SpinnerListModel(valIQ));
	final JSpinner embedRAW = new JSpinner(new SpinnerListModel(valOGR));
        final JSpinner preview = new JSpinner(new SpinnerListModel(valIP));
    	final JSpinner thumbnail = new JSpinner(new SpinnerListModel(valThumb));

	@Override
	public VolatileImage createVolatileImage(int width, int height, ImageCapabilities caps) throws AWTException {
		return super.createVolatileImage(width, height, caps);
	}

	// get the spinners values
	public String getQualityValue() {
		return String.valueOf(quality.getValue());
	}

	// spinner to embed raw file
	public String getEmbedRawValue() {
		return String.valueOf(embedRAW.getValue());
	}

	// spinner to enable/disable preview file
	public String getPreviewValue() {
		return String.valueOf(preview.getValue());
	}

    	// spinner to enable/disable preview file
	public String getThumbnailValue() {
		return String.valueOf(thumbnail.getValue());
	}

	final JLabel InputParameters = new JLabel("Quality / Previews /EmbedRAW/ Thumbnail");
	// ultimo file o cartella selezionato
	private File selectedFileOrDir;
	public static Classe mainInstance;

	public Classe() {
		super("dnglab-gui: raw-to-dng converter");
		this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		final Toolkit kit = Toolkit.getDefaultToolkit();
		final Dimension screenSize = kit.getScreenSize();
		setSize(700, 700);

		this.setLayout(new BorderLayout());

	    // default values: quality,embed original raw,preview, thumbnail
	    quality.setValue("lossless");
	    embedRAW.setValue("false");
	    preview.setValue("false");
	    thumbnail.setValue("false");

		// Pannello di monitoraggio in alto (NORTH)
		// this.add(lookAtState(), BorderLayout.NORTH);

		// Pannello principale centrale senza JSplitPane
		final JPanel interace = new JPanel(new BorderLayout());
		final Border etched = BorderFactory.createEtchedBorder();
		final Border renameInterface = BorderFactory.createTitledBorder(etched, "INSERT DATA");
		interace.setBorder(renameInterface);

		interace.add(PannelloSpinner(), BorderLayout.NORTH);
		this.add(interace, BorderLayout.CENTER);

		// spinner's listeners
		quality.addChangeListener(this);
		embedRAW.addChangeListener(this);
	    preview.addChangeListener(this);
	    thumbnail.addChangeListener(this);

		// riferimento all'istanza principale
		mainInstance = this;

		// JMenuItem della menu-bar
		fileItem = new JMenuItem("Open File");
		exitItem = new JMenuItem("Exit");
		startConversionItem = new JMenuItem("Start");
		menuBar = new JMenuBar();
		fileMenu = new JMenu("File");
		conversionMenu = new JMenu("Conversion");
		// helpMenu = new JMenu("Help");
		// installItem = new JMenuItem("Install dnglab");
		// removeItem = new JMenuItem("Remove dnglab");

		menuBar.add(fileMenu);
		menuBar.add(conversionMenu);
		//menuBar.add(helpMenu);
		fileMenu.add(fileItem);
		fileMenu.add(exitItem);
		// helpMenu.add(removeItem);
		// helpMenu.add(installItem);

		conversionMenu.add(startConversionItem);

		// listeners for every item
		fileItem.addActionListener(this);
		exitItem.addActionListener(this);
		startConversionItem.addActionListener(this);
		// installItem.addActionListener(this);
		// removeItem.addActionListener(this);

		// kbd shortcuts
		fileItem.setMnemonic(KeyEvent.VK_F);
		exitItem.setMnemonic(KeyEvent.VK_Q);
		fileMenu.setMnemonic(KeyEvent.VK_W);
		conversionMenu.setMnemonic(KeyEvent.VK_C);

		this.setJMenuBar(menuBar);
		this.setVisible(true);
	}

	// panel to control the state
	// private JComponent lookAtState() {
	// final JPanel p = new JPanel(new GridLayout(1, 2, 5, 4));
	// p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
	// p.add(scheda("AVAILABLE", Available, green));
	// p.add(scheda("FINISHED", Finished, black));
	// return p;
	// }

	// // sheets for title,value,colore
	// private JComponent scheda(final String title, final JLabel value, final Color color) {
	// 	final JPanel p = new JPanel(new BorderLayout());
	// 	p.setBackground(color);
	// 	p.setBorder(BorderFactory.createCompoundBorder(
	// 			BorderFactory.createLineBorder(color.brighter()),
	// 			BorderFactory.createEmptyBorder(16, 16, 16, 16)));

	// 	// name of the components and dimension
	// 	final JLabel t = new JLabel(title);
	// 	t.setFont(t.getFont().deriveFont(Font.BOLD, 14f));
	// 	t.setForeground(Color.WHITE);

	// 	value.setFont(value.getFont().deriveFont(Font.BOLD, 26f));
	// 	value.setForeground(Color.WHITE);

	// 	p.add(t, BorderLayout.NORTH);
	// 	p.add(value, BorderLayout.SOUTH);
	// 	return p;
	// }

	// // thread-safe method to update the components
	// public static void aggiornaStatoGui(final int available, final int occupied, final int waiting) {
	// 	if (mainInstance != null) {
	// 		javax.swing.SwingUtilities.invokeLater(new Runnable() {
	// 			@Override
	// 			public void run() {
	// 				mainInstance.Available.setText(String.valueOf(available));
	// 			}
	// 		});
	// 	}
	// }

	// Pannello JComponent per gli spinner
	JComponent PannelloSpinner() {
		final JPanel p = new JPanel(new BorderLayout(5, 5));
		p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
		p.setPreferredSize(new Dimension(400, 100));

		final JPanel pannelloSpinner = new JPanel(new GridLayout(1, 4, 10, 10));
		pannelloSpinner.add(singleSpinner("Image Quality", quality));
		pannelloSpinner.add(singleSpinner("Original RAW", embedRAW));
	    pannelloSpinner.add(singleSpinner("Image Preview", preview));
	    	pannelloSpinner.add(singleSpinner("Image Thumbnail", thumbnail));

		p.add(pannelloSpinner, BorderLayout.CENTER);

		final JPanel viewSelection = new JPanel();
		InputParameters.setFont(InputParameters.getFont().deriveFont(Font.BOLD, 12f));
		viewSelection.add(InputParameters);
		p.add(viewSelection, BorderLayout.SOUTH);

		return p;
	}

	// single spinner definition,position
	JComponent singleSpinner(final String title, final JSpinner spinner) {
		final JPanel p = new JPanel(new BorderLayout(2, 2));
		p.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
		final JLabel t = new JLabel(title);
		t.setFont(t.getFont().deriveFont(Font.BOLD, 11f));
		p.add(t, BorderLayout.NORTH);
		p.add(spinner, BorderLayout.CENTER);
		return p;
	}

	// state changed to update input parameters
	@Override
	public void stateChanged(ChangeEvent e) {
		InputParameters.setText(
		    "Image Quality: " + quality.getValue() + ";  " +
		    " Original RAW: " + embedRAW.getValue() + ";  " +
		    " Image Preview: " + preview.getValue() + "; " +
		    " Thumbnail: " + thumbnail.getValue());
		System.out.println("Updated Values: " + InputParameters.getText());
	}

	// handling what the action does when a menu item is pressed
	@Override
	public void actionPerformed(final ActionEvent event) {
		if (event.getSource() == fileItem) {
			System.out.println("File Item opened");
			final JFileChooser fileChooser = new JFileChooser();
			fileChooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
			// file format supported by dnglab, directly from the github page
			final FileNameExtensionFilter imageFilter = new FileNameExtensionFilter(
					"Images and RAW (CR3, NEF, ARW, RAF, ORF...)",
					"tif", "tiff",
					"ari", "cr3", "cr2", "crw", "erf", "raf", "3fr",
					"kdc", "dcs", "dcr", "iiq", "mos", "mef", "mrw",
					"nef", "nrw", "orf", "rw2", "pef", "srw", "sti",
					"arw", "arq", "srf", "sr2");
			fileChooser.setFileFilter(imageFilter);
			// response is the choice
			final int response = fileChooser.showOpenDialog(null);

			// affermative choice of the file selected from the file chooser
			if (response == JFileChooser.APPROVE_OPTION) {
				final File file = fileChooser.getSelectedFile();
				selectedFileOrDir = file;
				System.out.println("Selected file: " + file.getAbsolutePath());
				// checking if file is a "normal file" and not a dir
				if (file.isFile()) {
					System.out.println("Single element selected: " +
							file.getAbsolutePath());
					// if file not normal is a directory
				} else if (file.isDirectory()) {
					System.out.println("Folder selected: " + file.getAbsolutePath());
				}
			}
		}

		// get the action from the exit item
		if (event.getSource() == exitItem) {
			if (Monitor.run) {
				JOptionPane.showMessageDialog(
						this,
						"Process unfinished, wait until the end",
						"Waiting the process...",
						JOptionPane.WARNING_MESSAGE);
			} else {
				// process finished
				System.exit(0);
			}
		}

		// get the action from install item
		// if (event.getSource() == installItem) {
		// 	// run thread for installation class
		// 	new Thread(() -> {
		// 		InstallationClass.main(new String[0]);
		// 	}).start();

		// }

		// get the action from the remove item
		// if (event.getSource() == removeItem) {
		// 	// run thread for remove class
		// 	new Thread(() -> {
		// 		RemoveClass.main(new String[0]);
		// 	}).start();
		// }

		// get the choice from the start conversion item
		if (event.getSource() == startConversionItem) {
			System.out.println("Conversion starts now!!");
		    String qualityChoice = quality.getValue().toString();
		    //old ignore case, just in case, future changes
			boolean embedRAWChoice = "true".equalsIgnoreCase(embedRAW.getValue().toString());
			boolean previewChoice = "true".equalsIgnoreCase(preview.getValue().toString());
		    	boolean thumbnailChoice = "true".equalsIgnoreCase(thumbnail.getValue().toString());
			System.out.println("Quality: " + qualityChoice
					+ ", Embed RAW: " + embedRAWChoice
					   + ", Preview: " + previewChoice
					   + ", Thumbnail: " + thumbnailChoice);

			if (selectedFileOrDir == null) {
				System.out.println("Select a file or folder.");
				return;
			}

			final File fileToConvert = selectedFileOrDir;
			final int threads = Nproc.getNprocValue();
			ExecutorService executor = Executors.newFixedThreadPool(threads);

			executor.submit(() -> {
				if (fileToConvert.isDirectory()) {
					Monitor.conversionFolder(quality,
					    embedRAWChoice, previewChoice, thumbnailChoice, fileToConvert);
				} else {
					Monitor.conversionSingle(quality,
					    embedRAWChoice, previewChoice, thumbnailChoice, fileToConvert);
				}
			});
			executor.shutdown();
		}
	}
}

// main class
class Gui {
	public static void main(final String[] args) {
		javax.swing.SwingUtilities.invokeLater(() -> new Classe());
	}
}
