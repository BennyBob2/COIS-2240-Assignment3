import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class VehicleRentalTest {

    private Car car;

    @BeforeEach
    public void setUp() {
        car = new Car("Toyota", "Camry", 2020, 5);
    }

    @Test
    public void testLicensePlate() {
        // Test valid plates
        assertDoesNotThrow(() -> car.setLicensePlate("AAA100"),
            "AAA100 should be a valid plate");
        assertEquals("AAA100", car.getLicensePlate());

        assertDoesNotThrow(() -> car.setLicensePlate("ABC567"),
            "ABC567 should be a valid plate");
        assertEquals("ABC567", car.getLicensePlate());

        assertDoesNotThrow(() -> car.setLicensePlate("ZZZ999"),
            "ZZZ999 should be a valid plate");
        assertEquals("ZZZ999", car.getLicensePlate());

        // Test invalid plates
        assertThrows(IllegalArgumentException.class, () -> car.setLicensePlate(""),
            "Empty string should throw IllegalArgumentException");

        assertThrows(IllegalArgumentException.class, () -> car.setLicensePlate(null),
            "Null should throw IllegalArgumentException");

        assertThrows(IllegalArgumentException.class, () -> car.setLicensePlate("AAA1000"),
            "AAA1000 should throw IllegalArgumentException (4 digits)");

        assertThrows(IllegalArgumentException.class, () -> car.setLicensePlate("ZZZ99"),
            "ZZZ99 should throw IllegalArgumentException (2 digits)");
    }
}