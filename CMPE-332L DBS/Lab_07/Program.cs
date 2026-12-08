using System;
using System.Collections.Generic;
using System.Linq;  
using System.Threading.Tasks;
using System.Windows.Forms;
using DB_Lab07;

namespace DB_Lab07
{
    static class Program
    {
        [STAThread]
        static void Main()
        {
            Application.EnableVisualStyles();
            Application.SetCompatibleTextRenderingDefault(false);
            Application.Run(new Form1());
        }
    }
}
