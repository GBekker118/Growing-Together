namespace GrowingTogetherAPI.Models
{
    public class Comment
    {
        public string commentID { get; set; }
        public string message { get; set; }
        public string author { get; set; }
        public DateTime? datePosted { get; set; }
        public string blogID { get; set; }
    }
}
