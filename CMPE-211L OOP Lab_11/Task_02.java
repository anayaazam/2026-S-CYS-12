// Task 02: inheritance
public class Main{
    static void main(){
        C c = new C();
        c.name();
        c.section();
    }
}
class B{
    public void name(){
        System.out.println("anaya");
    }
}
class C extends B{
    public void section() {
        System.out.println("CYS-12");}
}

