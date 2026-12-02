using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace Session3Demo
{
    internal class Program
    {
        static void Main(string[] args)
        {
            Console.WriteLine("Welcome Enter Your Name: " );
            string name = Console.ReadLine();
            //int age = Convert.ToInt32(Console.ReadLine());
            Console.WriteLine("Enter Your age : ");
            int age = int.Parse(Console.ReadLine());
            //double percentage = Convert.ToDouble(Console.ReadLine());
            Console.WriteLine("Enter Percentage : ");
            double percentage = double.Parse(Console.ReadLine());
            Console.WriteLine("Welcome"+name); //use to print the out put 
            Console.WriteLine("Your age is "+age);
            Console.WriteLine("You got this much "+percentage+" percentage.");
            //var keyword
            var age2 = 22;
            var name2 = "heloomwi"; //compiler automatically give the datatype
        }
    }
}
