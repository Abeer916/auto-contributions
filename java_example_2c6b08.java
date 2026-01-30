// Learning Objective: This tutorial demonstrates how to visualize the Mandelbrot set
// using Java's Swing graphics library. We'll explore the concept of iteration
// and how it generates complex, beautiful fractal patterns.

import javax.swing.JFrame; // For creating the main window of our application.
import javax.swing.JPanel; // A generic container for other components, useful for drawing.
import java.awt.Graphics; // The core class for drawing graphics in Java.
import java.awt.Color; // To define colors for our visualization.
import java.awt.image.BufferedImage; // A more efficient way to draw pixels, especially for complex images.

public class MandelbrotVisualizer extends JPanel {

    // Define the dimensions of our drawing area.
    private static final int WIDTH = 800;
    private static final int HEIGHT = 800;
    // Max iterations: Determines the detail and complexity of the fractal.
    // Higher values reveal more intricate details but take longer to compute.
    private static final int MAX_ITERATIONS = 1000;
    // The region of the complex plane we're interested in.
    // The Mandelbrot set is roughly contained within [-2, 1] on the real axis
    // and [-1.5, 1.5] on the imaginary axis.
    private static final double REAL_MIN = -2.0;
    private static final double REAL_MAX = 1.0;
    private static final double IMAG_MIN = -1.5;
    private static final double IMAG_MAX = 1.5;

    // We'll use a BufferedImage to store the pixel data of the fractal.
    // This is more efficient than drawing directly to the JPanel's Graphics object
    // for complex calculations like this.
    private BufferedImage mandelbrotImage;

    // Constructor for our MandelbrotVisualizer panel.
    public MandelbrotVisualizer() {
        // Initialize the BufferedImage with the specified dimensions and type.
        // TYPE_INT_RGB is a common and efficient image type.
        mandelbrotImage = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        // Calculate and draw the Mandelbrot set once the panel is created.
        calculateMandelbrot();
    }

    // This method is called by Swing when the component needs to be painted.
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // Call the parent class's paintComponent first.
        // Draw the pre-calculated Mandelbrot image onto the panel.
        g.drawImage(mandelbrotImage, 0, 0, this);
    }

    // This is the core method where we calculate the Mandelbrot set.
    private void calculateMandelbrot() {
        // Loop through each pixel in our drawing area.
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                // Map the pixel coordinates (x, y) to the complex plane.
                // We're essentially converting screen coordinates to complex numbers.
                double real = REAL_MIN + (double)x / (WIDTH - 1) * (REAL_MAX - REAL_MIN);
                double imag = IMAG_MIN + (double)y / (HEIGHT - 1) * (IMAG_MAX - IMAG_MIN);

                // The Mandelbrot set is defined by the behavior of the function:
                // z = z^2 + c
                // where z and c are complex numbers.
                // We start with z = 0 and iterate. If the magnitude of z stays bounded
                // (i.e., doesn't go to infinity), the point 'c' is in the Mandelbrot set.

                double zReal = 0.0; // Initial real part of z.
                double zImag = 0.0; // Initial imaginary part of z.
                double cReal = real; // The current point in the complex plane is 'c'.
                double cImag = imag; // The current point in the complex plane is 'c'.

                int iterations = 0; // Count how many times we iterate.

                // Iterate the formula z = z^2 + c until the magnitude of z exceeds 2
                // or we reach our maximum number of iterations.
                while (zReal * zReal + zImag * zImag < 4.0 && iterations < MAX_ITERATIONS) {
                    // Calculate z^2:
                    // (a + bi)^2 = a^2 + 2abi + (bi)^2 = a^2 + 2abi - b^2 = (a^2 - b^2) + (2ab)i
                    double nextZReal = zReal * zReal - zImag * zImag + cReal;
                    double nextZImag = 2 * zReal * zImag + cImag;

                    zReal = nextZReal; // Update zReal.
                    zImag = nextZImag; // Update zImag.

                    iterations++; // Increment the iteration count.
                }

                // Determine the color of the pixel based on the number of iterations.
                // If iterations == MAX_ITERATIONS, the point is considered to be in the Mandelbrot set.
                // Otherwise, the color can indicate how quickly the point escaped.
                if (iterations == MAX_ITERATIONS) {
                    // Points inside the set are typically colored black.
                    mandelbrotImage.setRGB(x, y, Color.BLACK.getRGB());
                } else {
                    // Points outside the set can be colored based on the number of iterations.
                    // This creates the colorful patterns. A simple coloring scheme:
                    float hue = (float)iterations / MAX_ITERATIONS;
                    mandelbrotImage.setRGB(x, y, Color.getHSBColor(hue, 1.0f, 1.0f).getRGB());
                }
            }
        }
    }

    // This is the main method to run our application.
    public static void main(String[] args) {
        // Create a new JFrame (window) for our application.
        JFrame frame = new JFrame("Mandelbrot Set Explorer");

        // Create an instance of our MandelbrotVisualizer panel.
        MandelbrotVisualizer panel = new MandelbrotVisualizer();
        // Set the preferred size of the panel so the window resizes appropriately.
        panel.setPreferredSize(new java.awt.Dimension(WIDTH, HEIGHT));

        // Add the MandelbrotVisualizer panel to the frame.
        frame.add(panel);

        // Configure the frame:
        frame.pack(); // Sizes the frame so that all its contents are at their preferred sizes.
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // What to do when the close button is pressed.
        frame.setLocationRelativeTo(null); // Center the window on the screen.
        frame.setVisible(true); // Make the window visible.
    }
}