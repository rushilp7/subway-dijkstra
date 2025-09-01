import javax.swing.*;
import java.awt.*;
import java.awt.geom.Point2D;
import java.io.IOException;
import java.util.*;
import java.util.LinkedList;
import java.util.List;

public class GUI {
    private static Setup setup;



    public static void main(String[] args) {
        // Initialize graph before GUI
        setup = new Setup(new LinkedList<>());

        JFrame frame = new JFrame("Transit Route Finder");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Create GraphPanel with initialized graph
        Map<String, Point2D.Double> coords;
        try {
            coords = StationCoords.loadCoords("/Users/rushilpatel/Downloads/HW5/MTA_Subway_Stations_20250507.csv");
        } catch (IOException e) {
            e.printStackTrace();
            coords = new HashMap<>();
        }
        GraphPanel graphPanel = new GraphPanel(Setup.graph, coords);
        JTextArea outputArea = new JTextArea(5, 60);
        outputArea.setEditable(false);

        // Inputs
        JTextField fromField = new JTextField(5); // still named "fromField"
        JTextField toField = new JTextField(5);
        JTextField capField = new JTextField(5);
        JButton submit = new JButton("Submit");

        JPanel inputPanel = new JPanel();
        inputPanel.add(new JLabel("From:"));
        inputPanel.add(fromField);
        inputPanel.add(new JLabel("To:"));
        inputPanel.add(toField);
        inputPanel.add(new JLabel("Passengers:"));
        inputPanel.add(capField);
        inputPanel.add(submit);

        // Action listener
        submit.addActionListener(e -> {
            try {
                String fromName = fromField.getText().trim();
                String toName = toField.getText().trim();
                int cap = Integer.parseInt(capField.getText().trim());

                if (!Setup.stopToIdx.containsKey(fromName) || !Setup.stopToIdx.containsKey(toName)) {
                    outputArea.setText("Error: Station name not found.");
                    return;
                }

                int from = Setup.stopToIdx.get(fromName);
                int to = Setup.stopToIdx.get(toName);

                int remaining = setup.addOrder(new Setup.Order(from, to, cap));
                Map<List<Integer>, Integer> pathToPax = Setup.getPathToPax();
                List<List<Integer>> paths = setup.getPaths();
                for (List<Integer> path : paths) {
                    graphPanel.addHighlightedPath(path);
                    outputArea.setText("\n\n" + outputArea.getText() + " " + path + " has " + pathToPax.get(path) + " passengers.\n");
                }
                outputArea.setText(outputArea.getText() + "\nRemaining unassigned passengers: " + remaining);

            } catch (Exception ex) {
                outputArea.setText("Error: " + ex.getMessage());
            }
        });


        frame.setLayout(new BorderLayout());
        frame.add(inputPanel, BorderLayout.NORTH);
        frame.add(graphPanel, BorderLayout.CENTER);
        frame.add(new JScrollPane(outputArea), BorderLayout.SOUTH);

        frame.pack();
        frame.setVisible(true);
    }
}
