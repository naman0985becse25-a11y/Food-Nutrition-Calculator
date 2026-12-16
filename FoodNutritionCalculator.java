
import java.io.*;
import java.time.LocalDate;
import java.util.*;

// Food Item Class
class FoodItem {
    String name;
    double calories;
    double protein;
    double carbs;
    double fats;

    FoodItem(String name, double calories,
             double protein, double carbs, double fats) {
        this.name = name;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fats = fats;
    }
}

// Nutrition Class
class Nutrition {
    double calories = 0;
    double protein = 0;
    double carbs = 0;
    double fats = 0;

    void addFood(FoodItem food, double quantity) {
        double factor = quantity / 100.0;

        calories += food.calories * factor;
        protein += food.protein * factor;
        carbs += food.carbs * factor;
        fats += food.fats * factor;
    }

    // Reset daily nutrition
    void reset() {
        calories = 0;
        protein = 0;
        carbs = 0;
        fats = 0;
    }
}

// Main Class
public class FoodNutritionCalculator {

    static Scanner sc = new Scanner(System.in);

    static ArrayList<FoodItem> foods = new ArrayList<>();
    static Nutrition dailyNutrition = new Nutrition();

    static double targetCalories = 2000;
    static double targetProtein = 50;
    static double targetCarbs = 250;
    static double targetFats = 65;

    static final String FOOD_FILE = "foods.csv";
    static final String RECORD_FILE = "nutrition_records.csv";

    // Load default foods
    static void loadFoods() {

        File file = new File(FOOD_FILE);

        if (file.exists()) {
            try (BufferedReader br =
                    new BufferedReader(new FileReader(file))) {

                String line;

                while ((line = br.readLine()) != null) {
                    String[] data = line.split(",");

                    if (data.length == 5) {
                        foods.add(new FoodItem(
                            data[0],
                            Double.parseDouble(data[1]),
                            Double.parseDouble(data[2]),
                            Double.parseDouble(data[3]),
                            Double.parseDouble(data[4])
                        ));
                    }
                }

            } catch (IOException | NumberFormatException e) {
                System.out.println("Error loading food data.");
            }
        }

        // Add default foods if database is empty
        if (foods.isEmpty()) {

            foods.add(new FoodItem("Rice", 130, 2.7, 28, 0.3));
            foods.add(new FoodItem("Milk", 61, 3.2, 4.8, 3.3));
            foods.add(new FoodItem("Egg", 155, 13, 1.1, 11));
            foods.add(new FoodItem("Apple", 52, 0.3, 14, 0.2));
            foods.add(new FoodItem("Banana", 89, 1.1, 22.8, 0.3));
            foods.add(new FoodItem("Chicken", 165, 31, 0, 3.6));
            foods.add(new FoodItem("Oats", 389, 16.9, 66.3, 6.9));
            foods.add(new FoodItem("Paneer", 265, 18.3, 1.2, 20.8));

            saveFoods();
        }
    }

    // Save food database
    static void saveFoods() {

        try (PrintWriter pw =
                new PrintWriter(new FileWriter(FOOD_FILE))) {

            for (FoodItem f : foods) {
                pw.println(
                    f.name + "," +
                    f.calories + "," +
                    f.protein + "," +
                    f.carbs + "," +
                    f.fats
                );
            }

        } catch (IOException e) {
            System.out.println("Error saving food data.");
        }
    }

    // Display all foods
    static void showFoods() {

        System.out.println("\n------ FOOD DATABASE ------");

        System.out.printf("%-5s %-15s %-12s %-10s %-10s %-10s%n",
                "No.", "Food", "Calories", "Protein",
                "Carbs", "Fats");

        for (int i = 0; i < foods.size(); i++) {

            FoodItem f = foods.get(i);

            System.out.printf("%-5d %-15s %-12.2f %-10.2f %-10.2f %-10.2f%n",
                    i + 1, f.name, f.calories,
                    f.protein, f.carbs, f.fats);
        }

        System.out.println("\nValues are per 100 grams.");
    }

    // Add new food item
    static void addFood() {

        System.out.println("\n------ ADD NEW FOOD ------");

        System.out.print("Enter food name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty() || name.contains(",")) {
            System.out.println("Invalid food name.");
            return;
        }

        for (FoodItem f : foods) {
            if (f.name.equalsIgnoreCase(name)) {
                System.out.println("Food already exists.");
                return;
            }
        }

        double calories = readNonNegative("Enter calories per 100g: ");
        double protein = readNonNegative("Enter protein per 100g: ");
        double carbs = readNonNegative("Enter carbohydrates per 100g: ");
        double fats = readNonNegative("Enter fats per 100g: ");

        foods.add(new FoodItem(name, calories, protein, carbs, fats));

        saveFoods();

        System.out.println("Food added successfully!");
    }

    // Add daily food consumption
    static void addConsumption() {

        if (foods.isEmpty()) {
            System.out.println("No food items available.");
            return;
        }

        showFoods();

        int choice = readInt("Select food number: ");

        if (choice < 1 || choice > foods.size()) {
            System.out.println("Invalid food selection.");
            return;
        }

        double quantity = readNonNegative("Enter quantity in grams: ");

        if (quantity == 0) {
            System.out.println("Quantity must be greater than zero.");
            return;
        }

        FoodItem selectedFood = foods.get(choice - 1);

        dailyNutrition.addFood(selectedFood, quantity);

        System.out.println("\nFood added to daily consumption!");
        System.out.println("Food: " + selectedFood.name);
        System.out.println("Quantity: " + quantity + " grams");
    }

