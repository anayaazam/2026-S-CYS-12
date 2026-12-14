// Task 04: two classes extending the same class
public class Main{
    static void main(){
        C c = new C();
        c.Name();
        System.out.println(((B)c).name);
    }
}
class B{
    String name = "anaya";
    void Name(){
        System.out.println(name);
    }
}
class C extends B{
    String name ="M.";
    void Name(){
        System.out.println(name);
    }
}

