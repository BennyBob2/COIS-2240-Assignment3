public final class SportCar extends Car {
    private int horsepower;
    private boolean hasTurbo;

    public SportCar(String make, String model, int year, int numSeats, int horsepower, boolean hasTurbo) {
        super(make, model, year, numSeats);
        this.horsepower = horsepower;
        this.hasTurbo = hasTurbo;
    }
    
    //get horsepower 
    public int getHorsepower() {
        return horsepower;
    }

    //get turbo
    public boolean hasTurbo() {
        return hasTurbo;
    }

    @Override
    public String getInfo() {
        return super.getInfo() + " | Horsepower: " + horsepower + " | Turbo: " + (hasTurbo ? "Yes" : "No");
    }
}