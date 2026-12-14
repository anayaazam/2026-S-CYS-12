class B{
    String name = "Anaya";
}
class C{
    B bc;
    void display(){
        System.out.println(bc.name);
    }
}
class Task_02{
    static void main() {
        C c = new C();
        B b = new B();
        c.display();
    }
}