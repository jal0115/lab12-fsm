package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static mn.edu.must.sqat.GumballMachine.State.*;

class GumballMachineTest {

    private void check(GumballMachine m,
                       GumballMachine.State state,
                       int gumballs, int dispensed) {
        assertEquals(state, m.getState());
        assertEquals(gumballs, m.getGumballs());
        assertEquals(dispensed, m.getDispensed());
    }

    @Test
    void initialIdle() {
        GumballMachine m = new GumballMachine(3);
        check(m, IDLE, 3, 0);
    }

    @Test
    void initialSoldOut() {
        GumballMachine m = new GumballMachine(0);
        check(m, SOLD_OUT, 0, 0);
    }

    @Test
    void idleInsertCoin() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        check(m, READY, 3, 0);
    }

    @Test
    void idleEjectCoin() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        check(m, IDLE, 3, 0);
    }

    @Test
    void idleTurnCrank() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        check(m, IDLE, 3, 0);
    }

    @Test
    void idleRefill() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.refill(2));
        check(m, IDLE, 5, 0);
    }

    @Test
    void readyInsertCoin() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertFalse(m.insertCoin());
        check(m, READY, 3, 0);
    }

    @Test
    void readyEjectCoin() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.ejectCoin());
        check(m, IDLE, 3, 0);
    }

    @Test
    void readyTurnCrankMultiple() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.turnCrank());
        check(m, IDLE, 2, 1);
    }

    @Test
    void readyTurnCrankLast() {
        GumballMachine m = new GumballMachine(1);
        m.insertCoin();
        assertTrue(m.turnCrank());
        check(m, SOLD_OUT, 0, 1);
    }

    @Test
    void readyRefill() {
        GumballMachine m = new GumballMachine(3);
        m.insertCoin();
        assertTrue(m.refill(2));
        check(m, READY, 5, 0);
    }

    @Test
    void soldOutInsertCoin() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.insertCoin());
        check(m, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOutEjectCoin() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.ejectCoin());
        check(m, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOutTurnCrank() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.turnCrank());
        check(m, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOutRefill() {
        GumballMachine m = new GumballMachine(0);
        assertTrue(m.refill(2));
        check(m, IDLE, 2, 0);
    }

    @Test
    void invalidRefill() {
        GumballMachine idle = new GumballMachine(3);
        GumballMachine ready = new GumballMachine(3);
        ready.insertCoin();
        GumballMachine soldOut = new GumballMachine(0);

        for (GumballMachine m :
                new GumballMachine[]{idle, ready, soldOut}) {
            var state = m.getState();
            int count = m.getGumballs();

            assertFalse(m.refill(0));
            check(m, state, count, 0);

            assertFalse(m.refill(-1));
            check(m, state, count, 0);
        }
    }

    @Test
    void regressionLastGumballClearsCoin() {
        GumballMachine m = new GumballMachine(1);

        assertTrue(m.insertCoin());
        assertTrue(m.turnCrank());

        check(m, SOLD_OUT, 0, 1);
        assertFalse(m.hasCoin());
    }
}
