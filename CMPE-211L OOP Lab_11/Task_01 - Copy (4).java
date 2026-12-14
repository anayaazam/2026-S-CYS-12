//// Task 01: association
//public class Main{
//    static void main() {
//        B b = new B();
//        C c = new C();
//        b.name();
//        c.section();
//    }
//}
//class B{
//    public void name(){
//        System.out.println("anaya");
//    }
//}
//class C{
//    public void section() {
//        System.out.println("CYS-12");}
//}


//// Task 02: inheritance
//public class Main{
//    static void main(){
//        C c = new C();
//        c.name();
//        c.section();
//    }
//}
//class B{
//    public void name(){
//        System.out.println("anaya");
//    }
//}
//class C extends B{
//    public void section() {
//        System.out.println("CYS-12");}
//}


//// Task 03: two classes extending the same class
//public class Main{
//    static void main(){
//        C c = new C();
//        D d = new D();
//        c.name();
//        c.section();
//        d.name();
//        d.fname();
//    }
//}
//class B{
//    public void name(){
//        System.out.println("anaya");
//    }
//}
//class C extends B{
//    public void section() {
//        System.out.println("CYS-12");}
//}
//class D extends B{
//    public void fname(){
//        System.out.println("M.");
//    }
//}


//// Task 04: two classes extending the same class
//public class Main{
//    static void main(){
//        C c = new C();
//        c.Name();
//        System.out.println(((B)c).name);
//    }
//}
//class B{
//    String name = "anaya";
//    void Name(){
//        System.out.println(name);
//    }
//}
//class C extends B{
//    String name ="M.";
//    void Name(){
//        System.out.println(name);
//    }
//}



// Task 05:
public class Main{
    static void main(){
        D d = new D();
        E e = new E();
        System.out.println(((B)d).name);
        System.out.println(((C)e).fname);
    }
}
class B{
    String name = "anaya";
}
class C {
    String fname = "M.";
}
class D extends B{
    String section = "CYS-12";
}
class E extends C{
    int session = 2026;
}