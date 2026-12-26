package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog;

    private List<Unit> alive(Army army) {
        List<Unit> result = new ArrayList<>();
        for (Unit unit : army.getUnits()) {
            if (unit.isAlive()) {
                result.add(unit);
            }
        }
        return result;
    }

    private Unit next(ArrayDeque<Unit> queue) {
        while (!queue.isEmpty()) {
            Unit unit = queue.remove();
            if (unit.isAlive()) {
                return unit;
            }
        }
        return null;
    }

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        List<Unit> player = alive(playerArmy);
        List<Unit> computer = alive(computerArmy);
        Comparator<Unit> order = Comparator.comparingInt(Unit::getBaseAttack).reversed();

        while (!player.isEmpty() && !computer.isEmpty()) {
            player.sort(order);
            computer.sort(order);
            ArrayDeque<Unit> left = new ArrayDeque<>(player);
            ArrayDeque<Unit> right = new ArrayDeque<>(computer);
            int players = player.size();
            int computers = computer.size();
            boolean playerTurn = true;
            boolean progress = false;

            while (players > 0 && computers > 0 && (!left.isEmpty() || !right.isEmpty())) {
                Unit attacker = next(playerTurn ? left : right);
                boolean fromPlayer = playerTurn;
                playerTurn = !playerTurn;
                if (attacker == null) {
                    continue;
                }

                Unit target = attacker.getProgram().attack();
                if (printBattleLog != null) {
                    printBattleLog.printBattleLog(attacker, target);
                }
                if (target != null) {
                    progress = true;
                    if (!target.isAlive()) {
                        if (fromPlayer) {
                            computers--;
                        } else {
                            players--;
                        }
                    }
                }
                if (!attacker.isAlive()) {
                    if (fromPlayer) {
                        players--;
                    } else {
                        computers--;
                    }
                }
            }
            // Если за весь раунд никто не нашёл цель, повторять его бессмысленно.
            if (!progress) {
                break;
            }
            player.removeIf(unit -> !unit.isAlive());
            computer.removeIf(unit -> !unit.isAlive());
        }
    }
}
