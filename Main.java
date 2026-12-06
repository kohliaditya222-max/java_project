import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.InputMismatchException;
import java.util.Scanner;

class Product{
    int id;
    String name;
    double price;
    int stock;

    Product(int id, String name, double price, int stock){
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }
    void displayStock(){
        System.out.printf("%-6d %-12s Rs.%-9.2f Stock: %d%n", id, name, price, stock);
        System.out.println("------------------------");
    }
}
/* ===================== Cart ===================== */
class Cart{
    static final int limit = 3;
    Product[] products = new Product[limit];
    int[] quantities = new int[limit];
    int count = 0;

    boolean isEmpty(){
        return count == 0;
    }

    //Add product to cart
    boolean addProduct(Product p, int qty){
        if(qty <= 0){
            System.out.println("Invalid Quantity");
            return false;
        }
        if(qty > p.stock){
            System.out.println("Not enough Stock");
            return false;
        }
        for(int i=0; i<count; i++){
            if(products[i].id == p.id){
                if(quantities[i] + qty > p.stock){
                    System.out.println("Not enough Stock");
                    return false;
                }
                quantities[i] += qty;
                System.out.println("Quantity updated successfully!");
                return true;
            }
        }
        if(count == products.length){
            System.out.println("Cart is full!");
            return  false;
        }
        products[count] = p;
        quantities[count] = qty;
        count++;
        System.out.println("Product added successfully!");
        return true;
    }
    
    //Remove product from cart
    boolean removeProduct(int productId){
        int index = -1;
        for(int i=0; i<count; i++){
            if(products[i].id == productId){
                index = i;
                break;
            }
        }
            if(index == -1){
                System.out.println("Product not found in cart");
                    return false;
        }
        for(int i = index; i< count-1; i++){
            products[i] = products[i+1];
            quantities[i] = quantities[i+1];
        }
        count--;

        products[count] = null;
        quantities[count] = 0;

        System.out.println("Product removed successfully");
        return true;
    }

    //Calculate cart subtotal
    double subtotal(){
        double total = 0;
        for(int i=0; i<count; i++){
            total += products[i].price * quantities[i];
        }
        return total;
    }

    //Validate stock before billing
    boolean validateStock(){
        for(int i=0 ; i<count; i++){
            if(quantities[i] > products[i].stock){
                System.out.println("Insufficient stock for "+products[i].name);
                return false;
            }
        }
        return true;
    }

    //Deduct purchased quantity from stock
    void updateStock(){
        for(int i=0; i<count; i++){
            products[i].stock -= quantities[i];
        }
    }

    //Generate remaining stock summary
    String stockSummary(){
        StringBuilder sb = new StringBuilder();

        for(int i=0; i<count; i++){
            if(i>0){
                sb.append(", ");
            }
            sb.append(products[i].name).append(" ").append(products[i].stock);
        }
        return sb.toString();
    }
}
/* ===================== Customer ===================== */
abstract class Customer{
    int customerId;
    String name;

    Customer(int customerId, String name){
        this.customerId = customerId;
        this.name = name;
    }

    abstract double discountRate();
    abstract String category();
}
class RegularCustomer extends Customer{
    RegularCustomer(int customerId, String name){
        super(customerId, name);
    }

    @Override
    double discountRate(){
        return  0.05;
    }
    @Override
    String category(){
        return "Regular";
    }
}
class PremiumCustomer extends Customer{
    PremiumCustomer(int customerId, String name){
        super(customerId, name);
    }

    @Override
    double discountRate(){
        return  0.10;
    }
    @Override
    String category(){
        return "Premium";
    }
}
class Discount{
    double apply(double amount, double rate){
        return amount * rate;
    }

    double apply(double amount, double rate, double couponRate){
        double afterCustomerDiscount = amount - apply(amount, couponRate);
        return afterCustomerDiscount * couponRate;
    }
}
interface Receipt{
    void generateReceipt();
}
abstract class Payment implements Receipt{
    double amount;
    Payment(double amount){
        this.amount = amount;
    }
    abstract double calculateFee();
    abstract String feeLabel();
    abstract String paymentName();
    abstract String statusText();

    double finalPayable(){
        return amount + calculateFee();
    }

    void previewPayable(){
        System.out.printf("%-30s%10.2f%n", "Discounted amount", amount);
        System.out.printf("%-30s%10.2f%n", feeLabel(), calculateFee());
        System.out.printf("%-30s%10.2f%n", "Final payable", finalPayable());
    }

