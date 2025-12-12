using CloudinaryDotNet.Core;
using Firebase.Database;
using Firebase.Database.Query;
using GrowingTogetherAPI.Models;
using Microsoft.AspNetCore.Mvc;

namespace GrowingTogetherAPI.Controllers
{
    [ApiController]
    [Route("[controller]")]
    public class CounterController : ControllerBase
    {
        // FirebaseClient to connect to the firebase realtime database
        private readonly FirebaseClient _firebase;

        public CounterController(FirebaseClient firebase)
        {
            _firebase = firebase;
        }

        // Post method to increment kick counter when pressed
        [HttpPost("increment_kick")]
        public async Task<IActionResult> IncrementKick(string username)
        {
            if (string.IsNullOrEmpty(username))
                return BadRequest("Username cannot be empty.");

            try
            {
                // Check if user exists and is a mother
                var user = await _firebase
                    .Child("Users")
                    .Child(username)
                    .OnceSingleAsync<Users>();

                // Error if user does not exist
                if (user == null)
                    return NotFound($"User '{username}' not found.");

                // Checks to see if user is a mother or not
                if (user.relations == null || !user.relations.Equals("mother", StringComparison.OrdinalIgnoreCase))
                    return Unauthorized("Only mothers can use the kick counter.");

                // Create unique key with increment logic
                var today = DateTime.UtcNow;
                string readableDate = today.ToString("d MMMM yyyy");
                string entryKey = $"{username} - {readableDate}";

                // Firebase path: Counters -> KickCounter -> (Username - Date)
                var existingEntry = await _firebase
                    .Child("Counters")
                    .Child("KickCounter")
                    .Child(entryKey)
                    .OnceSingleAsync<KickCounter>();

                if (existingEntry == null)
                {
                    var newKick = new KickCounter
                    {
                        Username = username,
                        KickCount = 1,
                        DateRecorded = today
                    };

                    await _firebase
                        .Child("Counters")
                        .Child("KickCounter")
                        .Child(entryKey)
                        .PutAsync(newKick);

                    return Ok($"Kick counter started for today: 1");
                }

                existingEntry.KickCount += 1;

                await _firebase
                    .Child("Counters")
                    .Child("KickCounter")
                    .Child(entryKey)
                    .PutAsync(existingEntry);

                return Ok($"Kick count updated: {existingEntry.KickCount}");
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error incrementing kick count: {ex.Message}");
            }
        }


        // Get method to retrive total kicks for a specific date 
        [HttpGet("get_kick_count")]
        public async Task<IActionResult> GetKickCount(string username, DateTime? date)
        {
            if (string.IsNullOrEmpty(username))
                return BadRequest("Username cannot be empty.");

            try
            {
                // Checks if user exists and is a mother
                var user = await _firebase
                    .Child("Users")
                    .Child(username)
                    .OnceSingleAsync<Users>();

                // Error if user does not exist
                if (user == null)
                    return NotFound($"User '{username}' not found.");

                // Checks to see if user is a mother or not
                if (user.relations == null || !user.relations.Equals("mother", StringComparison.OrdinalIgnoreCase))
                    return Unauthorized("Only mothers can view their kick data.");

                // Fetches the entry
                var queryDate = date?.ToUniversalTime() ?? DateTime.UtcNow;
                string readableDate = queryDate.ToString("d MMMM yyyy");
                string entryKey = $"{username} - {readableDate}";

                var entry = await _firebase
                    .Child("Counters")
                    .Child("KickCounter")
                    .Child(entryKey)
                    .OnceSingleAsync<KickCounter>();

                if (entry == null)
                    return NotFound($"No kick data found for {readableDate}");

                return Ok(new
                {
                    Username = entry.Username,
                    Date = entry.DateRecorded.ToString("d MMMM yyyy"),
                    TotalKicks = entry.KickCount
                });
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error fetching kick data: {ex.Message}");
            }
        }

        // Start a new contraction session
        [HttpPost("start_contraction")]
        public async Task<IActionResult> StartContractionSession(string username)
        {
            if (string.IsNullOrEmpty(username))
                return BadRequest("Username cannot be empty.");

            var user = await _firebase.Child("Users").Child(username).OnceSingleAsync<Users>();
            if (user == null) return NotFound($"User '{username}' not found.");
            if (user.relations?.ToLower() != "mother")
                return Unauthorized("Only mothers can track contractions.");

            string todayReadable = DateTime.UtcNow.ToString("dd MMMM yyyy");

            // Fetch existing sessions for today for this username
            var existingSessions = await _firebase
                .Child("Counters")
                .Child("Contractions")
                .Child(username)
                .OnceAsync<ContractionTracker>();

            int sessionNumber = existingSessions
                .Count(s => s.Key.StartsWith($"{username}-{todayReadable}")) + 1;

            string sessionKey = $"{username}-{todayReadable}-(Session:{sessionNumber})";
            string sessionKeyEncoded = Uri.EscapeDataString(sessionKey);

            var session = new ContractionTracker
            {
                SessionId = sessionKey,
                Username = username,
                StartTime = DateTime.UtcNow,
                Contractions = new List<Contraction>()
            };

            await _firebase
                .Child("Counters")
                .Child("Contractions")
                .Child(username)
                .Child(sessionKeyEncoded)
                .PutAsync(session);

            return Ok(new { Message = "Contraction session started.", SessionId = session.SessionId });
        }

