import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

class MenuItem {
    String name;
    int price;
    Map<String, Integer> extras;

    MenuItem(String name, int price) {
        this.name = name;
        this.price = price;
        this.extras = new LinkedHashMap<>();
    }
}

class Order {
    MenuItem item;
    List<String> selectedExtras;
    int quantity;
    String instructions;

    Order(MenuItem item, List<String> selectedExtras, int quantity, String instructions) {
        this.item = item;
        this.selectedExtras = selectedExtras;
        this.quantity = quantity;
        this.instructions = instructions;
    }
}

public class MenuOrderingSystem {
    static Map<Integer, MenuItem> menu = new LinkedHashMap<>();
    static List<Order> cart = new ArrayList<>();

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        
        loadMenu("menu.txt");
        Scanner sc = new Scanner(System.in);

        System.out.println("------ Welcome to Java Café ------");

        while (true) {
            displayMenu();
            System.out.print("Enter item number to order (0 to checkout): ");
            int choice = sc.nextInt();
            sc.nextLine(); // consume newline

            if (choice == 0) break;
            if (!menu.containsKey(choice)) {
                System.out.println("Invalid choice! Try again.");
                continue;
            }

            MenuItem item = menu.get(choice);
            List<String> chosenExtras = new ArrayList<>();

            // Choose extras
            if (!item.extras.isEmpty()) {
                System.out.println("Available extras:");
                int i = 1;
                for (String extra : item.extras.keySet()) {
                    System.out.println(i + ". " + extra + " (+₹" + item.extras.get(extra) + ")");
                    i++;
                }
                System.out.print("Enter extra numbers separated by commas (or 0 for none): ");
                String extraChoice = sc.nextLine();
                if (!extraChoice.trim().equals("0")) {
                    String[] parts = extraChoice.split(",");
                    for (String p : parts) {
                        try {
                            int idx = Integer.parseInt(p.trim()) - 1;
                            if (idx >= 0 && idx < item.extras.size()) {
                                chosenExtras.add(new ArrayList<>(item.extras.keySet()).get(idx));
                            }
                        } catch (Exception e) {
                            // skip invalid input
                        }
                    }
                }
            }

            // Quantity
            System.out.print("Enter quantity: ");
            int qty = sc.nextInt();
            sc.nextLine(); // consume newline

            // Instructions
            System.out.print("Any special instructions? (press Enter for none): ");
            String instr = sc.nextLine();

            cart.add(new Order(item, chosenExtras, qty, instr));
            System.out.println(item.name + " added to cart!\n");
        }

        displayBill();
        sc.close();
    }

    static void loadMenu(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            int index = 1;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                MenuItem item = new MenuItem(parts[0], Integer.parseInt(parts[1]));
                for (int i = 2; i < parts.length; i++) {
                    String[] extra = parts[i].split(":");
                    item.extras.put(extra[0], Integer.parseInt(extra[1]));
                }
                menu.put(index++, item);
            }
        } catch (IOException e) {
            System.out.println("Error loading menu: " + e.getMessage());
        }
    }

    static void displayMenu() {
        System.out.println("\n------ Menu ------");
        for (Map.Entry<Integer, MenuItem> entry : menu.entrySet()) {
            MenuItem item = entry.getValue();
            System.out.print(entry.getKey() + ". " + item.name + " - Rs." + item.price);
            if (!item.extras.isEmpty()) {
                System.out.print(" (Extras available)");
            }
            System.out.println();
        }
        System.out.println("------------------");
    }

    static void displayBill() {
        System.out.println("\n----- Final Bill -----");
        int total = 0;
        for (Order o : cart) {
            int base = o.item.price * o.quantity;
            System.out.println(o.item.name + " (x" + o.quantity + ") - Rs." + base);

            int extraTotal = 0;
            for (String e : o.selectedExtras) {
                int cost = o.item.extras.get(e) * o.quantity;
                System.out.println("   + " + e + " Rs." + cost);
                extraTotal += cost;
            }

            if (!o.instructions.isEmpty()) {
                System.out.println("   Instructions: " + o.instructions);
            }

            total += base + extraTotal;
        }
        System.out.println("----------------------");
        System.out.println("Total Payable: Rs." + total);
        System.out.println("Thank you! Visit Again.");
    }
}