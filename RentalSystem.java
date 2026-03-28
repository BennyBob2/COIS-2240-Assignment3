import java.util.List;
import java.time.LocalDate;
import java.util.ArrayList;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.BufferedReader;
import java.io.FileReader;

public class RentalSystem {
    private List<Vehicle> vehicles = new ArrayList<>();
    private List<Customer> customers = new ArrayList<>();
    private RentalHistory rentalHistory = new RentalHistory();

    //Singleton Update
    private static RentalSystem instance;
    private RentalSystem() { //private constructor
        loadData(); //call loadData to restore data every time instance is created
    }
    
    public static RentalSystem getInstance() {
        if (instance == null) {
            instance = new RentalSystem();
        }
        return instance;
    }
    
    //updated to perform a check if license plate already exists
    public boolean addVehicle(Vehicle vehicle) {
        if (findVehicleByPlate(vehicle.getLicensePlate()) != null) {
            System.out.println("Error: A vehicle with plate " + vehicle.getLicensePlate() + " already exists.");
            return false;
        }
        vehicles.add(vehicle);
        saveVehicle(vehicle);
        return true;
    }

    //updated to perform a check if customer Id already exists
    public boolean addCustomer(Customer customer) {
        if (findCustomerById(customer.getCustomerId()) != null) {
            System.out.println("Error: A customer with ID " + customer.getCustomerId() + " already exists.");
            return false;
        }
        customers.add(customer);
        saveCustomer(customer);
        return true;
    }

    //updated rent/return Vehicle to return bool for JUnit Testing
    public boolean rentVehicle(Vehicle vehicle, Customer customer, LocalDate date, double amount) {
        if (vehicle.getStatus() == Vehicle.VehicleStatus.Available) {
            vehicle.setStatus(Vehicle.VehicleStatus.Rented);
            RentalRecord record = new RentalRecord(vehicle, customer, date, amount, "RENT");
            rentalHistory.addRecord(record);
            System.out.println("Vehicle rented to " + customer.getCustomerName());
            saveRecord(record);
            updateVehiclesFile();
            return true;
        } else {
            System.out.println("Vehicle is not available for renting.");
            return false;
        }
    }

    public boolean returnVehicle(Vehicle vehicle, Customer customer, LocalDate date, double extraFees) {
        if (vehicle.getStatus() == Vehicle.VehicleStatus.Rented) {
            vehicle.setStatus(Vehicle.VehicleStatus.Available);
            RentalRecord record = new RentalRecord(vehicle, customer, date, extraFees, "RETURN");
            rentalHistory.addRecord(record);
            System.out.println("Vehicle returned by " + customer.getCustomerName());
            saveRecord(record);
            updateVehiclesFile();
            return true;
        } else {
            System.out.println("Vehicle is not rented.");
            return false;
        }
    }
    
    //method to call on all loading methods
    private void loadData() {
        loadVehicles();
        loadCustomers();
        loadRentalRecords();
    }

