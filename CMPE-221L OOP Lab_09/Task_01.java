// Task 01:
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;
public class Task_01 {
    public static void main(String[] args) throws IOException {
        Scanner sc = new Scanner(System.in);
        try (FileWriter file = new FileWriter("Students.csv")) {
            file.write("Name,Roll,Obtained_Marks,Total_Marks,Percentage,Grade\n");
            System.out.print("Enter number of students:");
            int std = sc.nextInt();
            sc.nextLine();
            for (int i = 0; i < std; i++) {
                System.out.print("Enter Students name:");
                String name = sc.nextLine();
                System.out.print("Enter students roll:");
                String roll = sc.nextLine();
                System.out.print("Enter obtained marks:");
                int obt = sc.nextInt();
                System.out.print("Enter total marks:");
                int total = sc.nextInt();
                sc.nextLine();
                if (total<=0 || obt < 0 || obt >total){
                    System.out.println("Invalid input, please enter the marks again.");
                    continue;
                }
                float percent = ((float) obt / total) * 100;
                System.out.printf("The percentage is %.2f%n" ,percent);
                if (percent >= 50) {
                    System.out.println("You have passed the exam.");
                } else {
                    System.out.println("You have failed the exam.");
                }
                String grade = "";
                if (percent >= 90)
                    grade = "A";
                else if (percent >= 80)
                    grade = "B";
                else if (percent >= 70)
                    grade = "C";
                else if (percent >= 60)
                    grade = "D";
                else if (percent >= 50)
                    grade = "E";
                else if (percent < 50)
                    grade = "F";
                System.out.println("Grade: "+ grade);
                file.write(name + "," + roll + "," + obt + "," + total + "," + percent+ "," + grade + "\n");
            }
        }
        sc.close();
    }
}

