using Firebase.Database;
using Firebase.Database.Query;
using GrowingTogetherAPI.Models;
using Microsoft.AspNetCore.Mvc;

namespace GrowingTogetherAPI.Controllers
{
    [ApiController]
    [Route("[controller]")]
    public class EventsController : ControllerBase
    {
        private readonly FirebaseClient _firebase;

        public EventsController(FirebaseClient firebase)
        {
            _firebase = firebase;
        }

        // POST method to add a new event/appointment
        [HttpPost("add_event")]
        public async Task<IActionResult> AddEvent(Event newEvent)
        {
            if (newEvent == null || string.IsNullOrEmpty(newEvent.Username))
                return BadRequest("Invalid event data.");

            try
            {
                // Fetch all existing events for this user
                var existingEvents = await _firebase
                    .Child("Events")
                    .Child(newEvent.Username)
                    .OnceAsync<Event>();

                // Count how many events have the same title 
                int counter = existingEvents
                    .Count(e => e.Object.Title.Equals(newEvent.Title, StringComparison.OrdinalIgnoreCase)) + 1;

                // Create custom event ID
                newEvent.EventID = $"{newEvent.Title} - {counter}";

                // Save under the user's username
                await _firebase
                    .Child("Events")
                    .Child(newEvent.Username)
                    .Child(newEvent.EventID)
                    .PutAsync(newEvent);

                return Ok($"Event '{newEvent.EventID}' added successfully for {newEvent.Username}");
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error adding event: {ex.Message}");
            }
        }


        // GET method to retrieve all events for a user
        [HttpGet("get_events")]
        public async Task<IActionResult> GetEvents(string username)
        {
            if (string.IsNullOrEmpty(username))
                return BadRequest("Username cannot be empty.");

            try
            {
                var events = await _firebase
                    .Child("Events")
                    .Child(username)
                    .OnceAsync<Event>();

                var list = events.Select(e => e.Object)
                                 .OrderBy(e => e.Date)
                                 .ToList();

                return Ok(list);
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error fetching events: {ex.Message}");
            }
        }

        // DELETE method to remove an event by its ID
        [HttpDelete("delete_event")]
        public async Task<IActionResult> DeleteEvent(string username, string eventId)
        {
            if (string.IsNullOrEmpty(username) || string.IsNullOrEmpty(eventId))
                return BadRequest("Username and EventID are required.");

            try
            {
                await _firebase
                    .Child("Events")
                    .Child(username)
                    .Child(eventId)
                    .DeleteAsync();

                return Ok("Event deleted successfully.");
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error deleting event: {ex.Message}");
            }
        }
    }
}
