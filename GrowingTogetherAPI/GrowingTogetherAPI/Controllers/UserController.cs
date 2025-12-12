using CloudinaryDotNet.Core;
using Firebase.Database;
using Firebase.Database.Query;
using GrowingTogetherAPI.Models;
using Microsoft.AspNetCore.Mvc;

namespace GrowingTogetherAPI.Controllers
{
    [ApiController]
    [Route("[controller]")]
    public class UserController : ControllerBase
    {
        // FirebaseClient to connect to the firebase realtime database
        private readonly FirebaseClient _firebase;

        public UserController(FirebaseClient firebase)
        {
            _firebase = firebase;
        }

        // Post method to register a User
        [HttpPost("register_user")]
        public async Task<IActionResult> Create_User(Users user)
        {
            // If user is null/empty
            if (user == null)
                return BadRequest("User cannot be null.");

            // If user email does not contain a "@" symbol
            if (!user.email.Contains("@"))
                return BadRequest("User email must contain @");

            // Convert role to lower case and prevent whitespaces
            string role = user.relations?.Trim().ToLower();
            // Weight check for if user is a mother
            if (role == "mother" && (user.weight == null || user.weight == 0))
                return BadRequest("Must enter weight");

            try
            {
                // Fetch all users under "Users"
                var usersData = await _firebase
                    .Child("Users")
                    .OnceAsync<Users>();

                // Check if username or email already exists
                if (usersData.Any(u => u.Object.username == user.username))
                    return BadRequest("Username is already in use.");

                if (usersData.Any(u => u.Object.email == user.email))
                    return BadRequest("Email is already in use.");

                if (role != "mother" && role != "father" && role != "family")
                    return BadRequest("Invalid role. Must be either 'mother', 'father' or 'family'.");

                // Hash user's password
                user.password = BCrypt.Net.BCrypt.HashPassword(user.password);

                // Save user in Firebase
                await _firebase
                    .Child("Users")
                    .Child(user.username)
                    .PutAsync(user);

                // If user is a mother and weight is entered, create the first weight tracker entry
                if (role == "mother" && user.weight != null && user.weight > 0)
                {
                    var momWeightEntry = new
                    {
                        username = user.username,
                        weight = user.weight,
                        dateUpdated = DateTime.UtcNow
                    };

                    // First entry id counter is 1
                    string weightID = $"{user.username} - 1";

                    await _firebase
                        .Child("WeightTracker")
                        .Child("MomWeight")
                        .Child(weightID)
                        .PutAsync(momWeightEntry);
                }

                return Ok($"User {user.username} added successfully.");
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error saving user: {ex.Message}");
            }
        }

        // Post method to login a user
        [HttpPost("login_user")]
        public async Task<IActionResult> login_User(string email, string password)
        {
            // Checks if email or password are empty
            if (string.IsNullOrEmpty(email) || string.IsNullOrEmpty(password))
            {
                return BadRequest("Email and password are required.");
            }

            try
            {
                // Fetch all users under "Users"
                var usersData = await _firebase
                    .Child("Users")
                    .OnceAsync<Users>();

                // Find the user with the matching email
                var userData = usersData.FirstOrDefault(u => u.Object.email.Equals(email, StringComparison.OrdinalIgnoreCase))?.Object;

                // If user is not found in the database
                if (userData == null)
                {
                    return BadRequest("User not found.");
                }

                // Verify/Decrpyt the hashed password of the user
                bool validPassword = BCrypt.Net.BCrypt.Verify(password, userData.password);
                // If not valid return error
                if (!validPassword)
                {
                    return BadRequest("Invalid password.");
                }

                // Message for if a user has successfully been logged in
                return Ok($"{userData.relations} {userData.username} has successfully logged in.");
            }
            catch (Exception ex)
            {
                // Error Message
                return StatusCode(500, $"Error logging in: {ex.Message}");
            }
        }

        // Get method to retrieve all current app users
        [HttpGet("getAllUsers")]
        public async Task<IActionResult> getAllUsers()
        {
            try
            {
                // Fetches all users in "Users"
                var usersData = await _firebase
                    .Child("Users")
                    .OnceAsync<Users>(); 

                var usersList = new List<Users>();
                // Adds users from "Users" to the usersList
                foreach (var u in usersData)
                {
                    var user = u.Object;
                    usersList.Add(user);
                }
                // Returns the list of users
                return Ok(usersList);
            }
            catch (Exception ex)
            {
                // Error Message
                return StatusCode(500, $"Error fetching users: {ex.Message}");
            }
        }

