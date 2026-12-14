abstract class User{
    String name;
    String email;
    int ID;
    abstract void login();

}
class Product{
    String pname;
    float price;
}
class Cust extends User{
    int id;
    Product p;
    void login(){
        System.out.println(name+ " logged in successfully.");
    }
    void purchase(){
        System.out.println("Customer name: " + name);
        System.out.println("Customer email: " + email);
        System.out.println("Customer ID: "+ ID);
        System.out.println("Product name: "+ p.pname);
        System.out.println("Product Price: "+ p.price);
    }
}
public class Task_06 {
    static void main() {
        Cust c = new Cust();
        Product p1 = new Product();
        p1.pname = "Laptop";
        p1.price = 150000.00F;
        c.p = p1;
        c.name = "Anaya";
        c.id = 101;
        c.email = "anayaazam@gmail.com";
        c.login();
        c.purchase();
    }
}
