using Firebase.Database;
using Firebase.Database.Query;
using GrowingTogetherAPI.Models;
using Microsoft.AspNetCore.Mvc;

namespace GrowingTogetherAPI.Controllers
{
    [ApiController]
    [Route("[controller]")]
    public class BabyController : Controller
    {
        // FirebaseClient to connect to the firebase realtime database
        private readonly FirebaseClient _firebase;

        public BabyController(FirebaseClient firebase)
        {
            _firebase = firebase;
        }

        // Post method to add a User's baby
        [HttpPost("add_baby")]
        public async Task<IActionResult> AddBaby(Baby baby)
        {
            if (baby == null)
                return BadRequest("Baby cannot be null.");

            if (baby.ConceptionDate == DateTime.MinValue || string.IsNullOrWhiteSpace(baby.username))
                return BadRequest("Please enter all required fields.");

            try
            {
                // Check if user exists
                var users = await _firebase.Child("Users").OnceAsync<Users>();
                var userExists = users.Any(u => u.Object.username == baby.username);
                if (!userExists)
                    return NotFound($"User with username '{baby.username}' does not exist.");


                // Calculate expected due date (40 weeks)
                baby.ExpectedDate = baby.ConceptionDate.AddDays(280);

                // Fetch existing babies for this user to determine count
                var babies = await _firebase
                    .Child("Babies")
                    .OnceAsync<Baby>();

                int userBabyCount = babies.Count(b => b.Object.username == baby.username);

                // Increment counter for babyID
                baby.babyID = $"{baby.username}:(Baby-{userBabyCount + 1})";

                baby.linkedUsers = new List<string> { baby.username };

                // Add baby to database
                await _firebase.Child("Babies").Child(baby.babyID).PutAsync(baby);

                return Ok($"User {baby.username} has added their baby successfully.");
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error saving baby: {ex.Message}");
            }
        }

        // Get method to retrieve baby info
        [HttpGet("get_baby_info")]
        public async Task<IActionResult> GetBabyInfo(string username)
        {
            if (string.IsNullOrEmpty(username))
                return BadRequest("Username cannot be null.");

            try
            {
                var allBabies = await _firebase.Child("Babies").OnceAsync<Baby>();

                // Only return babies where user is linked
                var userBabies = allBabies
                    .Where(b => b.Object.linkedUsers.Contains(username))
                    .Select(b => b.Object)
                    .ToList();

                if (!userBabies.Any())
                    return NotFound("No babies found for this user.");

                return Ok(userBabies);
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error fetching baby info: {ex.Message}");
            }
        }

        // Put method to update a baby's info
        [HttpPut("update_baby_info")]
        public async Task<IActionResult> UpdateBabyByUsername(string username, Baby updatedBaby)
        {
            if (string.IsNullOrEmpty(username))
                return BadRequest("Username cannot be empty.");

            if (updatedBaby == null)
                return BadRequest("Updated baby data cannot be empty.");

            try
            {
                var allBabies = await _firebase.Child("Babies").OnceAsync<Baby>();

                // Only update babies where user is linked
                var userBabies = allBabies
                    .Where(b => b.Object.linkedUsers.Contains(username))
                    .ToList();

                if (!userBabies.Any())
                    return NotFound($"No babies found linked to username '{username}'.");

                foreach (var baby in userBabies)
                {
                    bool weightUpdated = false;

                    if (!string.IsNullOrEmpty(updatedBaby.Name))
                        baby.Object.Name = updatedBaby.Name;

                    if (updatedBaby.Length != null)
                        baby.Object.Length = updatedBaby.Length;

                    if (!string.IsNullOrEmpty(updatedBaby.Gender))
                        baby.Object.Gender = updatedBaby.Gender;

                    if (updatedBaby.BabyWeight != null && baby.Object.BabyWeight != updatedBaby.BabyWeight)
                    {
                        weightUpdated = true;
                        baby.Object.BabyWeight = updatedBaby.BabyWeight;
                    }

                    await _firebase.Child("Babies").Child(baby.Key).PutAsync(baby.Object);

                    if (weightUpdated)
                    {
                        var existingWeights = await _firebase.Child("WeightTracker")
                            .Child("BabyWeight")
                            .OnceAsync<dynamic>();

                        var babyWeights = existingWeights
                            .Where(w => w.Object.BabyID == baby.Object.babyID)
                            .ToList();

                        int nextCounter = babyWeights.Count + 1;
                        string weightID = $"{baby.Object.babyID} - {nextCounter}";

                        var weightEntry = new
                        {
                            BabyID = baby.Object.babyID,
                            BabyWeight = baby.Object.BabyWeight,
                            DateUpdated = DateTime.UtcNow
                        };

                        await _firebase.Child("WeightTracker")
                            .Child("BabyWeight")
                            .Child(weightID)
                            .PutAsync(weightEntry);
                    }
                }

                return Ok($"Updated {userBabies.Count} baby record(s) linked to user {username}.");
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error updating baby info: {ex.Message}");
            }
        }

