class D{
    String name = "Anaya";
}
class E{
    D d = new D();
    void display(){
        System.out.println(d.name);
    }
}
class Task_03{
    static void main() {
        D d1 = new D();
        E e = new E();
        e.d = d1;
    }
}