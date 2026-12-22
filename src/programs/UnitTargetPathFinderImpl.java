package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;
    private static final int[][] DIRECTIONS = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1},
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        if (!isInside(startX, startY) || !isInside(targetX, targetY)) {
            return List.of();
        }

        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        for (Unit unit : existingUnitList) {
            if (unit != null && unit.isAlive() && isInside(unit.getxCoordinate(), unit.getyCoordinate())) {
                blocked[unit.getxCoordinate()][unit.getyCoordinate()] = true;
            }
        }
        blocked[targetX][targetY] = false;

        Edge[][] previous = new Edge[WIDTH][HEIGHT];
        Queue<Edge> queue = new ArrayDeque<>();
        queue.add(new Edge(startX, startY));
        blocked[startX][startY] = true;

        while (!queue.isEmpty()) {
            Edge current = queue.remove();
            if (current.getX() == targetX && current.getY() == targetY) {
                return restorePath(current, previous);
            }

            for (int[] direction : DIRECTIONS) {
                int x = current.getX() + direction[0];
                int y = current.getY() + direction[1];
                if (!isInside(x, y) || blocked[x][y]) {
                    continue;
                }

                blocked[x][y] = true;
                previous[x][y] = current;
                queue.add(new Edge(x, y));
            }
        }
        return List.of();
    }

    private boolean isInside(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    private List<Edge> restorePath(Edge current, Edge[][] previous) {
        List<Edge> path = new ArrayList<>();
        while (current != null) {
            path.add(current);
            current = previous[current.getX()][current.getY()];
        }
        Collections.reverse(path);
        return path;
    }
}
