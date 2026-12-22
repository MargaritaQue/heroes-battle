package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {

    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        TurnQueue player = new TurnQueue(playerArmy);
        TurnQueue computer = new TurnQueue(computerArmy);

        while (true) {
            player.startRound();
            computer.startRound();
            if (player.alive == 0 || computer.alive == 0) {
                return;
            }

            long healthBefore = player.totalHealth() + computer.totalHealth();
            while (player.hasTurns() || computer.hasTurns()) {
                takeTurn(player, computer);
                if (player.alive == 0 || computer.alive == 0) {
                    return;
                }

                takeTurn(computer, player);
                if (player.alive == 0 || computer.alive == 0) {
                    return;
                }
            }

            if (player.totalHealth() + computer.totalHealth() == healthBefore) {
                return;
            }
        }
    }

    private void takeTurn(TurnQueue allies, TurnQueue enemies) throws InterruptedException {
        while (allies.hasTurns()) {
            Unit attacker = allies.next();
            if (!attacker.isAlive() || attacker.getProgram() == null) {
                continue;
            }

            Unit target = attacker.getProgram().attack();
            if (printBattleLog != null) {
                printBattleLog.printBattleLog(attacker, target);
            }
            if (!attacker.isAlive()) {
                allies.alive--;
            }
            if (target != null && target != attacker && !target.isAlive()) {
                enemies.alive--;
            }
            return;
        }
    }

    private static class TurnQueue {
        private final List<Unit> units;
        private int index;
        private int alive;

        TurnQueue(Army army) {
            units = new ArrayList<>(army.getUnits());
        }

        void startRound() {
            units.removeIf(unit -> !unit.isAlive());
            units.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());
            index = 0;
            alive = units.size();
        }

        boolean hasTurns() {
            return index < units.size();
        }

        Unit next() {
            return units.get(index++);
        }

        long totalHealth() {
            return units.stream().filter(Unit::isAlive).mapToLong(Unit::getHealth).sum();
        }
    }
}
