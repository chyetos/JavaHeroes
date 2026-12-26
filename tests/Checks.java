import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.*;
import programs.*;
import com.battle.heroes.army.programs.computer.ComputerKnightProgram;
import com.battle.heroes.army.programs.user.UserKnightProgram;
import com.battle.heroes.util.GameSpeedUtil;

import java.util.*;

public class Checks {
    static Unit unit(String name, int hp, int attack, int cost, int x, int y) {
        return new Unit(name, name, hp, attack, cost, "Close combat",
                new HashMap<>(), new HashMap<>(), x, y);
    }

    static Unit at(int x, int y) {
        return unit(x + "-" + y, 10, 2, 20, x, y);
    }

    static List<Unit> types() {
        return new ArrayList<>(List.of(unit("Knight",30,5,50,0,0),
                unit("Swordsman",20,4,40,0,0), unit("Pikeman",15,3,30,0,0),
                unit("Archer",10,2,20,0,0)));
    }

    static void allBudgets() {
        // Независимый эталон: полный перебор составов по характеристикам игры.
        int[] bestHp = new int[1541];
        Arrays.fill(bestHp, -1);
        for (int k = 0; k <= 11; k++) {
            for (int s = 0; s <= 11; s++) {
                for (int p = 0; p <= 11; p++) {
                    for (int a = 0; a <= 11; a++) {
                        int price = 50*k + 40*s + 30*p + 20*a;
                        int hp = 30*k + 20*s + 15*p + 10*a;
                        bestHp[price] = Math.max(bestHp[price], hp);
                    }
                }
            }
        }
        int best = 0;
        var generator = new GeneratePresetImpl();
        for (int budget = 0; budget <= 1540; budget++) {
            if (bestHp[budget] >= 0) {
                best = budget;
            }
            Army army = generator.generate(types(), budget);
            int cost = 0, attack = 0, health = 0;
            Map<String,Integer> counts = new HashMap<>();
            for (Unit unit : army.getUnits()) {
                cost += unit.getCost();
                attack += unit.getBaseAttack();
                health += unit.getHealth();
                assert counts.merge(unit.getUnitType(), 1, Integer::sum) <= 11;
            }
            assert army.getPoints() == best && cost == best : budget;
            assert attack * 10 == best && health == bestHp[best] : budget;
        }
        System.out.println("Budgets 0..1540 OK");
    }

    static void preset() {
        GeneratePresetImpl generator = new GeneratePresetImpl();
        Set<Map<String,Integer>> variants = new HashSet<>();
        Set<Set<Integer>> formations = new HashSet<>();
        for (int run = 0; run < 106; run++) {
            int budget = run < 6 ? new int[]{0, 19, 20, 49, 1540, 2000}[run] : 1500;
            Army army = generator.generate(types(), budget);
            Set<String> names = new HashSet<>();
            Set<Integer> cells = new HashSet<>();
            Map<String,Integer> counts = new HashMap<>();
            int sum = 0;
            for (Unit u : army.getUnits()) {
                sum += u.getCost();
                assert names.add(u.getName());
                assert u.getxCoordinate() >= 0 && u.getxCoordinate() < 3;
                assert u.getyCoordinate() >= 0 && u.getyCoordinate() < 21;
                assert cells.add(u.getxCoordinate() * 21 + u.getyCoordinate());
                assert counts.merge(u.getUnitType(), 1, Integer::sum) <= 11;
            }
            assert sum <= budget && sum == army.getPoints();
            if (budget == 1500) {
                variants.add(counts);
                formations.add(cells);
                assert sum == 1500 && counts.get("Knight") == 11;
                assert army.getUnits().stream().mapToInt(Unit::getBaseAttack).sum() == 150;
                assert army.getUnits().stream().mapToInt(Unit::getHealth).sum() == 805;
            }
        }
        System.out.println("Formations: " + formations.size() + ", variants: " + variants);
    }

    static void targets() {
        var finder = new SuitableForAttackUnitsFinderImpl();
        for (boolean left : List.of(true, false)) {
            int start = left ? 0 : 24;
            Unit a = at(start, 0), b = at(start + 1, 0), c = at(start + 2, 0);
            Unit d = at(start, 1);
            var rows = List.of(List.of(a,d),List.of(b),List.of(c));
            assert finder.getSuitableUnits(rows,left).equals(left ? List.of(d,c) : List.of(a,d));
            b.setAlive(false);
            assert finder.getSuitableUnits(rows,left).size() == 3;
            assert finder.getSuitableUnits(List.of(List.of(),List.of(b)),left).isEmpty();
        }
    }

