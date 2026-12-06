class Student {
    String name;
    Course[] courses = new Course[10];
    int courseCount = 0;
    Student(String name) {
        this.name = name;
    }
    boolean isEnrolledIn(Course course) {
        for (int i = 0; i < courseCount; i++) {
            if (courses[i] == course) {
                return true;
            }
        }
        return false;
    }
    void enroll(Course course) {
        if (isEnrolledIn(course)) {
            System.out.println(name + " is already enrolled in " + course.name);
        } else if (courseCount == courses.length) {
            System.out.println(name + " cannot take more courses");
        } else if (course.isFull()) {
            System.out.println(course.name + " is full");
        } else {
            courses[courseCount] = course;
            courseCount++;
            course.addStudent(this);
            System.out.println(name + " enrolled in " + course.name);
        }
    }
    void showCourses() {
        System.out.print(name + " takes: ");
        for (int i = 0; i < courseCount; i++) {
            System.out.print(courses[i].name + " ");
        }
        System.out.println();
    }
    @Override
    public String toString() {
        return name;
    }
}
class Course {
    String name;
    Student[] students = new Student[10];
    int studentCount = 0;
    Course(String name) {
        this.name = name;
    }
    boolean isFull() {
        return studentCount == students.length;
    }
    void addStudent(Student student) {
        students[studentCount] = student;
        studentCount++;
    }
    void enroll(Student student) {
        student.enroll(this);
    }
    void showStudents() {
        System.out.print(name + " has: ");
        for (int i = 0; i < studentCount; i++) {
            System.out.print(students[i].name + " ");
        }
        System.out.println();
    }
    @Override
    public String toString() {
        return name;
    }
}
class Task_05 {
    public static void main(String[] args) {
        Student anaya = new Student("Anaya");
        Student fizza = new Student("Fizza");
        Student ushna = new Student("Ushna");
        Student fatima = new Student("Fatima");
        Course db = new Course("DB");
        Course oop = new Course("OOP");
        Course dld = new Course("DLD");
        Course mvc = new Course("MVC");
        anaya.enroll(db);
        anaya.enroll(oop);
        anaya.enroll(dld);
        fizza.enroll(db);
        fizza.enroll(mvc);
        ushna.enroll(oop);
        ushna.enroll(dld);
        ushna.enroll(mvc);
        fatima.enroll(db);
        fatima.enroll(oop);
        dld.enroll(fatima);
        anaya.enroll(db);
        System.out.println();
        anaya.showCourses();
        fizza.showCourses();
        ushna.showCourses();
        fatima.showCourses();
        System.out.println();
        db.showStudents();
        oop.showStudents();
        dld.showStudents();
        mvc.showStudents();
    }
}