    //method to load vehicles from a txt file into the vehicles list
    private void loadVehicles() {
        try (BufferedReader reader = new BufferedReader(new FileReader("vehicles.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 6) continue;

                String type        = parts[0];
                String plate       = parts[1];
                String make        = parts[2];
                String model       = parts[3];
                int year           = Integer.parseInt(parts[4]);
                String statusStr   = parts[5];

                Vehicle vehicle = null;

                switch (type) {
                    case "Car" -> {
                        int seats = Integer.parseInt(parts[6]);
                        vehicle = new Car(make, model, year, seats);
                    }
                    case "SportCar" -> {
                        int seats      = Integer.parseInt(parts[6]);
                        int horsepower = Integer.parseInt(parts[7]);
                        boolean turbo  = Boolean.parseBoolean(parts[8]);
                        vehicle = new SportCar(make, model, year, seats, horsepower, turbo);
                    }
                    case "Minibus" -> {
                        boolean accessible = Boolean.parseBoolean(parts[6]);
                        vehicle = new Minibus(make, model, year, accessible);
                    }
                    case "PickupTruck" -> {
                        double cargoSize  = Double.parseDouble(parts[6]);
                        boolean hasTrailer = Boolean.parseBoolean(parts[7]);
                        vehicle = new PickupTruck(make, model, year, cargoSize, hasTrailer);
                    }
                }

                if (vehicle != null) {
                    vehicle.setLicensePlate(plate);
                    vehicle.setStatus(Vehicle.VehicleStatus.valueOf(statusStr));
                    vehicles.add(vehicle);
                }
            }
        } catch (IOException e) {
            System.out.println("No existing vehicles data found.");
        }
    }

    //method to load customers from a txt file into the customers list
    private void loadCustomers() {
        try (BufferedReader reader = new BufferedReader(new FileReader("customers.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 2); // limit 2 to allow commas in names
                if (parts.length < 2) continue;
                int id = Integer.parseInt(parts[0]);
                String name = parts[1];
                customers.add(new Customer(id, name));
            }
        } catch (IOException e) {
            System.out.println("No existing customers data found.");
        }
    }

    //method to load rental records from a txt file into the rentalHistory object
    private void loadRentalRecords() {
        try (BufferedReader reader = new BufferedReader(new FileReader("rental_records.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 5) continue;

                String recordType  = parts[0];
                String plate       = parts[1];
                int customerId     = Integer.parseInt(parts[2]);
                LocalDate date     = LocalDate.parse(parts[3]);
                double amount      = Double.parseDouble(parts[4]);

                Vehicle vehicle = findVehicleByPlate(plate);
                Customer customer = findCustomerById(customerId);

                if (vehicle != null && customer != null) {
                    rentalHistory.addRecord(new RentalRecord(vehicle, customer, date, amount, recordType));
                }
            }
        } catch (IOException e) {
            System.out.println("No existing rental records data found.");
        }
    }

    private void saveVehicle(Vehicle vehicle) {
        try (PrintWriter writer = new PrintWriter(new FileWriter("vehicles.txt", true))) {
            String type;
            String extra;
            if (vehicle instanceof SportCar sc) {
                type = "SportCar";
                extra = sc.getNumSeats() + "," + sc.getHorsepower() + "," + sc.hasTurbo();
            } else if (vehicle instanceof Car c) {
                type = "Car";
                extra = String.valueOf(c.getNumSeats());
            } else if (vehicle instanceof Minibus m) {
                type = "Minibus";
                extra = String.valueOf(m.isAccessible());
            } else if (vehicle instanceof PickupTruck p) {
                type = "PickupTruck";
                extra = p.getCargoSize() + "," + p.hasTrailer();
            } else {
                type = "Unknown";
                extra = "";
            }
            writer.println(type + "," + vehicle.getLicensePlate() + "," + vehicle.getMake() + "," +
                           vehicle.getModel() + "," + vehicle.getYear() + "," +
                           vehicle.getStatus() + "," + extra);
        } catch (IOException e) {
            System.out.println("Error saving vehicle: " + e.getMessage());
        }
    }

    private void saveCustomer(Customer customer) {
        try (PrintWriter writer = new PrintWriter(new FileWriter("customers.txt", true))) {
            writer.println(customer.getCustomerId() + "," + customer.getCustomerName());
        } catch (IOException e) {
            System.out.println("Error saving customer: " + e.getMessage());
        }
    }

    private void saveRecord(RentalRecord record) {
        try (PrintWriter writer = new PrintWriter(new FileWriter("rental_records.txt", true))) {
            writer.println(record.getRecordType() + "," +
                           record.getVehicle().getLicensePlate() + "," +
                           record.getCustomer().getCustomerId() + "," +
                           record.getRecordDate() + "," +
                           record.getTotalAmount());
        } catch (IOException e) {
            System.out.println("Error saving record: " + e.getMessage());
        }
    }

    // Overwrites vehicles.txt with current status of all vehicles in the ArrayList
    private void updateVehiclesFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter("vehicles.txt", false))) {
            for (Vehicle vehicle : vehicles) {
                String type;
                String extra;
                if (vehicle instanceof SportCar sc) {
                    type = "SportCar";
                    extra = sc.getNumSeats() + "," + sc.getHorsepower() + "," + sc.hasTurbo();
                } else if (vehicle instanceof Car c) {
                    type = "Car";
                    extra = String.valueOf(c.getNumSeats());
                } else if (vehicle instanceof Minibus m) {
                    type = "Minibus";
                    extra = String.valueOf(m.isAccessible());
                } else if (vehicle instanceof PickupTruck p) {
                    type = "PickupTruck";
                    extra = p.getCargoSize() + "," + p.hasTrailer();
                } else {
                    type = "Unknown";
                    extra = "";
                }
                writer.println(type + "," + vehicle.getLicensePlate() + "," + vehicle.getMake() + "," +
                               vehicle.getModel() + "," + vehicle.getYear() + "," +
                               vehicle.getStatus() + "," + extra);
            }
        } catch (IOException e) {
            System.out.println("Error updating vehicles file: " + e.getMessage());
        }
    }

