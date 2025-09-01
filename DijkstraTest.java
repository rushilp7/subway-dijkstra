import org.junit.Test;

import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public class DijkstraTest {

    @Test
    public void test() {
        Setup setup = new Setup(new LinkedList<Setup.Order>());
        System.out.println("Remaining capacity " + setup.addOrder(new Setup.Order(10, 22, 10000000)));
        System.out.println("Source " + Setup.findStationForIdx(10));
        System.out.println("Destination " + Setup.findStationForIdx(22));
        List<List<Integer>> paths = Setup.paths;
        for (List<Integer> path : paths) {
            System.out.println("Path");
            for (Integer vertex : path) {
                System.out.println("Station " + Setup.findStationForIdx(vertex));
            }
        }
    }
}