        // Get method to fetch all weight entries for a specific baby
        [HttpGet("get_baby_weights")]
        public async Task<IActionResult> GetBabyWeights(string username, string babyID)
        {
            if (string.IsNullOrEmpty(username) || string.IsNullOrEmpty(babyID))
                return BadRequest("Username and BabyID are required.");

            try
            {
                var baby = await _firebase.Child("Babies").Child(babyID).OnceSingleAsync<Baby>();
                if (baby == null || !baby.linkedUsers.Contains(username))
                    return BadRequest("User not authorized to view this baby's weights.");

                var allWeights = await _firebase.Child("WeightTracker")
                    .Child("BabyWeight")
                    .OnceAsync<BabyWeightEntry>();

                var babyWeights = allWeights
                    .Where(w => w.Object.BabyID == babyID)
                    .Select(w => new
                    {
                        WeightID = w.Key,
                        BabyWeight = w.Object.BabyWeight,
                        DateUpdated = w.Object.DateUpdated
                    })
                    .OrderBy(w => w.DateUpdated)
                    .ToList();

                if (!babyWeights.Any())
                    return NotFound($"No weight entries found for BabyID '{babyID}'.");

                return Ok(babyWeights);
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error fetching baby weights: {ex.Message}");
            }
        }

        // Get method to generate random names depending on the gender
        [HttpGet("baby_name_generator")]
        public IActionResult GetRandomName(string gender)
        {
            if (string.IsNullOrEmpty(gender))
                return BadRequest("Gender must be provided (boy or girl).");

            // List of boy names
            var boyNames = new List<string>
            {
                "Liam", "Noah", "Oliver", "Elijah", "James", "William", "Benjamin", "Lucas"
            };

            // List of girl names
            var girlNames = new List<string>
            {
                "Olivia", "Emma", "Ava", "Sophia", "Isabella", "Mia", "Charlotte", "Amelia"
            };

            // Select list based on gender
            List<string> selectedList = gender.ToLower() switch
            {
                "boy" => boyNames,
                "girl" => girlNames,
                _ => null
            };

            if (selectedList == null)
                return BadRequest("Invalid gender. Use 'boy' or 'girl'.");

            // Pick a random name
            var random = new Random();
            var randomName = selectedList[random.Next(selectedList.Count)];

            return Ok(new { name = randomName });
        }

        // Post method to send an invite
        [HttpPost("send_invite")]
        public async Task<IActionResult> SendInvite(string babyID, string receiverEmail, string senderUsername)
        {
            if (string.IsNullOrEmpty(babyID) || string.IsNullOrEmpty(receiverEmail) || string.IsNullOrEmpty(senderUsername))
                return BadRequest("Missing required fields.");

            try
            {
                // Fetch the baby
                var baby = await _firebase
                    .Child("Babies")
                    .Child(babyID)
                    .OnceSingleAsync<Baby>();

                if (baby == null)
                    return NotFound("Baby not found.");

                // Check if sender is allowed to invite
                if (!baby.linkedUsers.Contains(senderUsername))
                    return BadRequest("Sender not authorized to invite.");

                // Generate unique 4-digit invite code
                var random = new Random();
                string inviteCode = "INV" + random.Next(1000, 10000); 

                // Create an invite
                var invite = new BabyInvite
                {
                    BabyID = babyID,
                    SenderUsername = senderUsername,
                    ReceiverEmail = receiverEmail,
                    Status = "pending",
                    CreatedAt = DateTime.UtcNow,
                    ExpiresAt = DateTime.UtcNow.AddMinutes(10) // expires in 10 minutes
                };

                // Save invite in database
                await _firebase
                    .Child("BabyInvites")
                    .Child(inviteCode)
                    .PutAsync(invite);

                return Ok(new { message = "Invite sent successfully.", inviteCode });
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error sending invite: {ex.Message}");
            }
        }

