package bank.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DepositDuPathTest {
    private final FeesCalculator calculator = new FeesCalculator();

    // IDs map to the structural analysis and specification oracles in docs/assignment2.md.
    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "D01, 200, 1000.01, true, 2",
        "D02, 200, 1000, true, 1",
        "D03, 100, 5000.01, true, 0.5",
        "D04, 100, 5000, true, 0",
        "D05, 600, 5000.01, false, 6",
        "D06, 600, 5000, false, 3",
        "D07, 500, 10000.01, false, 2.5",
        "D08, 500, 10000, false, 0",
        "D09, 100.01, 5000.01, true, 1.0001",
        "D10, 500.01, 10000.01, false, 5.0001"
    })
    void verifiesSpecification(String id, double amount, double balance, boolean student, double expected) {
        assertEquals(expected, calculator.calculateDepositInterest(amount, balance, student), 1e-9, id);
    }
}
