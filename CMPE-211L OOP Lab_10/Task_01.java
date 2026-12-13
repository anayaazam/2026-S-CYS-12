class Customer {
    String c_id;
    String name;
    public Customer(String c_id, String name) {
        this.c_id = c_id;
        this.name = name;
    }
    @Override
    public String toString() {
        return "Customer{" +
                "name='" + name + '\'' +
                ", customerId='" + c_id + '\'' +
                '}';
    }
    void c_display() {
        System.out.println("Customer Name: " + name);
        System.out.println("Customer ID: " + c_id);
    }
}
class Products {
    String p_Id;
    String p_Name;
    double price;
    int quantity;
    public Products(double price, String p_Id, String p_Name,int quantity){
        this.price = price;
        this.p_Id = p_Id;
        this.p_Name = p_Name;
        this.quantity = quantity;
    }
    @Override
    public String toString() {
        return "products{" +
                "p_Id='" + p_Id + '\'' +
                ", p_Name='" + p_Name + '\'' +
                ", price=" + price +
                ", quantity=" + quantity +
                '}';
    }
    void p_display(){
        System.out.println("Product ID: " + p_Id);
        System.out.println("Product Name: " + p_Name);
        System.out.println("Product Quantity: " + quantity);
        System.out.println("Product Price: " + price);
    }

    void quantity() {
        System.out.println(p_Name + " :" + price + " x " +  quantity + " = " + (price * quantity));
    }
}
//        Product[] products = new Product[10];
//        int count = 0;
//        void addProduct(Product p) {
//            products[count] = p;
//            count++;
//    }
//      double getTotal() {
//            double total = 0;
//      for (int i = 0; i < count; i++) {
//            total = total + (products[i].price * products[i].quantity);
//        }
//        return total;
//    }
//    void displayCart() {
//        System.out.println("\n--- Shopping Cart ---");
//        for (int i = 0; i < count; i++) {
//            Product p = products[i];
//            System.out.println(p.productName + " x " + p.quantity +
//                    " = " + (p.price * p.quantity));
//        }
//        System.out.println("Total Bill: " + getTotal());
//    }
//}
//cart
class Task_01 {
    static void main(String[] args) {
        Customer c = new Customer("386","anaya");
        Products p = new Products(1000, "101", "bulbs", 2);
        p.quantity();
        c.c_display();
        p.p_display();
    }
}
