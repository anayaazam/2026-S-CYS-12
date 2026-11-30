using System;
using System.Data;
using MySql.Data.MySqlClient;

namespace Lab2
{
    public class DatabaseHelper
    {
        private readonly string serverName = "127.0.0.1";
        private readonly string port = "3306";
        private readonly string databaseName = "lab_02";
        private readonly string databaseUser = "travel";
        private readonly string databasePassword = "travel@92";

        private DatabaseHelper() { }

        private static DatabaseHelper _instance;
        public static DatabaseHelper Instance
        {
            get
            {
                if (_instance == null)
                    _instance = new DatabaseHelper();
                return _instance;
            }
        }

        public string DatabaseName => databaseName;
        public string DatabaseUser => databaseUser;

        public MySqlConnection GetConnection()
        {
            string connectionString =
                $"server={serverName};port={port};user={databaseUser};database={databaseName};password={databasePassword};";
            var connection = new MySqlConnection(connectionString);
            connection.Open();
            return connection;
        }

        // The caller must dispose the returned reader; disposing it also closes its connection.
        public MySqlDataReader GetData(string query, params MySqlParameter[] parameters)
        {
            var connection = GetConnection();
            try
            {
                var command = new MySqlCommand(query, connection);
                command.Parameters.AddRange(parameters);
                return command.ExecuteReader(CommandBehavior.CloseConnection);
            }
            catch
            {
                connection.Dispose();
                throw;
            }
        }

        public object GetScalar(string query, params MySqlParameter[] parameters)
        {
            using (var connection = GetConnection())
            using (var command = new MySqlCommand(query, connection))
            {
                command.Parameters.AddRange(parameters);
                return command.ExecuteScalar();
            }
        }

        public int Update(string query, params MySqlParameter[] parameters)
        {
            using (var connection = GetConnection())
            using (var command = new MySqlCommand(query, connection))
            {
                command.Parameters.AddRange(parameters);
                return command.ExecuteNonQuery();
            }
        }

        // Runs all statements in one transaction: either every statement is saved or none is.
        public void UpdateInTransaction(params (string Query, MySqlParameter[] Parameters)[] statements)
        {
            using (var connection = GetConnection())
            using (var transaction = connection.BeginTransaction())
            {
                foreach (var (query, parameters) in statements)
                {
                    using (var command = new MySqlCommand(query, connection, transaction))
                    {
                        command.Parameters.AddRange(parameters);
                        command.ExecuteNonQuery();
                    }
                }
                transaction.Commit();
            }
        }
    }
}
