package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {
    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        boolean[][] occupied = new boolean[27][21];
        List<Unit> alive = new ArrayList<>();
        for (List<Unit> row : unitsByRow) {
            if (row == null) {
                continue;
            }
            for (Unit unit : row) {
                if (unit != null && unit.isAlive()) {
                    occupied[unit.getxCoordinate()][unit.getyCoordinate()] = true;
                    alive.add(unit);
                }
            }
        }

        List<Unit> targets = new ArrayList<>();
        int direction = isLeftArmyTarget ? 1 : -1;
        for (Unit unit : alive) {
            int neighbor = unit.getxCoordinate() + direction;
            if (neighbor < 0 || neighbor >= occupied.length || !occupied[neighbor][unit.getyCoordinate()]) {
                targets.add(unit);
            }
        }
        return targets;
    }
}
