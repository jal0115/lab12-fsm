package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static mn.edu.must.sqat.GumballMachine.State.*;

class ExplorerTest {

    String[] events = {
        "insertCoin", "ejectCoin", "turnCrank", "refill(2)"
    };

    int checked = 0;
    int violations = 0;
    String first = null;

    void apply(GumballMachine m, String event) {
        switch (event) {
            case "insertCoin" -> m.insertCoin();
            case "ejectCoin" -> m.ejectCoin();
            case "turnCrank" -> m.turnCrank();
            case "refill(2)" -> m.refill(2);
        }
    }

    List<String> checkInvariants(GumballMachine m) {
        List<String> errors = new ArrayList<>();

        if (m.getGumballs() < 0)
            errors.add("I1");

        if ((m.getState() == SOLD_OUT) != (m.getGumballs() == 0))
            errors.add("I2");

        if (m.hasCoin() != (m.getState() == READY))
            errors.add("I3");

        return errors;
    }

    void explore(int initial, int depth, List<String> sequence) {
        if (depth == 0) {
            GumballMachine m = new GumballMachine(initial);

            for (String event : sequence)
                apply(m, event);

            checked++;

            List<String> errors = checkInvariants(m);

            if (!errors.isEmpty()) {
                violations++;

                if (first == null) {
                    first = "Initial gumballs: " + initial
                        + "\nSequence: " + sequence
                        + "\nViolated invariants: " + errors;
                }
            }
            return;
        }

        for (String event : events) {
            sequence.add(event);
            explore(initial, depth - 1, sequence);
            sequence.remove(sequence.size() - 1);
        }
    }

    @Test
    void checkAllSequences() {
        for (int depth = 0; depth <= 5; depth++) {
            for (int initial : new int[]{0, 1, 3}) {
                explore(initial, depth, new ArrayList<>());
            }
        }

        System.out.println("Checked sequences: " + checked);
        System.out.println("Violating sequences: " + violations);

        if (first != null) {
            System.out.println("Shortest counterexample:");
            System.out.println(first);
        }

        assertEquals(4095, checked);
        assertEquals(0, violations, first);
    }
}
