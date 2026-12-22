using System;
using System.Configuration;
using System.Data;
using System.Data.SqlClient;

namespace DBdemo.DAL
{
    /// <summary>
    /// Handles ADO.NET authentication queries against the dbo.Users table.
    /// </summary>
    public class UserRepository
    {
        private readonly string _connectionString;

        public UserRepository()
        {
            var settings = ConfigurationManager.ConnectionStrings["ConntionString"];
            if (settings == null || string.IsNullOrWhiteSpace(settings.ConnectionString))
            {
                throw new InvalidOperationException("Connection string 'ConntionString' was not found in Web.config.");
            }

            _connectionString = settings.ConnectionString;
        }

        /// <summary>
        /// Validates LoginId, Username, and Password against dbo.Users.
        /// </summary>
        public bool ValidateUser(string loginId, string username, string password)
        {
            const string sql = @"
                SELECT COUNT(1)
                FROM dbo.Users
                WHERE LoginId = @LoginId
                  AND Username = @Username
                  AND Password = @Password;";

            using (var conn = new SqlConnection(_connectionString))
            using (var cmd = new SqlCommand(sql, conn))
            {
                cmd.Parameters.Add("@LoginId", SqlDbType.VarChar, 50).Value = (loginId ?? string.Empty).Trim();
                cmd.Parameters.Add("@Username", SqlDbType.VarChar, 50).Value = (username ?? string.Empty).Trim();
                cmd.Parameters.Add("@Password", SqlDbType.VarChar, 100).Value = password ?? string.Empty;

                conn.Open();
                int count = Convert.ToInt32(cmd.ExecuteScalar());
                return count > 0;
            }
        }
    }
}