        // Put method to update a user's profile
        [HttpPut("update_userprofile")]
        public async Task<IActionResult> UpdateUserProfile(string username, Users updatedUser)
        {
            if (string.IsNullOrEmpty(username))
                return BadRequest("Username cannot be empty.");

            if (updatedUser == null)
                return BadRequest("Updated user data cannot be empty.");

            try
            {
                // Fetch the existing user
                var existingUser = await _firebase
                    .Child("Users")
                    .Child(username)
                    .OnceSingleAsync<Users>();

                if (existingUser == null)
                    return NotFound($"User '{username}' not found.");

                // Preserve data that shouldn't be changed
                updatedUser.password = existingUser.password;
                updatedUser.email = existingUser.email;

                // Handle username change
                if (!string.Equals(updatedUser.username, username, StringComparison.OrdinalIgnoreCase))
                {
                    var newKeyUser = await _firebase.Child("Users").Child(updatedUser.username).OnceSingleAsync<Users>();
                    if (newKeyUser != null)
                        return BadRequest("Username already in use.");

                    await _firebase.Child("Users").Child(username).DeleteAsync();
                    await _firebase.Child("Users").Child(updatedUser.username).PutAsync(updatedUser);
                    return Ok(updatedUser);
                }

                // Updatable fields
                existingUser.firstName = updatedUser.firstName;
                existingUser.lastName = updatedUser.lastName;

                // Track if weight changed
                bool weightUpdated = false;
                if (updatedUser.weight != null && updatedUser.weight != existingUser.weight)
                {
                    weightUpdated = true;
                    existingUser.weight = updatedUser.weight;
                }

                // Save updated user profile
                await _firebase.Child("Users").Child(username).PutAsync(existingUser);

                // If the user is a mother and weight was updated, log it in WeightTracker -> MomWeight
                if (weightUpdated && existingUser.relations?.ToLower() == "mother")
                {
                    // Fetch existing MomWeight entries to determine the counter
                    var existingWeights = await _firebase
                        .Child("WeightTracker")
                        .Child("MomWeight")
                        .OnceAsync<dynamic>();

                    int counter = existingWeights
                        .Count(w => w.Object.username == username) + 1;

                    var momWeightEntry = new
                    {
                        username = username,
                        weight = existingUser.weight,
                        dateUpdated = DateTime.UtcNow
                    };

                    string weightID = $"{username} - {counter}";

                    await _firebase
                        .Child("WeightTracker")
                        .Child("MomWeight")
                        .Child(weightID)
                        .PutAsync(momWeightEntry);
                }

                return Ok(existingUser);
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error updating user profile: {ex.Message}");
            }
        }

        // Put method to update a user's password
        [HttpPut("update_userpassword")]
        public async Task<IActionResult> UpdateUserPassword(string username, string newPassword)
        {
            if (string.IsNullOrEmpty(username))
                return BadRequest("Username cannot be empty.");

            if (string.IsNullOrEmpty(newPassword))
                return BadRequest("Password cannot be empty.");

            try
            {
                // Check if user exists
                var existingUser = await _firebase
                    .Child("Users")
                    .Child(username)
                    .OnceSingleAsync<Users>();

                if (existingUser == null)
                    return NotFound($"User '{username}' not found.");

                // Hash the new password
                string hashedPassword = BCrypt.Net.BCrypt.HashPassword(newPassword);

                // Use object so Firebase serializes it as JSON
                await _firebase
                    .Child("Users")
                    .Child(username)
                    .Child("password")
                    .PutAsync<object>(hashedPassword);

                return Ok("Password updated successfully.");
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error updating user password: {ex.Message}");
            }
        }

        // Get method to retrieve user's profile
        [HttpGet("get_user_profile")]
        public async Task<IActionResult> GetUserProfile(string username)
        {
            if (string.IsNullOrEmpty(username))
                return BadRequest("Username cannot be null or empty.");

            try
            {
                // Fetch the user by username
                var user = await _firebase
                    .Child("Users")
                    .Child(username)
                    .OnceSingleAsync<Users>();

                if (user == null)
                    return NotFound($"User '{username}' not found.");

                // Do not return the password
                user.password = null;

                return Ok(user);
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error fetching user profile: {ex.Message}");
            }
        }

        // Get all weight entries for a mother
        [HttpGet("get_mom_weight")]
        public async Task<IActionResult> GetMomWeightEntries(string username)
        {
            if (string.IsNullOrEmpty(username))
                return BadRequest("Username cannot be empty.");

            try
            {
                // Fetch all mom weight entries
                var allMomWeights = await _firebase
                    .Child("WeightTracker")
                    .Child("MomWeight")
                    .OnceAsync<MomWeightEntry>();

                // Filter entries for this username
                var userMomWeights = allMomWeights
                    .Where(w => w.Object.Username == username)
                    .Select(w => new
                    {
                        weightID = w.Key,
                        weight = w.Object.Weight,
                        dateUpdated = w.Object.DateUpdated
                    })
                    .ToList();

                if (!userMomWeights.Any())
                    return NotFound("No mom weight entries found for this user.");

                return Ok(userMomWeights);
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error fetching mom weight entries: {ex.Message}");
            }
        }
    }
}
