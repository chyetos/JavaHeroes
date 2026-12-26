package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class GeneratePresetImpl implements GeneratePreset {
    private int compare(Unit a, Unit b) {
        // Сравниваем дроби без округления.
        int result = Long.compare((long) b.getBaseAttack() * a.getCost(),
                (long) a.getBaseAttack() * b.getCost());
        if (result == 0) {
            result = Long.compare((long) b.getHealth() * a.getCost(),
                    (long) a.getHealth() * b.getCost());
        }
        if (result != 0) {
            return result;
        }
        return Integer.compare(b.getCost(), a.getCost());
    }

    private int[] choose(List<Unit> types, int budget) {
        int[] counts = new int[types.size()];
        int remaining = budget;
        int last = -1;
        for (int i = 0; i < types.size(); i++) {
            int cost = types.get(i).getCost();
            counts[i] = Math.min(11, remaining / cost);
            remaining -= counts[i] * cost;
            if (counts[i] > 0 && i < types.size() - 1) {
                last = i;
            }
        }
        if (last == -1) {
            return counts;
        }

        // Например, при 60 очках вместо одного всадника можно взять мечника и лучника.
        int[] alternative = counts.clone();
        alternative[last]--;
        int rest = remaining + types.get(last).getCost();
        for (int i = last + 1; i < types.size(); i++) {
            int cost = types.get(i).getCost();
            rest += counts[i] * cost;
            alternative[i] = Math.min(11, rest / cost);
            rest -= alternative[i] * cost;
        }
        if (rest < remaining) {
            return alternative;
        }
        return counts;
    }

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Army army = new Army();
        List<Unit> types = new ArrayList<>();
        for (Unit unit : unitList) {
            if (unit.getCost() > 0 && unit.getCost() <= maxPoints) {
                types.add(unit);
            }
        }
        types.sort(this::compare);
        int[] counts = choose(types, maxPoints);
        // Случайно меняем одного бойца на двух равноценных по сумме характеристик.
        if (!types.isEmpty() && ThreadLocalRandom.current().nextBoolean()) {
            int end = types.size() - 1;
            Unit cheap = types.get(end);
            for (int i = 0; i < end && counts[end] <= 9; i++) {
                Unit strong = types.get(i);
                if (counts[i] > 0 && strong.getCost() == 2L * cheap.getCost()
                        && strong.getHealth() == 2L * cheap.getHealth()
                        && strong.getBaseAttack() == 2L * cheap.getBaseAttack()) {
                    counts[i]--;
                    counts[end] += 2;
                    break;
                }
            }
        }
        List<Integer> cells = new ArrayList<>();
        for (int i = 0; i < 3 * 21; i++) {
            cells.add(i);
        }
        Collections.shuffle(cells);
        int spent = 0;
        for (int index = 0; index < types.size(); index++) {
            Unit type = types.get(index);
            int count = counts[index];
            for (int i = 1; i <= count; i++) {
                int position = cells.get(army.getUnits().size());
                int x = position / 21;
                int y = position % 21;
                Unit unit = new Unit(type.getUnitType() + " " + i, type.getUnitType(),
                        type.getHealth(), type.getBaseAttack(), type.getCost(), type.getAttackType(),
                        type.getAttackBonuses(), type.getDefenceBonuses(), x, y);
                army.getUnits().add(unit);
                spent += unit.getCost();
            }
        }
        army.setPoints(spent);
        return army;
    }
}