        // Get method to display invite code
        [HttpGet("get_invite")]
        public async Task<IActionResult> GetInviteByReceiver(string receiverEmail)
        {
            if (string.IsNullOrEmpty(receiverEmail))
                return BadRequest("Receiver email is required.");

            try
            {
                // Fetch all invites
                var allInvites = await _firebase.Child("BabyInvites").OnceAsync<BabyInvite>();

                // Find the most recent pending invite sent to this email
                var invite = allInvites
                    .Where(i => string.Equals(i.Object.ReceiverEmail, receiverEmail, StringComparison.OrdinalIgnoreCase)
                                && i.Object.Status == "pending")
                    .OrderByDescending(i => i.Object.CreatedAt)
                    .FirstOrDefault();

                if (invite == null)
                    return NotFound("No pending invite found for this user.");

                // Return the invite code and details
                return Ok(new
                {
                    inviteCode = invite.Key,
                    invite.Object.BabyID,
                    invite.Object.SenderUsername,
                    invite.Object.ReceiverEmail,
                    invite.Object.CreatedAt,
                    invite.Object.ExpiresAt
                });
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error fetching invite: {ex.Message}");
            }
        }

        // Post method to accept an invite
        [HttpPost("accept_invite")]
        public async Task<IActionResult> AcceptInvite(string inviteCode, string receiverEmail)
        {
            if (string.IsNullOrEmpty(inviteCode) || string.IsNullOrEmpty(receiverEmail))
                return BadRequest("Invite code and receiver email are required.");

            try
            {
                // Fetch the invite
                var invite = await _firebase
                    .Child("BabyInvites")
                    .Child(inviteCode)
                    .OnceSingleAsync<BabyInvite>();

                if (invite == null)
                    return NotFound("Invite code not found.");

                if (invite.Status != "pending")
                    return BadRequest("Invite is no longer valid.");

                if (!string.Equals(invite.ReceiverEmail, receiverEmail, StringComparison.OrdinalIgnoreCase))
                    return BadRequest("This invite was not sent to this user.");

                if (DateTime.UtcNow > invite.ExpiresAt)
                    return BadRequest("Invite has expired.");

                // Look up the user by email to get their username
                var users = await _firebase.Child("Users").OnceAsync<Users>();
                var invitedUser = users.FirstOrDefault(u =>
                    string.Equals(u.Object.email, receiverEmail, StringComparison.OrdinalIgnoreCase));

                if (invitedUser == null)
                    return NotFound("No user found with this email.");

                string invitedUsername = invitedUser.Object.username;

                // Fetch the baby
                var baby = await _firebase
                    .Child("Babies")
                    .Child(invite.BabyID)
                    .OnceSingleAsync<Baby>();

                if (baby == null)
                    return NotFound("Baby not found.");

                // Add username to linkedUsers if not already present
                if (!baby.linkedUsers.Contains(invitedUsername))
                    baby.linkedUsers.Add(invitedUsername);

                // Save updated baby
                await _firebase.Child("Babies").Child(baby.babyID).PutAsync(baby);

                // DELETE the invite if invite is accepted
                await _firebase.Child("BabyInvites").Child(inviteCode).DeleteAsync();

                return Ok($"Baby {baby.Name} is now linked to user {invitedUsername}.");
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error accepting invite: {ex.Message}");
            }
        }

        // Delete method to remove any invites that are expired
        [HttpDelete("cleanup_invites")]
        public async Task<IActionResult> CleanupExpiredInvites()
        {
            try
            {
                var allInvites = await _firebase.Child("BabyInvites").OnceAsync<BabyInvite>();

                // Select invites that are either expired or not pending
                var expiredOrAccepted = allInvites
                    .Where(i => i.Object.Status != "pending" || DateTime.UtcNow > i.Object.ExpiresAt);

                foreach (var invite in expiredOrAccepted)
                {
                    await _firebase.Child("BabyInvites").Child(invite.Key).DeleteAsync();
                }

                return Ok($"{expiredOrAccepted.Count()} old/expired invites removed.");
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error cleaning up invites: {ex.Message}");
            }
        }
    }
}


