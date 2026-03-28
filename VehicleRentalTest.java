import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import static org.junit.jupiter.api.Assertions.*;

public class VehicleRentalTest {

    private Car car;
    private Customer customer;
    private RentalSystem rentalSystem;

    @BeforeEach
    public void setUp() {
        car = new Car("Toyota", "Camry", 2020, 5);
        customer = new Customer(1, "John Doe");
        rentalSystem = RentalSystem.getInstance();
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

    @Test
    public void testRentAndReturnVehicle() {
        // Set a valid plate on the car
        car.setLicensePlate("TST100");

        // Assert vehicle is initially available
        assertEquals(Vehicle.VehicleStatus.Available, car.getStatus(),
            "Vehicle should initially be Available");

        // Rent the vehicle and assert success
        boolean rentResult = rentalSystem.rentVehicle(car, customer, LocalDate.now(), 100.0);
        assertTrue(rentResult, "First rent attempt should succeed");
        assertEquals(Vehicle.VehicleStatus.Rented, car.getStatus(),
            "Vehicle should be marked as Rented after renting");

        // Try renting the same vehicle again and assert failure
        boolean rentAgainResult = rentalSystem.rentVehicle(car, customer, LocalDate.now(), 100.0);
        assertFalse(rentAgainResult, "Second rent attempt on same vehicle should fail");

        // Return the vehicle and assert success
        boolean returnResult = rentalSystem.returnVehicle(car, customer, LocalDate.now(), 0.0);
        assertTrue(returnResult, "Return attempt should succeed");
        assertEquals(Vehicle.VehicleStatus.Available, car.getStatus(),
            "Vehicle should be marked as Available after returning");

        // Try returning the same vehicle again and assert failure
        boolean returnAgainResult = rentalSystem.returnVehicle(car, customer, LocalDate.now(), 0.0);
        assertFalse(returnAgainResult, "Second return attempt on same vehicle should fail");
    }

    @Test
    public void testSingletonRentalSystem() throws Exception {
        // Retrieve the private constructor using reflection
        Constructor<RentalSystem> constructor = RentalSystem.class.getDeclaredConstructor();

        // Assert that the constructor is private
        assertEquals(Modifier.PRIVATE, constructor.getModifiers(),
            "RentalSystem constructor should be private to enforce Singleton");

        // Assert that getInstance() returns a non-null instance
        RentalSystem instance = RentalSystem.getInstance();
        assertNotNull(instance, "RentalSystem.getInstance() should return a non-null instance");

        // Assert that two calls to getInstance() return the same instance
        RentalSystem instance2 = RentalSystem.getInstance();
        assertSame(instance, instance2,
            "RentalSystem.getInstance() should always return the same instance");
    }
}