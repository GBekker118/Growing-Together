namespace GrowingTogetherAPI.Models
{
    public class BabyInvite
    {
        public string BabyID { get; set; }
        public string SenderUsername { get; set; }
        public string ReceiverEmail { get; set; }
        public string Status { get; set; } = "pending";
        public DateTime CreatedAt { get; set; }
        public DateTime ExpiresAt { get; set; }
    }
}
