using System;
namespace CLO1
{
    class Program
    {
        static void Main(string[] args)
        {
            while (true)
            {
                Console.WriteLine();
                Console.WriteLine("====== LO1 Practice Tasks ======");
                Console.WriteLine("1. P1Task1 - Greet by name");
                Console.WriteLine("2. P1Task2 - Count down from 10");
                Console.WriteLine("3. P1Task3 - Sum from 1 to n");
                Console.WriteLine("4. P1Task4 - Even or odd");
                Console.WriteLine("5. P1Task5 - Characters on new lines");
                Console.WriteLine("6. P1Task6 - Store and display 5 integers");
                Console.WriteLine("7. Exit");
                Console.Write("Select an option (1-7): ");

                string input = Console.ReadLine();
                if (input == null)
                    return;
                Console.WriteLine();

                switch (input.Trim())
                {
                    case "1": P1Task1.Main(); break;
                    case "2": P1Task2.Main(); break;
                    case "3": P1Task3.Main(); break;
                    case "4": P1Task4.Main(); break;
                    case "5": P1Task5.Main(); break;
                    case "6": P1Task6.Main(); break;
                    case "7": return;
                    default: Console.WriteLine("Invalid choice."); break;
                }
            }
        }
    }
}
