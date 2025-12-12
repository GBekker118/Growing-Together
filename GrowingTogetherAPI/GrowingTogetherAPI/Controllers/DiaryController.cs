using Firebase.Database;
using Firebase.Database.Query;
using GrowingTogetherAPI.Models;
using Microsoft.AspNetCore.Mvc;

namespace GrowingTogetherAPI.Controllers
{
    [ApiController]
    [Route("[controller]")]
    public class DiaryController : Controller
    {
        // FirebaseClient to connect to the firebase realtime database
        private readonly FirebaseClient _firebase;

        public DiaryController(FirebaseClient firebase)
        {
            _firebase = firebase;
        }

        // GET method to retrieve all diary entries for a user
        [HttpGet("get_entries/{username}")]
        public async Task<IActionResult> GetDiaryEntries(string username)
        {
            if (string.IsNullOrEmpty(username))
                return BadRequest("Username cannot be empty.");

            try
            {
                // Check if user exists
                var users = await _firebase.Child("Users").OnceAsync<Users>();
                var userExists = users.Any(u => u.Object.username == username);
                if (!userExists)
                    return NotFound($"User with username '{username}' does not exist.");

                // Fetch diary entries for this user
                var diaries = await _firebase
                    .Child("Diary")
                    .OnceAsync<Diary>();

                var userDiaries = diaries
                    .Where(d => d.Object.username == username)
                    .Select(d => new DiaryViewModel(d.Object))
                    .OrderByDescending(d => d.CreatedAt)
                    .ToList();

                if (!userDiaries.Any())
                    return Ok(new { message = $"No diary entries found for user '{username}'.", entries = new List<DiaryViewModel>() });

                return Ok(new { message = $"Found {userDiaries.Count} diary entries for user '{username}'.", entries = userDiaries });
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error retrieving diary entries: {ex.Message}");
            }
        }

        // GET method to retrieve a specific diary entry
        [HttpGet("get_entry")]
        public async Task<IActionResult> GetDiaryEntry(string entryId)
        {
            if (string.IsNullOrEmpty(entryId))
                return BadRequest("Entry ID cannot be empty.");

            try
            {
                var diaryEntry = await _firebase
                    .Child("Diary")
                    .Child(entryId)
                    .OnceSingleAsync<Diary>();

                if (diaryEntry == null)
                    return NotFound($"Diary entry with ID '{entryId}' not found.");

                var viewModel = new DiaryViewModel(diaryEntry);
                return Ok(new { message = "Diary entry retrieved successfully.", entry = viewModel });
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error retrieving diary entry: {ex.Message}");
            }
        }

        // Post method to add a User's diary entry
        [HttpPost("add_diary")]
        public async Task<IActionResult> AddDiary(Diary diary)
        {
            if (diary == null)
                return BadRequest("Diary cannot be Empty.");

            try
            {
                // Check if user exists
                var users = await _firebase.Child("Users").OnceAsync<Users>();
                var userExists = users.Any(u => u.Object.username == diary.username);
                if (!userExists)
                    return NotFound($"User with username '{diary.username}' does not exist.");

                // Fetch existing diary entries for this user to determine count
                var diaries = await _firebase
                    .Child("Diary")
                    .OnceAsync<Diary>();

                int userDiaryCount = diaries.Count(b => b.Object.username == diary.username);

                // Set ID and timestamp
                diary.id = $"{diary.username}:Entry{userDiaryCount + 1}";
                diary.createdAt = DateTime.UtcNow.ToString("yyyy-MM-ddTHH:mm:ssZ");

                // Add Entry to database
                await _firebase.Child("Diary").Child(diary.id).PutAsync(diary);

                // Return the created diary as a view model
                var viewModel = new DiaryViewModel(diary);
                return Ok(new { message = $"User {diary.username} has added their diary entry successfully.", entry = viewModel });
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error saving Diary Entry: {ex.Message}");
            }
        }

        // PUT method to update an existing diary entry
        [HttpPut("update_entry")]
        public async Task<IActionResult> UpdateDiaryEntry(string entryId, Diary updatedDiary)
        {
            if (string.IsNullOrEmpty(entryId))
                return BadRequest("Entry ID cannot be empty.");

            if (updatedDiary == null)
                return BadRequest("Updated diary data cannot be empty.");

            try
            {
                // Check if entry exists
                var existingEntry = await _firebase
                    .Child("Diary")
                    .Child(entryId)
                    .OnceSingleAsync<Diary>();

                if (existingEntry == null)
                    return NotFound($"Diary entry with ID '{entryId}' not found.");

                // Verify ownership
                if (existingEntry.username != updatedDiary.username)
                    return Forbid("You can only update your own diary entries.");

                // Preserve original ID and createdAt
                updatedDiary.id = entryId;
                updatedDiary.createdAt = existingEntry.createdAt;

                // Update the entry
                await _firebase.Child("Diary").Child(entryId).PutAsync(updatedDiary);

                // Return the updated diary as a view model
                var viewModel = new DiaryViewModel(updatedDiary);
                return Ok(new { message = "Diary entry updated successfully.", entry = viewModel });
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error updating diary entry: {ex.Message}");
            }
        }

        // DELETE method to remove a diary entry
        [HttpDelete("delete_entry/{entryId}")]
        public async Task<IActionResult> DeleteDiaryEntry(string entryId, [FromQuery] string username)
        {
            if (string.IsNullOrEmpty(entryId))
                return BadRequest("Entry ID cannot be empty.");

            if (string.IsNullOrEmpty(username))
                return BadRequest("Username is required for authorization.");

            try
            {
                // Check if entry exists
                var existingEntry = await _firebase
                    .Child("Diary")
                    .Child(entryId)
                    .OnceSingleAsync<Diary>();

                if (existingEntry == null)
                    return NotFound($"Diary entry with ID '{entryId}' not found.");

                // Verify ownership
                if (existingEntry.username != username)
                    return Forbid("You can only delete your own diary entries.");

                // Delete the entry
                await _firebase.Child("Diary").Child(entryId).DeleteAsync();

                return Ok(new { message = "Diary entry deleted successfully." });
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error deleting diary entry: {ex.Message}");
            }
        }
    }
}