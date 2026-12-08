package org.firstinspires.ftc.teamcode.subsystems;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** {@link GateClearToDip}: the last ball's gate-beam clear to its wheel dip, per volley. */
public class GateClearToDipTest {

    @Test
    public void measuresTheLastClearToTheLastDip() {
        // 20245's 7 Dec 23:19 volley 1, relative to the gate opening.
        GateClearToDip m = new GateClearToDip();
        assertFalse(m.step(0, false, true, 0));       // a ball waits at the shut gate
        assertFalse(m.step(10, true, true, 0));       // gate opens
        m.step(630, true, false, 0);                  // ball 1 clears
        m.step(910, true, true, 1);                   // dip 1, ball 2 in the beam
        m.step(1510, true, true, 2);                  // dip 2
        m.step(1770, true, false, 2);                 // the last ball clears the beam
        m.step(2130, true, false, 3);                 // dip 3
        m.step(2590, true, false, 4);                 // dip 4: 0.82 s after the last clear
        m.step(3410, false, false, 4);                // gate shut
        assertFalse(m.step(5000, false, false, 4));
        assertTrue(m.step(5410, false, false, 4));    // 2 s after it shut
        assertEquals(0.82, m.gapS(), 1e-9);
        assertEquals(4, m.dips());
    }

    @Test
    public void aGateReopenedSoonContinuesTheVolley() {
        GateClearToDip m = new GateClearToDip();
        m.step(0, false, true, 0);
        m.step(10, true, true, 0);
        m.step(300, true, false, 0);
        m.step(600, true, false, 1);
        m.step(700, false, false, 1);                 // let go
        m.step(1500, true, true, 1);                  // pressed again: same volley
        m.step(1800, true, false, 1);
        m.step(2400, true, false, 2);
        m.step(2500, false, false, 2);
        assertTrue(m.step(4500, false, false, 2));
        assertEquals(0.6, m.gapS(), 1e-9);
        assertEquals(2, m.dips());
    }

    @Test
    public void noDipOrNoClearReportsNothing() {
        GateClearToDip m = new GateClearToDip();
        m.step(0, false, false, 0);
        m.step(10, true, false, 0);                   // an empty feed: no ball, no dip
        m.step(500, false, false, 0);
        assertFalse(m.step(2600, false, false, 0));
    }
}
