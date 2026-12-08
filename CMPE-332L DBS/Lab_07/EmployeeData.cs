using System;

namespace DB_Lab07
{
    // One row of the Employee Details report (Employees table).
    public class EmployeeData
    {
        public int EmployeeID { get; set; }
        public string FirstName { get; set; }
        public string LastName { get; set; }
        public string Title { get; set; }
        public DateTime HireDate { get; set; }
    }
}
