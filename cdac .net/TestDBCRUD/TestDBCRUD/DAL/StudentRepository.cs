using System.Data;
using Microsoft.Data.SqlClient;
using TestDBCRUD.Models;

namespace TestDBCRUD.DAL
{
    public class StudentRepository
    {
        private readonly string _connectionString;

        public StudentRepository(IConfiguration configuration)
        {
            _connectionString = configuration.GetConnectionString("DefaultConnection")
                ?? throw new InvalidOperationException("Connection string 'DefaultConnection' not found.");
        }

        public List<Student> GetAll()
        {
            var students = new List<Student>();
            const string sql = @"
                SELECT StudentId, StudentName, Email, Mobile, Course, Gender
                FROM dbo.Student
                ORDER BY StudentId DESC;";

            using var conn = new SqlConnection(_connectionString);
            using var cmd = new SqlCommand(sql, conn);
            conn.Open();
            using var reader = cmd.ExecuteReader();
            while (reader.Read())
            {
                students.Add(MapStudent(reader));
            }
            return students;
        }

        public Student? GetById(int studentId)
        {
            const string sql = @"
                SELECT StudentId, StudentName, Email, Mobile, Course, Gender
                FROM dbo.Student
                WHERE StudentId = @StudentId;";

            using var conn = new SqlConnection(_connectionString);
            using var cmd = new SqlCommand(sql, conn);
            cmd.Parameters.Add("@StudentId", SqlDbType.Int).Value = studentId;
            conn.Open();
            using var reader = cmd.ExecuteReader();
            return reader.Read() ? MapStudent(reader) : null;
        }

        public int Create(Student student)
        {
            const string sql = @"
                INSERT INTO dbo.Student (StudentName, Email, Mobile, Course, Gender)
                VALUES (@StudentName, @Email, @Mobile, @Course, @Gender);
                SELECT CAST(SCOPE_IDENTITY() AS INT);";

            using var conn = new SqlConnection(_connectionString);
            using var cmd = new SqlCommand(sql, conn);
            AddStudentParameters(cmd, student);
            conn.Open();
            return (int)cmd.ExecuteScalar()!;
        }

        public bool Update(Student student)
        {
            const string sql = @"
                UPDATE dbo.Student
                SET StudentName = @StudentName,
                    Email       = @Email,
                    Mobile      = @Mobile,
                    Course      = @Course,
                    Gender      = @Gender
                WHERE StudentId = @StudentId;";

            using var conn = new SqlConnection(_connectionString);
            using var cmd = new SqlCommand(sql, conn);
            cmd.Parameters.Add("@StudentId", SqlDbType.Int).Value = student.StudentId;
            AddStudentParameters(cmd, student);
            conn.Open();
            return cmd.ExecuteNonQuery() > 0;
        }

        public bool Delete(int studentId)
        {
            const string sql = "DELETE FROM dbo.Student WHERE StudentId = @StudentId;";

            using var conn = new SqlConnection(_connectionString);
            using var cmd = new SqlCommand(sql, conn);
            cmd.Parameters.Add("@StudentId", SqlDbType.Int).Value = studentId;
            conn.Open();
            return cmd.ExecuteNonQuery() > 0;
        }

        private static void AddStudentParameters(SqlCommand cmd, Student student)
        {
            cmd.Parameters.Add("@StudentName", SqlDbType.VarChar, 100).Value = student.StudentName.Trim();
            cmd.Parameters.Add("@Email", SqlDbType.VarChar, 100).Value = student.Email.Trim();
            cmd.Parameters.Add("@Mobile", SqlDbType.VarChar, 15).Value = student.Mobile.Trim();
            cmd.Parameters.Add("@Course", SqlDbType.VarChar, 50).Value = student.Course.Trim();
            cmd.Parameters.Add("@Gender", SqlDbType.VarChar, 10).Value = student.Gender.Trim();
        }

        private static Student MapStudent(SqlDataReader reader) => new()
        {
            StudentId = reader.GetInt32(reader.GetOrdinal("StudentId")),
            StudentName = reader.GetString(reader.GetOrdinal("StudentName")),
            Email = reader.GetString(reader.GetOrdinal("Email")),
            Mobile = reader.GetString(reader.GetOrdinal("Mobile")),
            Course = reader.GetString(reader.GetOrdinal("Course")),
            Gender = reader.GetString(reader.GetOrdinal("Gender"))
        };
    }
}