    public void displayVehicles(Vehicle.VehicleStatus status) {
        if (status == null) {
            System.out.println("\n=== All Vehicles ===");
        } else {
            System.out.println("\n=== " + status + " Vehicles ===");
        }

        System.out.printf("|%-16s | %-12s | %-12s | %-12s | %-6s | %-18s |%n",
            " Type", "Plate", "Make", "Model", "Year", "Status");
        System.out.println("|--------------------------------------------------------------------------------------------|");

        boolean found = false;
        for (Vehicle vehicle : vehicles) {
            if (status == null || vehicle.getStatus() == status) {
                found = true;
                String vehicleType;
                if (vehicle instanceof SportCar) {
                    vehicleType = "Sport Car";
                } else if (vehicle instanceof Car) {
                    vehicleType = "Car";
                } else if (vehicle instanceof Minibus) {
                    vehicleType = "Minibus";
                } else if (vehicle instanceof PickupTruck) {
                    vehicleType = "Pickup Truck";
                } else {
                    vehicleType = "Unknown";
                }
                System.out.printf("| %-15s | %-12s | %-12s | %-12s | %-6d | %-18s |%n",
                    vehicleType, vehicle.getLicensePlate(), vehicle.getMake(),
                    vehicle.getModel(), vehicle.getYear(), vehicle.getStatus().toString());
            }
        }
        if (!found) {
            if (status == null) {
                System.out.println("  No Vehicles found.");
            } else {
                System.out.println("  No vehicles with Status: " + status);
            }
        }
        System.out.println();
    }

    public void displayAllCustomers() {
        for (Customer c : customers) {
            System.out.println("  " + c.toString());
        }
    }

    public void displayRentalHistory() {
        if (rentalHistory.getRentalHistory().isEmpty()) {
            System.out.println("  No rental history found.");
        } else {
            System.out.printf("|%-10s | %-12s | %-20s | %-12s | %-12s |%n",
                " Type", "Plate", "Customer", "Date", "Amount");
            System.out.println("|-------------------------------------------------------------------------------|");

            for (RentalRecord record : rentalHistory.getRentalHistory()) {
                System.out.printf("| %-9s | %-12s | %-20s | %-12s | $%-11.2f |%n",
                    record.getRecordType(),
                    record.getVehicle().getLicensePlate(),
                    record.getCustomer().getCustomerName(),
                    record.getRecordDate().toString(),
                    record.getTotalAmount());
            }
            System.out.println();
        }
    }

    public Vehicle findVehicleByPlate(String plate) {
        for (Vehicle v : vehicles) {
            if (v.getLicensePlate().equalsIgnoreCase(plate)) return v;
        }
        return null;
    }

    public Customer findCustomerById(int id) {
        for (Customer c : customers) {
            if (c.getCustomerId() == id) return c;
        }
        return null;
    }
}