namespace GrowingTogetherAPI.Models
{
    public class DiaryViewModel
    {
        public string Id { get; set; }
        public string Username { get; set; }
        public string Title { get; set; }
        public string Content { get; set; }
        public string? Symptoms { get; set; }
        public string? Mood { get; set; }
        public string Date { get; set; }
        public string? CreatedAt { get; set; }
        public string FormattedDate { get; set; }
        public string FormattedCreatedAt { get; set; }

        public DiaryViewModel(Diary diary)
        {
            Id = diary.id;
            Username = diary.username;
            Title = diary.title;
            Content = diary.content;
            Symptoms = diary.symptoms;
            Mood = diary.mood;
            Date = diary.date;
            CreatedAt = diary.createdAt;
            
            // Format dates for better display
            FormattedDate = FormatDate(diary.date);
            FormattedCreatedAt = FormatDateTime(diary.createdAt);
        }

        private string FormatDate(string dateString)
        {
            if (DateTime.TryParse(dateString, out DateTime date))
            {
                return date.ToString("MMMM dd, yyyy");
            }
            return dateString;
        }

        private string FormatDateTime(string? dateTimeString)
        {
            if (string.IsNullOrEmpty(dateTimeString))
                return "Unknown";
                
            if (DateTime.TryParse(dateTimeString, out DateTime dateTime))
            {
                return dateTime.ToString("MMMM dd, yyyy 'at' h:mm tt");
            }
            return dateTimeString ?? "Unknown";
        }
    }
}