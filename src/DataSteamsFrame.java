import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.stream.Collectors;

import static java.nio.file.StandardOpenOption.CREATE;

public class DataSteamsFrame extends JFrame {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {DataSteamsFrame frame = new DataSteamsFrame();});
    }
    JPanel pnlMain, pnlMenu, pnlReader;
    JButton btnQuit, btnSubmit, btnSelectText;
    JTextField txfSelectedFile, txfSearchString;
    JTextArea txaOriginalText, txaSearchedText;
    JScrollPane scrOriginalText, scrSearchedText;
    JLabel lblTitle, lblSearchString;

    Font titleFont = new Font("Sans-Serif", Font.BOLD, 40);

    File selectedFile;
    ArrayList<String> lines = new ArrayList<String>();
    ArrayList<String> searchedLines;

    public DataSteamsFrame() {
        setupMainPanel();
        setupReaderPanel();
        setupMenuPanel();
        setFrameOptions();
    }

    private void setFrameOptions() {
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int width = (int) (screen.width * .5);
        int height = (int) (screen.height * .6);
        this.setSize(width, height);
        this.setLocationRelativeTo(null);
        this.setVisible(true);
    }

    private void setupMainPanel() {
        pnlMain = new JPanel();
        pnlMain.setLayout(new BorderLayout());
        lblTitle = new JLabel("Data Streams", SwingConstants.CENTER);
        lblTitle.setFont(titleFont);
        pnlMain.add(lblTitle, BorderLayout.NORTH);
        this.add(pnlMain);
    }

    private void setupReaderPanel() {
        pnlReader = new JPanel();
        pnlReader.setLayout(new BoxLayout(pnlReader, BoxLayout.Y_AXIS));

        JPanel fileWrapper = new JPanel(new FlowLayout());
        txfSelectedFile = new JTextField(15);
        txfSelectedFile.setEditable(false);
        fileWrapper.add(txfSelectedFile);
        btnSelectText = new JButton("Select Text File");
        fileWrapper.add(btnSelectText);
        lblSearchString = new JLabel("Search String:");
        fileWrapper.add(lblSearchString);
        txfSearchString = new JTextField(15);
        fileWrapper.add(txfSearchString);

        btnSelectText.addActionListener(e -> {handleOpenFile();});

        JPanel textWrapper = new JPanel(new FlowLayout());
        txaOriginalText = new JTextArea(20, 30);
        txaOriginalText.setEditable(false);
        scrOriginalText = new JScrollPane(txaOriginalText);
        textWrapper.add(scrOriginalText);
        txaSearchedText = new JTextArea(20, 30);
        txaSearchedText.setEditable(false);
        scrSearchedText = new JScrollPane(txaSearchedText);
        textWrapper.add(scrSearchedText);

        pnlReader.add(fileWrapper);
        pnlReader.add(textWrapper);
        pnlMain.add(pnlReader, BorderLayout.CENTER);
    }

    private void setupMenuPanel() {
        pnlMenu = new JPanel(new GridBagLayout());
        btnSubmit = new JButton("Search");
        btnQuit = new JButton("Exit");

        btnSubmit.addActionListener(e -> {handleFileSearch();});
        btnQuit.addActionListener(e -> {System.exit(0);});

        pnlMenu.add(btnSubmit);
        pnlMenu.add(btnQuit);
        pnlMain.add(pnlMenu, BorderLayout.SOUTH);
    }

    private void handleOpenFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            selectedFile = chooser.getSelectedFile();
            txfSelectedFile.setText(selectedFile.getName());
        } else {
            JOptionPane.showMessageDialog(null, "File Selection Cancelled");
            return;
        }
        try {
            Path filePath = selectedFile.toPath();
            InputStream in =
                    new BufferedInputStream(Files.newInputStream(filePath, CREATE));
            BufferedReader reader =
                    new BufferedReader(new InputStreamReader(in));
            while (reader.ready()) {
                lines.add(reader.readLine());
            }
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        txaOriginalText.setText("");
        for (String line : lines) {
            txaOriginalText.append(line + "\n");
        }
    }

    private void handleFileSearch() {
        if (selectedFile == null) {
            JOptionPane.showMessageDialog(null, "Select file before searching.");
            return;
        }
        if (txfSearchString.getText().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Must enter search string.");
            return;
        }
        searchedLines = lines.stream().filter(line ->
                line.toLowerCase().contains(txfSearchString.getText().toLowerCase()))
                .collect((Collectors.toCollection(ArrayList<String>::new)));

        txaSearchedText.setText("");
        for(String line : searchedLines) {
            txaSearchedText.append(line + "\n");
        }
    }
}
