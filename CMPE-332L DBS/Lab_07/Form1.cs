using Microsoft.Reporting.WinForms;
using System;
using System.Collections;
using System.Windows.Forms;

namespace DB_Lab07
{
    public partial class Form1 : Form
    {
        public Form1()
        {
            InitializeComponent();
        }

        private void Form1_Load(object sender, EventArgs e)
        {
            dtpHiredAfter.Value = new DateTime(2020, 1, 1);

            LoadProductsReport();
            LoadEmployeesReport(null);
            LoadSalesReport();
        }

        // Task 1: Products report (ProductData.rdlc) bound to real data from the Products table.
        private void LoadProductsReport()
        {
            try
            {
                BindReport(reportViewerProducts, ReportRepository.GetProducts());
            }
            catch (Exception ex)
            {
                ShowDatabaseError("products", ex);
            }
        }

        // Task 2: Employee Details report (Emplyeedata.rdlc).
        // hiredAfter == null shows everyone; otherwise only employees hired after that date.
        private void LoadEmployeesReport(DateTime? hiredAfter)
        {
            try
            {
                var employees = ReportRepository.GetEmployees(hiredAfter);
                string filterText = hiredAfter.HasValue
                    ? "Employees hired after " + hiredAfter.Value.ToString("dd MMM yyyy")
                    : "Showing all employees";

                BindReport(reportViewerEmployees, employees,
                    new ReportParameter("FilterText", filterText));
            }
            catch (Exception ex)
            {
                ShowDatabaseError("employees", ex);
            }
        }

        // Task 3: Sales by Region report (SalesData.rdlc), grouped by region in the report.
        private void LoadSalesReport()
        {
            try
            {
                BindReport(reportViewerSales, ReportRepository.GetOrders());
            }
            catch (Exception ex)
            {
                ShowDatabaseError("orders", ex);
            }
        }

        private void btnApplyFilter_Click(object sender, EventArgs e)
        {
            LoadEmployeesReport(dtpHiredAfter.Value.Date);
        }

        private void btnShowAllEmployees_Click(object sender, EventArgs e)
        {
            LoadEmployeesReport(null);
        }

        // All three reports name their dataset "DataSet1".
        private static void BindReport(ReportViewer viewer, IEnumerable rows, params ReportParameter[] parameters)
        {
            viewer.LocalReport.DataSources.Clear();
            viewer.LocalReport.DataSources.Add(new ReportDataSource("DataSet1", rows));
            if (parameters.Length > 0)
                viewer.LocalReport.SetParameters(parameters);
            viewer.SetDisplayMode(DisplayMode.PrintLayout);
            viewer.ZoomMode = ZoomMode.PageWidth;
            viewer.RefreshReport();
        }

        private static void ShowDatabaseError(string what, Exception ex)
        {
            MessageBox.Show("Could not load " + what + " from the database:\n\n" + ex.Message,
                "Database Error", MessageBoxButtons.OK, MessageBoxIcon.Error);
        }
    }
}