    static void paths() {
        var finder = new UnitTargetPathFinderImpl();
        Unit a = at(0,0), b = at(26,20);
        for (int x = 0; x < 27; x++) {
            for (int y = 0; y < 21; y++) {
                Unit end = at(x,y);
                List<Edge> path = finder.getTargetPath(a,end,List.of(a,end));
                assert path.size() == Math.max(x,y) + 1;
                Edge last = path.get(path.size()-1);
                assert last.getX() == x && last.getY() == y;
            }
        }
        List<Unit> wall = new ArrayList<>();
        for (int y=0; y<21; y++) {
            wall.add(at(1,y));
        }
        assert finder.getTargetPath(a,b,wall).isEmpty();
        wall.get(20).setAlive(false);
        var path = finder.getTargetPath(a,b,wall);
        assert path.size() == 46;
        for (Edge e : path) {
            assert e.getX() != 1 || e.getY() == 20;
        }
    }

    static void behavior(Unit unit, java.util.function.Supplier<Unit> attack) {
        unit.setProgram(new Program(unit,null,null,null) {
            public Unit attack() {
                return attack.get();
            }
        });
    }

    static void battle() throws Exception {
        Unit a=at(0,0), b=at(1,0), c=at(2,0), d=at(3,0);
        a.setBaseAttack(10);
        c.setBaseAttack(9);
        List<Unit> turns = new ArrayList<>();
        behavior(a, () -> { c.setAlive(false); return c; });
        behavior(c, () -> { throw new AssertionError("Dead unit"); });
        Unit e = at(4,0);
        e.setBaseAttack(7);
        behavior(e, () -> { throw new AssertionError("Dead unit"); });
        behavior(d, () -> { e.setAlive(false); return e; });
        behavior(b, () -> { d.setAlive(false); return d; });
        SimulateBattleImpl sim = new SimulateBattleImpl();
        var field = sim.getClass().getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(sim, (PrintBattleLog) (u,t) -> turns.add(u));
        sim.simulate(new Army(List.of(b,a,e)), new Army(List.of(d,c)));
        assert turns.equals(List.of(a,d,b));
        assert !c.isAlive() && !d.isAlive() && !e.isAlive() && b.isAlive();
        turns.clear();
        c.setAlive(true);
        sim.simulate(new Army(List.of(a,b)), new Army(List.of(c)));
        assert turns.equals(List.of(a));
        turns.clear();
        d.setAlive(true);
        behavior(a, () -> null);
        behavior(d, () -> null);
        sim.simulate(new Army(List.of(a)),new Army(List.of(d)));
        assert turns.size() == 2;
        turns.clear();
        behavior(a, () -> {
            if (turns.size() == 4) {
                d.setAlive(false);
            }
            return d;
        });
        sim.simulate(new Army(List.of(a)),new Army(List.of(d)));
        assert turns.equals(List.of(a,d,a,d,a));
    }

    static void duel() throws Exception {
        var finder = new SuitableForAttackUnitsFinderImpl();
        var paths = new UnitTargetPathFinderImpl();
        var speed = new GameSpeedUtil(0);
        Unit a = unit("Knight 1",30,5,50,24,0);
        Unit b = unit("Knight 2",30,5,50,2,20);
        Army player = new Army(List.of(a));
        Army computer = new Army(List.of(b));
        a.setProgram(new UserKnightProgram(a,player,computer,speed,finder,paths));
        b.setProgram(new ComputerKnightProgram(b,computer,player,speed,finder,paths));
        new SimulateBattleImpl().simulate(player,computer);
        assert a.getHealth() == 5 && !b.isAlive();
    }

    static void load(int n, int rounds) throws Exception {
        Army a = new Army(), b = new Army();
        Random random = new Random(42);
        int[] calls = {0};
        for (int i=0; i<n; i++) {
            Unit u=at(0,0), v=at(1,0);
            u.setBaseAttack(random.nextInt(100));
            v.setBaseAttack(random.nextInt(100));
            v.setHealth(1 + i % rounds);
            behavior(u, () -> {
                if (!v.isAlive()) {
                    return null;
                }
                calls[0]++;
                v.setHealth(v.getHealth() - 1);
                v.setAlive(v.getHealth() > 0);
                return v;
            });
            behavior(v, () -> {calls[0]++; return null;});
            a.getUnits().add(u);
            b.getUnits().add(v);
        }
        long start = System.nanoTime();
        new SimulateBattleImpl().simulate(a,b);
        System.out.printf("%d per side, %d rounds, %.2f ms%n",n,rounds,(System.nanoTime()-start)/1e6);
        assert calls[0] >= n * (rounds + 1) / 2;
        assert b.getUnits().stream().noneMatch(Unit::isAlive);
    }

    public static void main(String[] args) throws Exception {
        if (!Checks.class.desiredAssertionStatus()) {
            throw new IllegalStateException("Use -ea");
        }
        allBudgets();
        preset();
        targets();
        paths();
        battle();
        duel();
        for (int n : new int[]{100,1000,5000,10000}) {
            load(n, 1);
            load(n, 20);
        }
        System.out.println("OK");
    }
}
