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
