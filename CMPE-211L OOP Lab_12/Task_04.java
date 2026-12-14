class F{
    String name = "Anaya";
    String reg = "2026-S-CYS-12";
    String dep = "Cybersecurity";
    int age = 19;
}
class G extends F{
    void display(){
        System.out.println("Hello!");
    }
}
class Task_04{
    static void main() {
        G g = new G();
        System.out.println(g.name);
        System.out.println(g.reg);
        System.out.println(g.dep);
        System.out.println(g.age);
    }
}
