package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        boolean[][] occupied = new boolean[WIDTH][HEIGHT];
        List<Unit> aliveUnits = new ArrayList<>();
        List<Unit> targets = new ArrayList<>();

        for (List<Unit> row : unitsByRow) {
            for (Unit unit : row) {
                if (unit == null || !unit.isAlive()) {
                    continue;
                }

                occupied[unit.getxCoordinate()][unit.getyCoordinate()] = true;
                aliveUnits.add(unit);
            }
        }

        int direction = isLeftArmyTarget ? 1 : -1;
        for (Unit unit : aliveUnits) {
            int neighborX = unit.getxCoordinate() + direction;
            int y = unit.getyCoordinate();

            if (neighborX < 0 || neighborX >= WIDTH || !occupied[neighborX][y]) {
                targets.add(unit);
            }
        }

        return targets;
    }
}
