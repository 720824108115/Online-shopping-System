import java.sql.*;
import java.io.*;
import java.util.*;

public class OnlineShoppingSystem {

    static final String URL = "jdbc:mysql://localhost:3306/shoppingdb";
    static final String USER = "root";  
    static final String PASS = "swethaaids#28";      

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n===== ONLINE SHOPPING MANAGEMENT =====");
            System.out.println("1. Add Product");
            System.out.println("2. View Products");
            System.out.println("3. Update Product");
            System.out.println("4. Delete Product");
            System.out.println("5. Backup Products to File");
            System.out.println("6. Exit");
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1 -> addProduct(sc);
                case 2 -> viewProducts();
                case 3 -> updateProduct(sc);
                case 4 -> deleteProduct(sc);
                case 5 -> backupToFile();
                case 6 -> {
                    System.out.println("Exiting...");
                    sc.close();
                    return;
                }
                default -> System.out.println("Invalid choice. Try again!");
            }
        }
    }

    static void addProduct(Scanner sc) {
        try (Connection con = DriverManager.getConnection(URL, USER, PASS)) {
            System.out.print("Enter Product Name: ");
            sc.nextLine();
            String name = sc.nextLine();
            System.out.print("Enter Price: ");
            double price = sc.nextDouble();
            System.out.print("Enter Quantity: ");
            int qty = sc.nextInt();

            String sql = "INSERT INTO products (name, price, quantity) VALUES (?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setInt(3, qty);
            ps.executeUpdate();

            System.out.println("✅ Product added successfully!");
        } catch (Exception e) {
            System.out.println("❌ Error adding product: " + e.getMessage());
        }
    }

    static void viewProducts() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASS)) {
            String sql = "SELECT * FROM products";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            System.out.println("\n--- PRODUCT LIST ---");
            System.out.printf("%-5s %-20s %-10s %-10s\n", "ID", "NAME", "PRICE", "QUANTITY");
            System.out.println("-----------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-5d %-20s %-10.2f %-10d\n",
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("quantity"));
            }
        } catch (Exception e) {
            System.out.println("❌ Error viewing products: " + e.getMessage());
        }
    }

    static void updateProduct(Scanner sc) {
        try (Connection con = DriverManager.getConnection(URL, USER, PASS)) {
            System.out.print("Enter Product ID to update: ");
            int id = sc.nextInt();
            System.out.print("Enter new Price: ");
            double price = sc.nextDouble();
            System.out.print("Enter new Quantity: ");
            int qty = sc.nextInt();

            String sql = "UPDATE products SET price=?, quantity=? WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setDouble(1, price);
            ps.setInt(2, qty);
            ps.setInt(3, id);
            int rows = ps.executeUpdate();

            if (rows > 0)
                System.out.println("✅ Product updated successfully!");
            else
                System.out.println("⚠️ Product not found!");
        } catch (Exception e) {
            System.out.println("❌ Error updating product: " + e.getMessage());
        }
    }

    static void deleteProduct(Scanner sc) {
        try (Connection con = DriverManager.getConnection(URL, USER, PASS)) {
            System.out.print("Enter Product ID to delete: ");
            int id = sc.nextInt();
            String sql = "DELETE FROM products WHERE id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            int rows = ps.executeUpdate();

            if (rows > 0)
                System.out.println("✅ Product deleted successfully!");
            else
                System.out.println("⚠️ Product not found!");
        } catch (Exception e) {
            System.out.println("❌ Error deleting product: " + e.getMessage());
        }
    }

    static void backupToFile() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASS)) {
            String sql = "SELECT * FROM products";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);

            FileWriter fw = new FileWriter("product_backup.txt");
            fw.write("ID\tNAME\tPRICE\tQUANTITY\n");
            fw.write("---------------------------------------\n");
            while (rs.next()) {
                fw.write(rs.getInt("id") + "\t" +
                         rs.getString("name") + "\t" +
                         rs.getDouble("price") + "\t" +
                         rs.getInt("quantity") + "\n");
            }
            fw.close();
            System.out.println("📁 Backup created: product_backup.txt");
        } catch (Exception e) {
            System.out.println("❌ Error during backup: " + e.getMessage());
        }
    }
}