package gui.with.jdbc.project;

public class Dish {

    private final int id;
    private final String name, description, category;
    private final double price;

    public Dish(final int id, final String name, final String description, final double price, final String category) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
    }

    public int getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public String getDescription() {
        return this.description;
    }

    public double getPrice() {
        return this.price;
    }

    public String getCategory() {
        return this.category;
    }
}
