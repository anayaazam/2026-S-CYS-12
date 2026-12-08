namespace DB_Lab07
{
    partial class Form1
    {
        /// <summary>
        /// Required designer variable.
        /// </summary>
        private System.ComponentModel.IContainer components = null;

        /// <summary>
        /// Clean up any resources being used.
        /// </summary>
        /// <param name="disposing">true if managed resources should be disposed; otherwise, false.</param>
        protected override void Dispose(bool disposing)
        {
            if (disposing && (components != null))
            {
                components.Dispose();
            }
            base.Dispose(disposing);
        }

        private void InitializeComponent()
        {
            this.tabReports = new System.Windows.Forms.TabControl();
            this.tabProducts = new System.Windows.Forms.TabPage();
            this.reportViewerProducts = new Microsoft.Reporting.WinForms.ReportViewer();
            this.tabEmployees = new System.Windows.Forms.TabPage();
            this.reportViewerEmployees = new Microsoft.Reporting.WinForms.ReportViewer();
            this.panelEmployeeFilter = new System.Windows.Forms.Panel();
            this.btnShowAllEmployees = new System.Windows.Forms.Button();
            this.btnApplyFilter = new System.Windows.Forms.Button();
            this.dtpHiredAfter = new System.Windows.Forms.DateTimePicker();
            this.lblHiredAfter = new System.Windows.Forms.Label();
            this.tabSales = new System.Windows.Forms.TabPage();
            this.reportViewerSales = new Microsoft.Reporting.WinForms.ReportViewer();
            this.tabReports.SuspendLayout();
            this.tabProducts.SuspendLayout();
            this.tabEmployees.SuspendLayout();
            this.panelEmployeeFilter.SuspendLayout();
            this.tabSales.SuspendLayout();
            this.SuspendLayout();
            //
            // tabReports
            //
            this.tabReports.Controls.Add(this.tabProducts);
            this.tabReports.Controls.Add(this.tabEmployees);
            this.tabReports.Controls.Add(this.tabSales);
            this.tabReports.Dock = System.Windows.Forms.DockStyle.Fill;
            this.tabReports.Location = new System.Drawing.Point(0, 0);
            this.tabReports.Name = "tabReports";
            this.tabReports.SelectedIndex = 0;
            this.tabReports.Size = new System.Drawing.Size(984, 761);
            this.tabReports.TabIndex = 0;
            //
            // tabProducts
            //
            this.tabProducts.Controls.Add(this.reportViewerProducts);
            this.tabProducts.Location = new System.Drawing.Point(4, 25);
            this.tabProducts.Name = "tabProducts";
            this.tabProducts.Size = new System.Drawing.Size(976, 732);
            this.tabProducts.TabIndex = 0;
            this.tabProducts.Text = "Products";
            this.tabProducts.UseVisualStyleBackColor = true;
            //
            // reportViewerProducts
            //
            this.reportViewerProducts.Dock = System.Windows.Forms.DockStyle.Fill;
            this.reportViewerProducts.LocalReport.ReportEmbeddedResource = "Lab_07.ProductData.rdlc";
            this.reportViewerProducts.Location = new System.Drawing.Point(0, 0);
            this.reportViewerProducts.Name = "reportViewerProducts";
            this.reportViewerProducts.ServerReport.BearerToken = null;
            this.reportViewerProducts.Size = new System.Drawing.Size(976, 732);
            this.reportViewerProducts.TabIndex = 0;
            //
            // tabEmployees
            //
            this.tabEmployees.Controls.Add(this.reportViewerEmployees);
            this.tabEmployees.Controls.Add(this.panelEmployeeFilter);
            this.tabEmployees.Location = new System.Drawing.Point(4, 25);
            this.tabEmployees.Name = "tabEmployees";
            this.tabEmployees.Size = new System.Drawing.Size(976, 732);
            this.tabEmployees.TabIndex = 1;
            this.tabEmployees.Text = "Employees";
            this.tabEmployees.UseVisualStyleBackColor = true;
            //
            // reportViewerEmployees
            //
            this.reportViewerEmployees.Dock = System.Windows.Forms.DockStyle.Fill;
            this.reportViewerEmployees.LocalReport.ReportEmbeddedResource = "Lab_07.Emplyeedata.rdlc";
            this.reportViewerEmployees.Location = new System.Drawing.Point(0, 44);
            this.reportViewerEmployees.Name = "reportViewerEmployees";
            this.reportViewerEmployees.ServerReport.BearerToken = null;
            this.reportViewerEmployees.Size = new System.Drawing.Size(976, 688);
            this.reportViewerEmployees.TabIndex = 1;
            //
            // panelEmployeeFilter
            //
            this.panelEmployeeFilter.Controls.Add(this.btnShowAllEmployees);
            this.panelEmployeeFilter.Controls.Add(this.btnApplyFilter);
            this.panelEmployeeFilter.Controls.Add(this.dtpHiredAfter);
            this.panelEmployeeFilter.Controls.Add(this.lblHiredAfter);
            this.panelEmployeeFilter.Dock = System.Windows.Forms.DockStyle.Top;
            this.panelEmployeeFilter.Location = new System.Drawing.Point(0, 0);
            this.panelEmployeeFilter.Name = "panelEmployeeFilter";
            this.panelEmployeeFilter.Size = new System.Drawing.Size(976, 44);
            this.panelEmployeeFilter.TabIndex = 0;
            //
            // lblHiredAfter
            //
            this.lblHiredAfter.AutoSize = true;
            this.lblHiredAfter.Location = new System.Drawing.Point(12, 13);
            this.lblHiredAfter.Name = "lblHiredAfter";
            this.lblHiredAfter.Size = new System.Drawing.Size(148, 16);
            this.lblHiredAfter.TabIndex = 0;
            this.lblHiredAfter.Text = "Show employees hired after:";
            //
            // dtpHiredAfter
            //
            this.dtpHiredAfter.CustomFormat = "dd MMM yyyy";
            this.dtpHiredAfter.Format = System.Windows.Forms.DateTimePickerFormat.Custom;
            this.dtpHiredAfter.Location = new System.Drawing.Point(190, 10);
            this.dtpHiredAfter.Name = "dtpHiredAfter";
            this.dtpHiredAfter.Size = new System.Drawing.Size(140, 22);
            this.dtpHiredAfter.TabIndex = 1;
            //
            // btnApplyFilter
            //
            this.btnApplyFilter.Location = new System.Drawing.Point(345, 8);
            this.btnApplyFilter.Name = "btnApplyFilter";
            this.btnApplyFilter.Size = new System.Drawing.Size(110, 27);
            this.btnApplyFilter.TabIndex = 2;
            this.btnApplyFilter.Text = "Apply Filter";
            this.btnApplyFilter.UseVisualStyleBackColor = true;
            this.btnApplyFilter.Click += new System.EventHandler(this.btnApplyFilter_Click);
            //
            // btnShowAllEmployees
            //
            this.btnShowAllEmployees.Location = new System.Drawing.Point(465, 8);
            this.btnShowAllEmployees.Name = "btnShowAllEmployees";
            this.btnShowAllEmployees.Size = new System.Drawing.Size(110, 27);
            this.btnShowAllEmployees.TabIndex = 3;
            this.btnShowAllEmployees.Text = "Show All";
            this.btnShowAllEmployees.UseVisualStyleBackColor = true;
            this.btnShowAllEmployees.Click += new System.EventHandler(this.btnShowAllEmployees_Click);
            //
            // tabSales
            //
            this.tabSales.Controls.Add(this.reportViewerSales);
            this.tabSales.Location = new System.Drawing.Point(4, 25);
            this.tabSales.Name = "tabSales";
            this.tabSales.Size = new System.Drawing.Size(976, 732);
            this.tabSales.TabIndex = 2;
            this.tabSales.Text = "Sales by Region";
            this.tabSales.UseVisualStyleBackColor = true;
            //
            // reportViewerSales
            //
            this.reportViewerSales.Dock = System.Windows.Forms.DockStyle.Fill;
            this.reportViewerSales.LocalReport.ReportEmbeddedResource = "Lab_07.SalesData.rdlc";
            this.reportViewerSales.Location = new System.Drawing.Point(0, 0);
            this.reportViewerSales.Name = "reportViewerSales";
            this.reportViewerSales.ServerReport.BearerToken = null;
            this.reportViewerSales.Size = new System.Drawing.Size(976, 732);
            this.reportViewerSales.TabIndex = 0;
            //
            // Form1
            //
            this.AutoScaleDimensions = new System.Drawing.SizeF(8F, 16F);
            this.AutoScaleMode = System.Windows.Forms.AutoScaleMode.Font;
            this.ClientSize = new System.Drawing.Size(984, 761);
            this.Controls.Add(this.tabReports);
            this.Margin = new System.Windows.Forms.Padding(3, 2, 3, 2);
            this.Name = "Form1";
            this.StartPosition = System.Windows.Forms.FormStartPosition.CenterScreen;
            this.Text = "Lab 07 - Reports";
            this.Load += new System.EventHandler(this.Form1_Load);
            this.tabReports.ResumeLayout(false);
            this.tabProducts.ResumeLayout(false);
            this.tabEmployees.ResumeLayout(false);
            this.panelEmployeeFilter.ResumeLayout(false);
            this.panelEmployeeFilter.PerformLayout();
            this.tabSales.ResumeLayout(false);
            this.ResumeLayout(false);

        }

        private System.Windows.Forms.TabControl tabReports;
        private System.Windows.Forms.TabPage tabProducts;
        private System.Windows.Forms.TabPage tabEmployees;
        private System.Windows.Forms.TabPage tabSales;
        private Microsoft.Reporting.WinForms.ReportViewer reportViewerProducts;
        private Microsoft.Reporting.WinForms.ReportViewer reportViewerEmployees;
        private Microsoft.Reporting.WinForms.ReportViewer reportViewerSales;
        private System.Windows.Forms.Panel panelEmployeeFilter;
        private System.Windows.Forms.Label lblHiredAfter;
        private System.Windows.Forms.DateTimePicker dtpHiredAfter;
        private System.Windows.Forms.Button btnApplyFilter;
        private System.Windows.Forms.Button btnShowAllEmployees;
    }
}
