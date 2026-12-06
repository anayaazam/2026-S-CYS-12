class Car {
    String c1 = "BMW";
    String c2 = "Ferrari";
    String c3 = "Hyundai";

    @Override
    public String toString() {
        return "Cars{" +
                "c1='" + c1 + '\'' +
                ", c2='" + c2 + '\'' +
                ", c3='" + c3 + '\'' +
                '}';
    }
}
class Brand {
    Car c;
    void display(){
        System.out.println(c);
    }
}
public class Task_06 {
    static void main(String[] args) {
        Brand b1 = new Brand();
        Car car = new Car();
        b1.c = car;
        b1.display();
    }
}

