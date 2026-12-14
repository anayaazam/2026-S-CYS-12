// Task 03: two classes extending the same class
public class Main{
    static void main(){
        C c = new C();
        D d = new D();
        c.name();
        c.section();
        d.name();
        d.fname();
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
class D extends B{
    public void fname(){
        System.out.println("M.");
    }
}