    @Override
    public void generateReceipt(){
        System.out.printf("%-30s%10.2f%n", feeLabel(), calculateFee());
        System.out.printf("%-30s%10.2f%n", "Final payable", finalPayable());
        System.out.println("Payment : "+ paymentName() + " ("+ statusText()+ ")");
    }
}
class UPIPayment extends Payment{
    UPIPayment(double amount){
        super(amount);
    }
    @Override
    double calculateFee(){
        return 0.0;
    }
    @Override
    String feeLabel(){
        return "UPI fee";
    }
    @Override
    String paymentName(){
        return "UPI";
    }
    @Override
    String statusText(){
        return "simulated successful";
    }
}
class CardPayment extends Payment{
    CardPayment(double amount){
        super(amount);
    }
    @Override
    double calculateFee(){
        return amount * 0.02;
    }
    @Override
    String feeLabel(){
        return "Card fee (2%)";
    }
    @Override
    String paymentName(){
        return "Credit Card";
    }
    @Override
    String statusText(){
        return "simulated successful";
    }
}
class CashPayment extends Payment{
    CashPayment(double amount){
        super(amount);
    }
    @Override
    double calculateFee(){
        return 50.0;
    }
    @Override
    String feeLabel(){
        return "COD fee (Rs.50)";
    }
    @Override
    String paymentName(){
        return "Cash on Delivery";
    }
    @Override
    String statusText(){
        return "collection pending";
    }
}
/* ===================== Bill ===================== */
class Bill {
    static final double COUPON_RATE = 0.05;

    int billId;
    Customer customer;
    Cart cart;
    boolean couponApplied;
    boolean closed;
    Discount discount = new Discount();

    Bill(int billId, Customer customer) {
        this.billId = billId;
        this.customer = customer;
        this.cart = new Cart();
    }

    boolean applyCoupon() {
        if (couponApplied) return false;
        couponApplied = true;
        return true;
    }

    double subtotal() {
        return cart.subtotal();
    }

    double customerDiscount() {
        return discount.apply(cart.subtotal(), customer.discountRate());
    }

    double couponDiscount() {
        return couponApplied
                ? discount.apply(cart.subtotal(), customer.discountRate(), COUPON_RATE)
                : 0.0;
    }

    double discountedAmount() {
        return subtotal() - customerDiscount() - couponDiscount();
    }

    private static int pct(double rate) {
        return (int) Math.round(rate * 100);
    }

    void printTotals() {
        System.out.printf("%-30s%10.2f%n", "Subtotal", subtotal());

        System.out.printf("%-30s%10.2f%n",
                "Customer discount (" + pct(customer.discountRate()) + "%)",
                customerDiscount());

        if (couponApplied)
            System.out.printf("%-30s%10.2f%n",
                    "Coupon discount (" + pct(COUPON_RATE) + "%)",
                    couponDiscount());

        System.out.printf("%-30s%10.2f%n",
                "Discounted amount", discountedAmount());
    }

    void printItems() {
        for (int i = 0; i < cart.count; i++) {
            Product p = cart.products[i];
            int q = cart.quantities[i];

            System.out.printf("%-12s %2d x %8.2f = %10.2f%n",
                    p.name, q, p.price, p.price * q);
        }
    }

    void preview() {
        System.out.println("\n=============== CURRENT BILL ===============");

        System.out.println("Bill ID: " + billId + "   Customer: " + customer.name
                + " (" + customer.category() + ")");

        if (cart.isEmpty()) {
            System.out.println("(no products added)");
        } else {
            printItems();
        }

        printTotals();

        System.out.println("============================================");
    }

    boolean finalizeBill(Payment payment, DBManager db) {
        if (cart.isEmpty()) {
            System.out.println("Cannot finalize an empty bill.");
            return false;
        }

        if (!cart.validateStock()) return false;

        try {
            db.saveBill(this, payment);
        } catch (SQLException e) {
            System.out.println("Database error, bill NOT finalized: " + e.getMessage());
            return false;
        }

        cart.updateStock();
        closed = true;

        System.out.println("\n=============== FINAL INVOICE ===============");

        System.out.println("Bill ID: " + billId + "   Customer: " + customer.name
                + " (" + customer.category() + ")");

        printItems();
        printTotals();
        payment.generateReceipt();

        System.out.println("Remaining stock: " + cart.stockSummary());
        System.out.println("Bill closed. Returning to main menu...");

        return true;
    }
}
/* ===================== MySQL access (JDBC) ===================== */
class DBManager {


static final String URL = System.getenv().getOrDefault(
    "DB_URL",
    "jdbc:mysql://localhost:3306/retail_billing?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
);

static final String USER = System.getenv().getOrDefault(
    "DB_USER",
    "root"
);

static final String PASS = System.getenv().getOrDefault(
    "DB_PASSWORD",
    "Adity@123"
);

Connection conn;

DBManager() throws SQLException {
    conn = DriverManager.getConnection(URL, USER, PASS);
}

