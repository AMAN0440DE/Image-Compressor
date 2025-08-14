import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.FileImageOutputStream;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.text.DecimalFormat;

public class ImageCompressorApp extends JFrame {

    // UI Components
    private JLabel previewLabel;
    private JLabel statusLabel;
    private JProgressBar progressBar;
    private JButton selectButton;
    private JButton compressButton;
    private JSlider qualitySlider;
    private JLabel originalSizeLabel;
    private JLabel compressedSizeLabel;
    private JLabel savingsLabel;

    // Application State
    private File selectedFile;
    private BufferedImage originalImage;
    private File compressedFile;

    public ImageCompressorApp() {
        // Window setup
        setTitle("Java Image Compressor");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Main content panel with border
        JPanel contentPane = new JPanel(new BorderLayout(10, 10));
        contentPane.setBorder(new EmptyBorder(15, 15, 15, 15));
        contentPane.setBackground(new Color(240, 240, 240));
        setContentPane(contentPane);

        // Create UI sections
        contentPane.add(createTopPanel(), BorderLayout.NORTH);
        contentPane.add(createPreviewPanel(), BorderLayout.CENTER);
        contentPane.add(createControlPanel(), BorderLayout.SOUTH);

        setVisible(true);
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(new Color(245, 245, 245));
        topPanel.setBorder(BorderFactory.createTitledBorder("File Selection"));

        // File selection button
        selectButton = new JButton("Select Image");
        selectButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        selectButton.setFocusPainted(false);
        selectButton.addActionListener(e -> selectImage());

        topPanel.add(selectButton, BorderLayout.WEST);
        
        // Status label
        statusLabel = new JLabel("No image selected");
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        statusLabel.setForeground(Color.GRAY);
        topPanel.add(statusLabel, BorderLayout.CENTER);

        return topPanel;
    }

    private JPanel createPreviewPanel() {
        JPanel previewPanel = new JPanel(new BorderLayout());
        previewPanel.setBorder(BorderFactory.createTitledBorder("Preview"));

        // Image preview area
        previewLabel = new JLabel();
        previewLabel.setHorizontalAlignment(JLabel.CENTER);
        previewLabel.setVerticalAlignment(JLabel.CENTER);
        previewLabel.setBackground(Color.WHITE);
        previewLabel.setOpaque(true);
        previewLabel.setBorder(new LineBorder(Color.LIGHT_GRAY, 1));

        JScrollPane scrollPane = new JScrollPane(previewLabel);
        scrollPane.setBorder(null);
        previewPanel.add(scrollPane);

        return previewPanel;
    }

    private JPanel createControlPanel() {
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setBorder(BorderFactory.createTitledBorder("Compression Settings"));
        controlPanel.setBackground(new Color(245, 245, 245));

        // Quality slider
        JPanel sliderPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        sliderPanel.setBackground(controlPanel.getBackground());
        
        JLabel sliderLabel = new JLabel("Compression Quality:");
        sliderLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        sliderPanel.add(sliderLabel);

        qualitySlider = new JSlider(10, 100, 75);
        qualitySlider.setMajorTickSpacing(20);
        qualitySlider.setMinorTickSpacing(5);
        qualitySlider.setPaintTicks(true);
        qualitySlider.setPaintLabels(true);
        qualitySlider.setBackground(controlPanel.getBackground());
        sliderPanel.add(qualitySlider);

        controlPanel.add(sliderPanel);

        // Size information panel
        JPanel sizePanel = new JPanel(new GridLayout(3, 1, 5, 5));
        sizePanel.setBackground(controlPanel.getBackground());
        
        originalSizeLabel = new JLabel("Original Size: -");
        originalSizeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        compressedSizeLabel = new JLabel("Compressed Size: -");
        compressedSizeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        savingsLabel = new JLabel("Savings: -");
        savingsLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        sizePanel.add(originalSizeLabel);
        sizePanel.add(compressedSizeLabel);
        sizePanel.add(savingsLabel);
        
        controlPanel.add(sizePanel);
        controlPanel.add(Box.createVerticalStrut(10));

        // Progress bar
        progressBar = new JProgressBar();
        progressBar.setStringPainted(true);
        progressBar.setVisible(false);
        controlPanel.add(progressBar);
        controlPanel.add(Box.createVerticalStrut(10));

        // Compress button
        compressButton = new JButton("Compress Image");
        compressButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        compressButton.setBackground(new Color(70, 130, 180));
        compressButton.setForeground(Color.WHITE);
        compressButton.setFocusPainted(false);
        compressButton.setEnabled(false);
        compressButton.addActionListener(e -> compressImage());
        controlPanel.add(compressButton);

        return controlPanel;
    }

