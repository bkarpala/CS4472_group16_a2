package bank.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TransferBasisPathTest {
    private final FeesCalculator calculator = new FeesCalculator();

    // IDs map to the structural analysis and specification oracles in docs/assignment2.md.
    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "T01, 80, 800, 800, true, 0.08",
        "T02, 80, 800, 1000, true, 0.04",
        "T03, 80, 1000, 800, true, 0.4",
        "T04, 80, 1000, 1000, true, 0.2",
        "T05, 200, 800, 800, true, 0.1",
        "T06, 200, 800, 1000, true, 0.05",
        "T07, 200, 1000, 800, true, 0.5",
        "T08, 200, 1000, 1000, true, 0.25",
        "T09, 80, 800, 800, false, 0.16",
        "T10, 80, 800, 1000, false, 0.08",
        "T11, 80, 1000, 800, false, 0.8",
        "T12, 80, 1000, 1000, false, 0.4",
        "T13, 200, 800, 800, false, 0.2",
        "T14, 200, 800, 1000, false, 0.1",
        "T15, 200, 1000, 800, false, 1.0",
        "T16, 200, 1000, 1000, false, 0.5"
    })
    void verifiesSpecification(String id, double amount, double from, double to, boolean student, double expected) {
        assertEquals(expected, calculator.calculateTransferFee(amount, from, to, student), 1e-9, id);
    }
}
