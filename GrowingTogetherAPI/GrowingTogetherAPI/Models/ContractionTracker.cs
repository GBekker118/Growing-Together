namespace GrowingTogetherAPI.Models
{
    public class ContractionTracker
    {
        public string SessionId { get; set; }
        public string Username { get; set; }
        public DateTime StartTime { get; set; }
        public DateTime? EndTime { get; set; }
        public List<Contraction> Contractions { get; set; } = new List<Contraction>();
    }

    public class Contraction
    {
        public DateTime StartTime { get; set; }
        public DateTime? EndTime { get; set; }
        public double? DurationSeconds { get; set; }
        public double? IntervalSincePreviousSeconds { get; set; }
    }
}