    private void selectImage() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Image");
        fileChooser.setAcceptAllFileFilterUsed(false);
        fileChooser.addChoosableFileFilter(
            new FileNameExtensionFilter("Image Files", "jpg", "jpeg", "png", "bmp", "gif")
        );

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedFile = fileChooser.getSelectedFile();
            try {
                // Load and display image
                originalImage = ImageIO.read(selectedFile);
                displayImage(originalImage);
                
                // Update UI
                statusLabel.setText("Selected: " + selectedFile.getName());
                originalSizeLabel.setText("Original Size: " + formatFileSize(selectedFile.length()));
                compressButton.setEnabled(true);
                
                // Reset compression results
                compressedSizeLabel.setText("Compressed Size: -");
                savingsLabel.setText("Savings: -");
                
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error loading image: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void displayImage(BufferedImage image) {
        // Scale image for preview while maintaining aspect ratio
        int maxWidth = 700;
        int maxHeight = 400;
        
        int originalWidth = image.getWidth();
        int originalHeight = image.getHeight();
        double aspectRatio = (double) originalWidth / originalHeight;
        
        int newWidth, newHeight;
        if (originalWidth > originalHeight) {
            newWidth = Math.min(originalWidth, maxWidth);
            newHeight = (int) (newWidth / aspectRatio);
        } else {
            newHeight = Math.min(originalHeight, maxHeight);
            newWidth = (int) (newHeight * aspectRatio);
        }
        
        // Create scaled image
        Image scaledImage = image.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH);
        previewLabel.setIcon(new ImageIcon(scaledImage));
    }

    private void compressImage() {
        if (selectedFile == null || originalImage == null) return;

        // Configure save dialog
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Compressed Image");
        fileChooser.setSelectedFile(new File(
            selectedFile.getParentFile(), 
            "compressed_" + selectedFile.getName()
        ));
        fileChooser.setFileFilter(new FileNameExtensionFilter("JPEG Images", "jpg", "jpeg"));

        int result = fileChooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        compressedFile = fileChooser.getSelectedFile();
        
        // Enforce .jpg extension
        String filePath = compressedFile.getAbsolutePath();
        if (!filePath.toLowerCase().endsWith(".jpg") && !filePath.toLowerCase().endsWith(".jpeg")) {
            compressedFile = new File(filePath + ".jpg");
        }
        
        float quality = qualitySlider.getValue() / 100f;

        // Start compression in background thread
        new CompressionWorker(quality).execute();
    }

    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String units = "KMGTPE".charAt(exp-1) + "B";
        DecimalFormat df = new DecimalFormat("#0.00");
        return df.format(bytes / Math.pow(1024, exp)) + " " + units;
    }

    private BufferedImage convertToCompatibleFormat(BufferedImage original) {
        // Create new RGB image without alpha channel
        BufferedImage convertedImage = new BufferedImage(
            original.getWidth(), 
            original.getHeight(),
            BufferedImage.TYPE_INT_RGB
        );
        
        // Draw original image onto new RGB canvas
        Graphics2D g = convertedImage.createGraphics();
        g.setColor(Color.WHITE); // Set white background
        g.fillRect(0, 0, original.getWidth(), original.getHeight());
        g.drawImage(original, 0, 0, null);
        g.dispose();
        
        return convertedImage;
    }

    private class CompressionWorker extends SwingWorker<Void, Integer> {
        private final float quality;

        public CompressionWorker(float quality) {
            this.quality = quality;
        }

        @Override
        protected Void doInBackground() throws Exception {
            // Update UI for background processing
            setProgress(0);
            progressBar.setVisible(true);
            compressButton.setEnabled(false);
            selectButton.setEnabled(false);
            
            // Perform compression
            publish(10); // Initial progress
            
            try (FileImageOutputStream output = new FileImageOutputStream(compressedFile)) {
                // Get JPEG image writer
                ImageWriter writer = ImageIO.getImageWritersByFormatName("jpg").next();
                writer.setOutput(output);
                
                // Configure compression settings
                ImageWriteParam param = writer.getDefaultWriteParam();
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionQuality(quality);
                
                publish(30); // Compression started
                
                // Convert image to JPEG-compatible format if needed
                BufferedImage compatibleImage = originalImage;
                if (originalImage.getTransparency() != Transparency.OPAQUE) {
                    compatibleImage = convertToCompatibleFormat(originalImage);
                }
                
                // Write compressed image
                writer.write(null, new IIOImage(compatibleImage, null, null), param);
                writer.dispose();
                
                publish(100); // Complete
                Thread.sleep(300); // Allow progress bar to show completion
                
            } catch (IOException ex) {
                throw new Exception("Compression failed: " + ex.getMessage());
            }
            return null;
        }

        @Override
        protected void process(java.util.List<Integer> chunks) {
            int progress = chunks.get(chunks.size() - 1);
            progressBar.setValue(progress);
            progressBar.setString(progress + "%");
        }

        @Override
        protected void done() {
            try {
                get(); // Check for exceptions
                
                // Update UI with results
                long originalSize = selectedFile.length();
                long compressedSize = compressedFile.length();
                
                compressedSizeLabel.setText("Compressed Size: " + formatFileSize(compressedSize));
                
                double savings = 100.0 * (originalSize - compressedSize) / originalSize;
                savingsLabel.setText(String.format("Savings: %.2f%%", savings));
                savingsLabel.setForeground(savings > 0 ? new Color(0, 128, 0) : Color.RED);
                
                // Show success message
                JOptionPane.showMessageDialog(
                    ImageCompressorApp.this,
                    "Image compressed successfully!\nSaved to: " + compressedFile.getName(),
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
                );
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                    ImageCompressorApp.this,
                    ex.getMessage(),
                    "Compression Error",
                    JOptionPane.ERROR_MESSAGE
                );
                
                // Delete partially written file on error
                if (compressedFile.exists()) {
                    compressedFile.delete();
                }
            } finally {
                // Reset UI state
                progressBar.setVisible(false);
                compressButton.setEnabled(true);
                selectButton.setEnabled(true);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Set native look and feel for better appearance
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            
            new ImageCompressorApp();
        });
    }
}