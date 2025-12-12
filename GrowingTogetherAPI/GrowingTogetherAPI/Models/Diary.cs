namespace GrowingTogetherAPI.Models
{
    public class Diary
    {
        public string id { get; set; }
        public string username { get; set; }
        public string title { get; set; }
        public string content { get; set; }
        public string ? symptoms { get; set; }
        public string ? mood { get; set; }  
        public string date { get; set; } // Using String for API compatibility, format: "yyyy-MM-dd"
        public string ? createdAt { get; set; } // Using String for API compatibility, format: "yyyy-MM-ddTHH:mm:ssZ"
    }
}
