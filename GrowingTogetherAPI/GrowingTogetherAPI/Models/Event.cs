namespace GrowingTogetherAPI.Models
{
    public class Event
    {
        public string? EventID { get; set; }
        public string? Username { get; set; }
        public string? Title { get; set; }
        public string? Description { get; set; }
        public DateTime Date { get; set; }
        public string? Time { get; set; }
        public string? Category { get; set; }
    }
}
