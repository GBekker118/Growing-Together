namespace GrowingTogetherAPI.Models
{
    public class Baby
    {
        public string babyID { get; set; }
        public string? Name { get; set; }
        public DateTime ConceptionDate { get; set; }
        public DateTime ExpectedDate { get; set; }
        public float? BabyWeight { get; set; }
        public float? Length { get; set; }
        public string? Gender { get; set; }
        public string username { get; set; }

        public List<string> linkedUsers { get; set; } = new List<string>();
    }
}
