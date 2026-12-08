using System;

namespace Lab_07
{
    // One row of the Sales by Region report (Orders table).
    public class SalesData
    {
        public string Region { get; set; }
        public int OrderID { get; set; }
        public DateTime OrderDate { get; set; }
    }
}
