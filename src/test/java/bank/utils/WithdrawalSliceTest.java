package bank.utils;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class WithdrawalSliceTest {
    private final FeesCalculator calculator = new FeesCalculator();

    // IDs map to the structural analysis and specification oracles in docs/assignment2.md.
    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "W01, 200, 500, true, 7, 0",
        "W02, 200, 500, true, 1, 0",
        "W03, 200, 500, true, 2, 0.2",
        "W04, 200, 999, false, 2, 0.4",
        "W05, 200, 1000, false, 2, 0.2",
        "W06, 200, 10001, false, 2, 0"
    })
    void verifiesSpecification(String id, double amount, double balance, boolean student, int day, double expected) {
        assertEquals(expected, calculator.calculateWithdrawalFee(amount, balance, student, day), 1e-9, id);
    }
}
