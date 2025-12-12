namespace GrowingTogetherAPI.Models
{
    public class Blog
    {
        public string? blogID {  get; set; }
        public string blogTitle { get; set; }
        public string blogContent { get; set; }
        public string? blogImage { get; set; }
        public int? likes { get; set; }
        public int? comments { get; set; }
        public DateTime? datePublished { get; set; } 
        public string username { get; set; }
    }
}
