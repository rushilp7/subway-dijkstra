import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class GraphPanel extends JPanel {
    private final Graph graph;
    private Map<Integer, Point> nodePositions;
    private final List<List<Integer>> allPaths = new ArrayList<>();;

    public GraphPanel(Graph graph, Map<String, Point2D.Double> coordMap) {
        this.graph = graph;
        this.nodePositions = new HashMap<>();
        setPreferredSize(new Dimension(1000, 1000));
        setBackground(Color.WHITE);
        generateGeoLayout(coordMap);
    }

    public void addHighlightedPath(List<Integer> path) {
        allPaths.add(path);
        System.out.print("→ Path: ");
        for (int idx : path) {
            System.out.print(Setup.findStationForIdx(idx) + " → ");
        }
        System.out.println();

        repaint();
    }

    private void generateGeoLayout(Map<String, Point2D.Double> coordMap) {
        nodePositions.clear();

        double minLat = Double.MAX_VALUE, maxLat = -Double.MAX_VALUE;
        double minLon = Double.MAX_VALUE, maxLon = -Double.MAX_VALUE;

        for (int idx = 0; idx < graph.getSize(); idx++) {
            String stopId3 = Setup.findStationForIdx(idx);
            Point2D.Double coord = coordMap.get(stopId3);
            if (coord == null) continue;

            double lat = coord.y, lon = coord.x;
            minLat = Math.min(minLat, lat);
            maxLat = Math.max(maxLat, lat);
            minLon = Math.min(minLon, lon);
            maxLon = Math.max(maxLon, lon);
        }

        int width = 750, height = 750, margin = 30;
        for (int idx = 0; idx < graph.getSize(); idx++) {
            String stopId3 = Setup.findStationForIdx(idx);
            Point2D.Double coord = coordMap.get(stopId3);
            if (coord == null) continue;

            double lat = coord.y, lon = coord.x;
            double xNorm = (lon - minLon) / (maxLon - minLon);
            double yNorm = 1 - (lat - minLat) / (maxLat - minLat);

            int x = (int) (margin + xNorm * (width - 2 * margin));
            int y = (int) (margin + yNorm * (height - 2 * margin));
            nodePositions.put(idx, new Point(x, y));
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (graph == null) return;
        drawEdges(g);
        drawNodes(g);
    }

    private void drawEdges(Graphics g) {
        g.setColor(Color.LIGHT_GRAY);
        for (int u = 0; u < graph.getSize(); u++) {
            Point p1 = nodePositions.get(u);
            if (p1 == null) continue;

            for (int v : graph.outNeighbors(u)) {
                Point p2 = nodePositions.get(v);
                if (p2 == null) continue;
                g.drawLine(p1.x, p1.y, p2.x, p2.y);

                Edge edge = graph.getEdge(u, v);
                if (edge != null) {
                    String label = Setup.findStationForIdx(u) + " → " + Setup.findStationForIdx(v) + ": weight = " + edge.weight;
                    System.out.println(label);
                }

            }
        }

        g.setColor(Color.GREEN);
        for (List<Integer> path : allPaths) {
            for (int i = 0; i < path.size() - 1; i++) {
                Point p1 = nodePositions.get(path.get(i));
                Point p2 = nodePositions.get(path.get(i + 1));
                if (p1 != null && p2 != null) {
                    g.drawLine(p1.x, p1.y, p2.x, p2.y);
                }
            }
        }
    }

    private void drawNodes(Graphics g) {
        for (int i = 0; i < graph.getSize(); i++) {
            Point p = nodePositions.get(i);
            if (p == null) continue;

            g.setColor(Color.BLACK);
            g.fillOval(p.x - 5, p.y - 5, 10, 10);

            g.setColor(Color.BLUE);
            String label = Setup.findStationForIdx(i);
            if (label.equals("414") || label.equals("415")) {
                g.drawString(label, p.x - g.getFontMetrics().stringWidth(label) - 5, p.y);
            } else {
                g.drawString(label, p.x + 5, p.y);
            }
        }
    }
}
