using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace StudentMangement
{
     public abstract class Person
    {
        //private fields
        private int id;
        private string name;
        private int age;

        //properties
        public int Id
        {
            get { return id; }
            set { id = value; }
        }
        public string Name
        {
            get { return name; }
            set { name = value; }
        }
        public int Age
        {
            get { return age; }
            set { age = value; }
        }
        //Private fields +Public properties = Encapsulation.

        //paramerterized Constructor

        public Person(int id, string name, int age)
        {
            this.id = id; //refers to current obj
            this.name = name;
            this.age = age;
        }

        //Abstract method
        public abstract void DisplayDetails();

        //normal method

        public void GetBasicInfo()
        {
            Console.WriteLine("ID: " + id);
            Console.WriteLine("Name: " + name);
            Console.WriteLine("Age: " + age);
        }

    }

}
