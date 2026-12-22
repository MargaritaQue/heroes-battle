package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_PER_TYPE = 11;
    private static final int ARMY_WIDTH = 3;
    private static final int HEIGHT = 21;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Army army = new Army();
        List<Unit> types = new ArrayList<>(unitList);
        types.removeIf(unit -> unit == null || unit.getCost() <= 0 || unit.getCost() > maxPoints);
        types.sort(Comparator.comparingDouble((Unit unit) -> (double) unit.getBaseAttack() / unit.getCost())
                .thenComparingDouble(unit -> (double) unit.getHealth() / unit.getCost())
                .reversed());

        Deque<Edge> positions = createPositions();
        Map<String, Integer> counts = new HashMap<>();
        int remaining = maxPoints;

        for (Unit type : types) {
            int count = counts.getOrDefault(type.getUnitType(), 0);
            while (count < MAX_PER_TYPE && type.getCost() <= remaining && !positions.isEmpty()) {
                Edge position = "Archer".equals(type.getUnitType())
                        ? positions.removeLast() : positions.removeFirst();
                count++;
                army.getUnits().add(createUnit(type, count, position));
                remaining -= type.getCost();
            }
            counts.put(type.getUnitType(), count);
        }

        army.setPoints(maxPoints - remaining);
        return army;
    }

    private Deque<Edge> createPositions() {
        Deque<Edge> positions = new ArrayDeque<>();
        for (int parity = 0; parity < 2; parity++) {
            for (int x = ARMY_WIDTH - 1; x >= 0; x--) {
                for (int y = parity; y < HEIGHT; y += 2) {
                    positions.addLast(new Edge(x, y));
                }
            }
        }
        return positions;
    }

    private Unit createUnit(Unit type, int number, Edge position) {
        return new Unit(
                type.getUnitType() + " " + number,
                type.getUnitType(),
                type.getHealth(),
                type.getBaseAttack(),
                type.getCost(),
                type.getAttackType(),
                copyBonuses(type.getAttackBonuses()),
                copyBonuses(type.getDefenceBonuses()),
                position.getX(),
                position.getY()
        );
    }

    private Map<String, Double> copyBonuses(Map<String, Double> bonuses) {
        return bonuses == null ? new HashMap<>() : new HashMap<>(bonuses);
    }
}