    Product[] loadProducts() throws SQLException {

        try (Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM products")) {

            rs.next();

            if (rs.getInt(1) == 0) {
                st.executeUpdate(
                    "INSERT INTO products(product_id,name,price,stock) VALUES "
                    + "(101,'Keyboard',1200,5),(102,'Mouse',600,10),(103,'Headphones',2000,4)"
                );
            }
        }

        int n;

        try (Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM products")) {

            rs.next();
            n = rs.getInt(1);
        }

        Product[] list = new Product[n];

        try (Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(
                "SELECT product_id,name,price,stock FROM products ORDER BY product_id")) {

            int i = 0;

            while (rs.next() && i < n) {
                list[i++] = new Product(
                    rs.getInt(1),
                    rs.getString(2),
                    rs.getDouble(3),
                    rs.getInt(4)
                );
            }
        }

        return list;
    }

    int nextBillId() throws SQLException {

        try (Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(
                "SELECT COALESCE(MAX(bill_id),1000)+1 FROM bills")) {

            rs.next();
            return rs.getInt(1);
        }
    }

    void saveBill(Bill b, Payment pay) throws SQLException {

        conn.setAutoCommit(false);

        try {
            Cart c = b.cart;

            // 1. Deduct stock in database
            try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE products SET stock = stock - ? WHERE product_id = ? AND stock >= ?")) {

                for (int i = 0; i < c.count; i++) {
                    ps.setInt(1, c.quantities[i]);
                    ps.setInt(2, c.products[i].id);
                    ps.setInt(3, c.quantities[i]);

                    if (ps.executeUpdate() == 0)
                        throw new SQLException(
                            "Insufficient stock in database for " + c.products[i].name
                        );
                }
            }

            // 2. Save customer
            try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO customers(customer_id,name,category) VALUES (?,?,?) "
                + "ON DUPLICATE KEY UPDATE name=VALUES(name), category=VALUES(category)")) {

                ps.setInt(1, b.customer.customerId);
                ps.setString(2, b.customer.name);
                ps.setString(3, b.customer.category());
                ps.executeUpdate();
            }

            // 3. Save bill header
            try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO bills(bill_id,customer_id,subtotal,customer_discount,coupon_discount,"
                + "discounted_amount,payment_method,payment_fee,final_payable,payment_status) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?)")) {

                ps.setInt(1, b.billId);
                ps.setInt(2, b.customer.customerId);
                ps.setDouble(3, b.subtotal());
                ps.setDouble(4, b.customerDiscount());
                ps.setDouble(5, b.couponDiscount());
                ps.setDouble(6, b.discountedAmount());
                ps.setString(7, pay.paymentName());
                ps.setDouble(8, pay.calculateFee());
                ps.setDouble(9, pay.finalPayable());
                ps.setString(10, pay.statusText());

                ps.executeUpdate();
            }

            // 4. Save bill items
            try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO bill_items(bill_id,product_id,quantity,unit_price,line_total) "
                + "VALUES (?,?,?,?,?)")) {

                for (int i = 0; i < c.count; i++) {
                    ps.setInt(1, b.billId);
                    ps.setInt(2, c.products[i].id);
                    ps.setInt(3, c.quantities[i]);
                    ps.setDouble(4, c.products[i].price);
                    ps.setDouble(5, c.products[i].price * c.quantities[i]);

                    ps.executeUpdate();
                }
            }

            conn.commit();

        } catch (SQLException e) {
            conn.rollback();
            throw e;

        } finally {
            conn.setAutoCommit(true);
        }
    }

    void close() {
        try {
            if (conn != null)
                conn.close();
        } catch (SQLException ignored) {
        }
    }
}

/* ===================== Main ===================== */
public class Main {

    static Scanner sc = new Scanner(System.in);
    static Product[] catalogue;
    static DBManager db;
    static int nextBillId;

    // Read integer input
    static int readInt(String prompt) {
        System.out.print(prompt);

        try {
            int v = sc.nextInt();
            sc.nextLine();
            return v;

        } catch (InputMismatchException e) {
            sc.nextLine();
            throw e;
        }
    }

    // Find product using product ID
    static Product findProduct(int id) {
        for (int i = 0; i < catalogue.length; i++) {
            if (catalogue[i].id == id)
                return catalogue[i];
        }

        return null;
    }

