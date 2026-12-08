using System;
using System.Collections.Generic;
using Lab_07;
using MySql.Data.MySqlClient;
namespace DB_Lab07
{
    public static class ReportRepository
    {
        private const string ConnectionString = "server=localhost;port=3306;user=root;password=YOUR_PASSWORD;database=company;";
        // Task 1: Product Name, Unit Price, Quantity Per Unit from Products.
        public static List<ProductData> GetProducts()
        {
            const string sql =
                "SELECT ProductName, QuantityPerUnit, UnitPrice " +
                "FROM Products " +
                "ORDER BY ProductName";

            var list = new List<ProductData>();
            using (var conn = new MySqlConnection(ConnectionString))
            using (var cmd = new MySqlCommand(sql, conn))
            {
                conn.Open();
                using (var reader = cmd.ExecuteReader())
                {
                    while (reader.Read())
                    {
                        list.Add(new ProductData
                        {
                            ProductName = reader.GetString("ProductName"),
                            QuantityPerUnit = reader.GetString("QuantityPerUnit"),
                            UnitPrice = reader.GetDecimal("UnitPrice")
                        });
                    }
                }
            }
            return list;
        }

        // Task 2: Employee Name, Title, Hire Date from Employees.
        // When hiredAfter has a value, only employees hired after that date are returned.
        public static List<EmployeeData> GetEmployees(DateTime? hiredAfter)
        {
            string sql =
                "SELECT EmployeeID, FirstName, LastName, Title, HireDate " +
                "FROM Employees ";
            if (hiredAfter.HasValue)
                sql += "WHERE HireDate > @HiredAfter ";
            sql += "ORDER BY HireDate";

            var list = new List<EmployeeData>();
            using (var conn = new MySqlConnection(ConnectionString))
            using (var cmd = new MySqlCommand(sql, conn))
            {
                if (hiredAfter.HasValue)
                    cmd.Parameters.AddWithValue("@HiredAfter", hiredAfter.Value.Date);

                conn.Open();
                using (var reader = cmd.ExecuteReader())
                {
                    while (reader.Read())
                    {
                        list.Add(new EmployeeData
                        {
                            EmployeeID = reader.GetInt32("EmployeeID"),
                            FirstName = reader.GetString("FirstName"),
                            LastName = reader.GetString("LastName"),
                            Title = reader.GetString("Title"),
                            HireDate = reader.GetDateTime("HireDate")
                        });
                    }
                }
            }
            return list;
        }

        // Task 3: Region, Order ID, Order Date from Orders (grouping is done in the report).
        public static List<SalesData> GetOrders()
        {
            const string sql =
                "SELECT Region, OrderID, OrderDate " +
                "FROM Orders " +
                "ORDER BY Region, OrderDate";

            var list = new List<SalesData>();
            using (var conn = new MySqlConnection(ConnectionString))
            using (var cmd = new MySqlCommand(sql, conn))
            {
                conn.Open();
                using (var reader = cmd.ExecuteReader())
                {
                    while (reader.Read())
                    {
                        list.Add(new SalesData
                        {
                            Region = reader.GetString("Region"),
                            OrderID = reader.GetInt32("OrderID"),
                            OrderDate = reader.GetDateTime("OrderDate")
                        });
                    }
                }
            }
            return list;
        }
    }
}
