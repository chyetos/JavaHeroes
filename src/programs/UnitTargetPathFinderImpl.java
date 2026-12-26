package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        for (Unit unit : existingUnitList) {
            if (unit.isAlive()) {
                blocked[unit.getxCoordinate()][unit.getyCoordinate()] = true;
            }
        }
        int endX = targetUnit.getxCoordinate();
        int endY = targetUnit.getyCoordinate();
        blocked[endX][endY] = false;
        Edge start = new Edge(attackUnit.getxCoordinate(), attackUnit.getyCoordinate());
        Edge[][] previous = new Edge[WIDTH][HEIGHT];
        ArrayDeque<Edge> queue = new ArrayDeque<>();
        queue.add(start);
        blocked[start.getX()][start.getY()] = true;
        if (start.getX() == endX && start.getY() == endY) {
            return new ArrayList<>(List.of(start));
        }

        while (!queue.isEmpty()) {
            Edge cell = queue.remove();
            for (int x = cell.getX() - 1; x <= cell.getX() + 1; x++) {
                for (int y = cell.getY() - 1; y <= cell.getY() + 1; y++) {
                    if (x < 0 || x >= WIDTH || y < 0 || y >= HEIGHT || blocked[x][y]) {
                        continue;
                    }
                    previous[x][y] = cell;
                    blocked[x][y] = true;
                    Edge next = new Edge(x, y);
                    if (x == endX && y == endY) {
                        return restorePath(next, previous);
                    }
                    queue.add(next);
                }
            }
        }
        return new ArrayList<>();
    }

    private List<Edge> restorePath(Edge cell, Edge[][] previous) {
        List<Edge> path = new ArrayList<>();
        while (cell != null) {
            path.add(cell);
            cell = previous[cell.getX()][cell.getY()];
        }
        Collections.reverse(path);
        return path;
    }
}
