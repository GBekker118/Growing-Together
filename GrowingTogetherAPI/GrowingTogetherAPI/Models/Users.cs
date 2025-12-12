namespace GrowingTogetherAPI.Models
{
    public class Users
    {
        public string username { get; set; }
        public string email { get; set; }
        public string password { get; set; }
        public string relations { get; set; }
        public string firstName { get; set; }
        public string lastName { get; set; }

        public float? weight { get; set; }
    }
}