    public static void main(String[] args) {

        try {
            db = new DBManager();

            catalogue = db.loadProducts();

            nextBillId = db.nextBillId();

        } catch (SQLException e) {

            System.out.println("Could not connect to MySQL: " + e.getMessage());

            System.out.println(
                "Check schema.sql, URL/USER/PASS and connector JAR."
            );

            return;
        }

        boolean running = true;

        while (running) {

            System.out.println("\n========== RETAIL BILLING SYSTEM ==========");
            System.out.println("1. Create New Bill");
            System.out.println("2. Exit");

            try {
                int choice = readInt("Enter your choice: ");

                switch (choice) {

                    case 1:
                        Bill b = createBill();

                        if (b != null)
                            billMenu(b);

                        break;

                    case 2:
                        System.out.println("Thank you. Goodbye!");
                        running = false;
                        break;

                    default:
                        System.out.println(
                            "Invalid choice. Please select 1 or 2."
                        );
                }

            } catch (InputMismatchException e) {

                System.out.println(
                    "Invalid input. Please enter a number."
                );
            }
        }

        db.close();
    }

    // Create new bill
    static Bill createBill() {

        int id = readInt("Enter customer ID: ");

        System.out.print("Enter customer name: ");
        String name = sc.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Customer name cannot be empty.");
            return null;
        }

        int cat = readInt(
            "Enter category (1. Regular / 2. Premium): "
        );

        Customer c;

        if (cat == 1) {
            c = new RegularCustomer(id, name);

        } else if (cat == 2) {
            c = new PremiumCustomer(id, name);

        } else {
            System.out.println("Invalid category.");
            return null;
        }

        Bill b = new Bill(nextBillId++, c);

        System.out.println(
            "Bill created successfully! (Bill ID: " + b.billId + ")"
        );

        return b;
    }

    // Bill management menu
    static void billMenu(Bill b) {

        while (!b.closed) {

            System.out.println("\n========== BILL MANAGEMENT MENU ==========");
            System.out.println("1. View Available Products");
            System.out.println("2. Add Product to Bill");
            System.out.println("3. Remove Product from Bill");
            System.out.println("4. View Current Bill");
            System.out.println("5. Apply Promotional Coupon");
            System.out.println("6. Checkout and Make Payment");
            System.out.println("7. Cancel Bill");

            try {
                int choice = readInt("Enter your choice: ");

                switch (choice) {

                    case 1:
                        viewProducts();
                        break;

                    case 2:
                        addProduct(b);
                        break;

                    case 3:
                        removeProduct(b);
                        break;

                    case 4:
                        b.preview();
                        break;

                    case 5:
                        applyCoupon(b);
                        break;

                    case 6:
                        checkout(b);
                        break;

                    case 7:
                        System.out.println(
                            "Bill " + b.billId +
                            " cancelled. Stock unchanged."
                        );
                        return;

                    default:
                        System.out.println(
                            "Invalid choice. Please select 1-7."
                        );
                }

            } catch (InputMismatchException e) {

                System.out.println(
                    "Invalid input. Please enter a number."
                );
            }
        }
    }

    // Display available products
    static void viewProducts() {

        System.out.println("\nID     Product      Price         Stock");

        for (int i = 0; i < catalogue.length; i++) {
            catalogue[i].displayStock();
        }
    }

    // Add product to bill
    static void addProduct(Bill b) {

        viewProducts();

        int id = readInt("\nEnter product ID: ");

        Product p = findProduct(id);

        if (p == null) {
            System.out.println("Product not found.");
            return;
        }

        int qty = readInt("Enter quantity: ");

        if (b.cart.addProduct(p, qty)) {
            System.out.println("Product added successfully.");
        }
    }

    // Remove product from bill
    static void removeProduct(Bill b) {

        int id = readInt("Enter product ID to remove: ");

        if (b.cart.removeProduct(id)) {
            System.out.println("Product removed successfully.");

        } else {
            System.out.println("Product not found in cart.");
        }
    }

    // Apply promotional coupon
    static void applyCoupon(Bill b) {

        if (b.applyCoupon()) {
            System.out.println("Coupon applied successfully! 5% discount.");

        } else {
            System.out.println("Coupon already applied.");
        }
    }

    // Checkout and payment
    static void checkout(Bill b) {

        if (b.cart.isEmpty()) {
            System.out.println("Cannot checkout an empty bill.");
            return;
        }

        b.preview();

        System.out.println("\nSelect Payment Method:");
        System.out.println("1. UPI");
        System.out.println("2. Credit Card");
        System.out.println("3. Cash on Delivery");

        int choice = readInt("Enter payment choice: ");

        Payment payment;

        double amount = b.discountedAmount();

        switch (choice) {

            case 1:
                payment = new UPIPayment(amount);
                break;

            case 2:
                payment = new CardPayment(amount);
                break;

            case 3:
                payment = new CashPayment(amount);
                break;

            default:
                System.out.println("Invalid payment method.");
                return;
        }

        System.out.println("\n========== PAYMENT SUMMARY ==========");

        payment.previewPayable();

        b.finalizeBill(payment, db);
    }
}




