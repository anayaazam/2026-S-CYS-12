abstract class H{
    abstract void name();
    abstract void age();
}
class I extends H{
    void name(){
        System.out.println("Anaya");
    }
    void age(){
        System.out.println(19);
    }
}
class J extends H{
    void name(){
        System.out.println("Ushna");
    }
    void age(){
        System.out.println(20);
    }
}
public class Task_05{
    static void main() {
        I i = new I();
        J j = new J();
        i.age();
        i.name();
        i.age();
        i.name();
    }
}