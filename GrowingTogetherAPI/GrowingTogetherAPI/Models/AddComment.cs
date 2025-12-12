namespace GrowingTogetherAPI.Models
{
    public class AddComment
    {
        public string username { get; set; }
        public string blogID { get; set; }
        public Comment comment { get; set; }
    }
}