    // Set daily nutrition targets
    static void setTargets() {

        System.out.println("\n------ SET DAILY TARGETS ------");

        targetCalories = readNonNegative("Enter calorie target: ");
        targetProtein = readNonNegative("Enter protein target (g): ");
        targetCarbs = readNonNegative("Enter carbohydrates target (g): ");
        targetFats = readNonNegative("Enter fats target (g): ");

        System.out.println("Targets updated successfully!");
    }

    // Generate daily nutrition summary
    static void showSummary() {

        System.out.println("\n================================");
        System.out.println("      DAILY NUTRITION REPORT");
        System.out.println("================================");

        System.out.println("Date: " + LocalDate.now());

        System.out.printf("Calories: %.2f / %.2f kcal%n",
                dailyNutrition.calories, targetCalories);

        System.out.printf("Protein: %.2f / %.2f g%n",
                dailyNutrition.protein, targetProtein);

        System.out.printf("Carbohydrates: %.2f / %.2f g%n",
                dailyNutrition.carbs, targetCarbs);

        System.out.printf("Fats: %.2f / %.2f g%n",
                dailyNutrition.fats, targetFats);

        System.out.println("\n------ TARGET COMPARISON ------");

        compare("Calories", dailyNutrition.calories, targetCalories);
        compare("Protein", dailyNutrition.protein, targetProtein);
        compare("Carbohydrates", dailyNutrition.carbs, targetCarbs);
        compare("Fats", dailyNutrition.fats, targetFats);

        System.out.println("================================");
    }

    // Compare actual intake with target
    static void compare(String name, double actual, double target) {

        double difference = actual - target;

        if (difference < 0) {
            System.out.printf("%s: %.2f below target%n",
                    name, -difference);
        }
        else if (difference > 0) {
            System.out.printf("%s: %.2f above target%n",
                    name, difference);
        }
        else {
            System.out.println(name + ": Target achieved!");
        }
    }

    // Save daily nutrition record
    static void saveRecord() {

        try (PrintWriter pw =
                new PrintWriter(new FileWriter(RECORD_FILE, true))) {

            pw.printf("%s,%.2f,%.2f,%.2f,%.2f%n",
                    LocalDate.now(),
                    dailyNutrition.calories,
                    dailyNutrition.protein,
                    dailyNutrition.carbs,
                    dailyNutrition.fats);

            System.out.println("Nutrition record saved successfully!");

        } catch (IOException e) {
            System.out.println("Error saving nutrition record.");
        }
    }

    // View previous records
    static void viewHistory() {

        System.out.println("\n------ NUTRITION HISTORY ------");

        File file = new File(RECORD_FILE);

        if (!file.exists()) {
            System.out.println("No previous records found.");
            return;
        }

        try (BufferedReader br =
                new BufferedReader(new FileReader(file))) {

            String line;
            boolean found = false;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",");

                if (data.length == 5) {
                    System.out.printf(
                        "Date: %s | Calories: %s | Protein: %s g | Carbs: %s g | Fats: %s g%n",
                        data[0], data[1], data[2], data[3], data[4]
                    );

                    found = true;
                }
            }

            if (!found) {
                System.out.println("No records found.");
            }

        } catch (IOException e) {
            System.out.println("Error reading history.");
        }
    }

    // Input helper methods
    static int readInt(String message) {

        while (true) {
            System.out.print(message);

            try {
                int value = Integer.parseInt(sc.nextLine());
                return value;

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    static double readNonNegative(String message) {

        while (true) {
            System.out.print(message);

            try {
                double value = Double.parseDouble(sc.nextLine());

                if (Double.isFinite(value) && value >= 0) {
                    return value;
                }

                System.out.println("Enter a valid non-negative value.");

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // Main method
    public static void main(String[] args) {

        loadFoods();

        int choice;

        System.out.println("==================================");
        System.out.println("     FOOD NUTRITION CALCULATOR");
        System.out.println("==================================");

        do {

            System.out.println("\n1. View Food Database");
            System.out.println("2. Add New Food");
            System.out.println("3. Add Daily Food Consumption");
            System.out.println("4. Set Daily Nutrition Targets");
            System.out.println("5. View Daily Nutrition Summary");
            System.out.println("6. Save Daily Record");
            System.out.println("7. View Previous Records");
            System.out.println("8. Exit");
            System.out.println("9. Reset Daily Nutrition");

            choice = readInt("\nEnter your choice: ");

            switch (choice) {

                case 1:
                    showFoods();
                    break;

                case 2:
                    addFood();
                    break;

                case 3:
                    addConsumption();
                    break;

                case 4:
                    setTargets();
                    break;

                case 5:
                    showSummary();
                    break;

                case 6:
                    saveRecord();
                    break;

                case 7:
                    viewHistory();
                    break;

                case 8:
                    System.out.println("Thank you for using Food Nutrition Calculator!");
                    break;

                case 9:
                    dailyNutrition.reset();
                    System.out.println("Daily nutrition reset successfully!");
                    break;

                default:
                    System.out.println("Invalid choice! Try again.");
            }

        } while (choice != 8);

        sc.close();
    }
}