        // Start a contraction (records start time)
        [HttpPost("start_single_contraction")]
        public async Task<IActionResult> StartSingleContraction(string sessionId, string username)
        {
            if (string.IsNullOrEmpty(username) || string.IsNullOrEmpty(sessionId))
                return BadRequest("Username and Session ID cannot be empty.");

            string sessionIdEncoded = Uri.EscapeDataString(sessionId);

            var session = await _firebase
                .Child("Counters")
                .Child("Contractions")
                .Child(username)
                .Child(sessionIdEncoded)
                .OnceSingleAsync<ContractionTracker>();

            if (session == null) return NotFound("Contraction session not found.");

            if (session.Contractions == null)
                session.Contractions = new List<Contraction>();

            var contraction = new Contraction { StartTime = DateTime.UtcNow };
            session.Contractions.Add(contraction);

            await _firebase
                .Child("Counters")
                .Child("Contractions")
                .Child(username)
                .Child(sessionIdEncoded)
                .PutAsync(session);

            return Ok(new
            {
                Message = "Contraction started.",
                TotalContractions = session.Contractions.Count,
                SessionId = session.SessionId
            });
        }

        // End a contraction (records end time)
        [HttpPost("end_single_contraction")]
        public async Task<IActionResult> EndSingleContraction(string sessionId, string username)
        {
            if (string.IsNullOrEmpty(sessionId) || string.IsNullOrEmpty(username))
                return BadRequest("Session ID and username cannot be empty.");

            string sessionIdEncoded = Uri.EscapeDataString(sessionId);

            var session = await _firebase
                .Child("Counters")
                .Child("Contractions")
                .Child(username)
                .Child(sessionIdEncoded)
                .OnceSingleAsync<ContractionTracker>();

            if (session == null) return NotFound("Contraction session not found.");
            if (session.Contractions == null || !session.Contractions.Any())
                return BadRequest("No contractions started in this session.");

            var lastContraction = session.Contractions.Last();
            if (lastContraction.EndTime != null)
                return BadRequest("The last contraction is already ended.");

            lastContraction.EndTime = DateTime.UtcNow;
            lastContraction.DurationSeconds = (lastContraction.EndTime.Value - lastContraction.StartTime).TotalSeconds;

            if (session.Contractions.Count > 1)
            {
                var prev = session.Contractions[^2];
                lastContraction.IntervalSincePreviousSeconds =
                    prev.EndTime.HasValue ? (lastContraction.StartTime - prev.EndTime.Value).TotalSeconds : null;
            }

            // Update contraction in numeric key
            int contractionNumber = session.Contractions.Count;
            await _firebase
                .Child("Counters")
                .Child("Contractions")
                .Child(username)
                .Child(sessionIdEncoded)
                .Child("Contractions")
                .Child(contractionNumber.ToString())
                .PutAsync(lastContraction);

            // Update session
            await _firebase
                .Child("Counters")
                .Child("Contractions")
                .Child(username)
                .Child(sessionIdEncoded)
                .PutAsync(session);

            return Ok(new
            {
                Message = "Contraction ended.",
                DurationSeconds = lastContraction.DurationSeconds,
                IntervalSincePreviousSeconds = lastContraction.IntervalSincePreviousSeconds,
                SessionId = session.SessionId
            });
        }

        // End the entire session and return stats
        [HttpPost("end_contraction_session")]
        public async Task<IActionResult> EndContractionSession(string sessionId, string username)
        {
            if (string.IsNullOrEmpty(sessionId) || string.IsNullOrEmpty(username))
                return BadRequest("Session ID and username cannot be empty.");

            string sessionIdEncoded = Uri.EscapeDataString(sessionId);

            var session = await _firebase
                .Child("Counters")
                .Child("Contractions")
                .Child(username)
                .Child(sessionIdEncoded)
                .OnceSingleAsync<ContractionTracker>();

            if (session == null) return NotFound("Contraction session not found.");
            if (session.Contractions == null || !session.Contractions.Any())
                return BadRequest("No contractions recorded in this session.");

            session.EndTime = DateTime.UtcNow;

            double averageDuration = session.Contractions.Any()
                ? session.Contractions.Average(c => c.DurationSeconds ?? 0)
                : 0;

            var intervals = session.Contractions
                .Where(c => c.IntervalSincePreviousSeconds != null)
                .Select(c => c.IntervalSincePreviousSeconds.Value);

            double averageInterval = intervals.Any() ? intervals.Average() : 0;

            await _firebase
                .Child("Counters")
                .Child("Contractions")
                .Child(username)
                .Child(sessionIdEncoded)
                .PutAsync(session);

            return Ok(new
            {
                Username = session.Username,
                SessionId = session.SessionId,
                StartTime = session.StartTime,
                EndTime = session.EndTime,
                TotalContractions = session.Contractions.Count,
                AverageDurationSeconds = averageDuration,
                AverageIntervalSeconds = averageInterval,
                Contractions = session.Contractions
            });
        }

        // Get current session
        [HttpGet("get_active_session")]
        public async Task<IActionResult> GetActiveSession(string username)
        {
            var todayReadable = DateTime.UtcNow.ToString("dd MMMM yyyy");

            var sessions = await _firebase
                .Child("Counters")
                .Child("Contractions")
                .Child(username)
                .OnceAsync<ContractionTracker>();

            var activeSession = sessions
                .Select(s => s.Object)
                .FirstOrDefault(s => s.EndTime == null);

            if (activeSession == null)
                return NotFound("No active session found.");

            return Ok(activeSession);
        }

    }
}
