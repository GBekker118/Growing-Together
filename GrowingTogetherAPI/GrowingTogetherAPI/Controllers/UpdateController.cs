using Firebase.Database;
using Firebase.Database.Query;
using GrowingTogetherAPI.Models;
using GrowingTogetherAPI.Services;
using Microsoft.AspNetCore.Mvc;

namespace GrowingTogetherAPI.Controllers
{
    [ApiController]
    [Route("[controller]")]
    public class UpdateController : Controller
    {
        private readonly FirebaseClient _firebase;

        public UpdateController(FirebaseClient firebase)
        {
            _firebase = firebase;
        }

        // GET method for getting the weekly update to display on dashboard
        [HttpGet("get_weekly_update_mom")]
        public async Task<IActionResult> GetWeeklyOverviewMom(string username)
        {
            try
            {
                // Fetch babies
                var babies = await _firebase.Child("Babies").OnceAsync<Baby>();
                if (babies == null || !babies.Any())
                    return NotFound("No babies found in the database.");

                // Find baby linked to user
                var babyEntry = babies.FirstOrDefault(b => b.Object.linkedUsers.Contains(username));
                if (babyEntry == null)
                    return NotFound($"No baby found linked to user: {username}");

                var babe = babyEntry.Object;

                // Ensure ConceptionDate is valid
                if (babe.ConceptionDate == default)
                    return BadRequest("Conception date not found for this baby.");

                // Calculate gestational weeks
                int totalDays = (DateTime.Now.Date - babe.ConceptionDate.Date).Days;
                int weeks = Math.Max(0, totalDays / 7);

                // Get message from service
                var message = UpdateServiceMom.WeeklyMessage(weeks);
                if (message == null)
                    return Ok(new { week = weeks, message = "No weekly message available yet." });

                return Ok(new { week = weeks, message });
            }
            catch (Exception ex)
            {
                // Log and return the error for debugging
                return StatusCode(500, new { error = ex.Message, stackTrace = ex.StackTrace });
            }
        }
        [HttpGet("get_weekly_update_next_mom")]
        public async Task<IActionResult> GetWeeklyOverviewMomNext(int week)
        {
            try
            {
                if (week >= 40)
                    return BadRequest("You have reached week 40. No further updates available.");

                int weeks = week + 1;
                var message = UpdateServiceMom.WeeklyMessage(weeks);

                if (message == null)
                    return Ok(new { week = weeks, message = "No weekly message available yet." });

                return Ok(new { week = weeks, message });
            }
            catch (Exception ex)
            {
                return StatusCode(500, new { error = ex.Message, stackTrace = ex.StackTrace });
            }
        }

        [HttpGet("get_weekly_update_previous_mom")]
        public async Task<IActionResult> GetWeeklyOverviewMomPrevious(int week)
        {
            try
            {
                if (week <= 1)
                    return BadRequest("You are at week 1. No previous updates available.");

                int weeks = week - 1;
                var message = UpdateServiceMom.WeeklyMessage(weeks);

                if (message == null)
                    return Ok(new { week = weeks, message = "No weekly message available yet." });

                return Ok(new { week = weeks, message });
            }
            catch (Exception ex)
            {
                return StatusCode(500, new { error = ex.Message, stackTrace = ex.StackTrace });
            }
        }

        [HttpGet("get_partner_weekly_update")]
        public async Task<IActionResult> GetPartnerMessageAsync(string username)
        {
            try
            {
                var babies = await _firebase.Child("Babies").OnceAsync<Baby>();
                var babe = babies.First(b => b.Object.linkedUsers.Contains(username)).Object;

                int totalDays = (DateTime.Now.Date - babe.ConceptionDate.Date).Days;
                int weeks = totalDays / 7;

                var message = UpdateServicePartner.PartnerWeeklyMessage(weeks);
                if (message == null)
                    return NotFound($"No partner update found for week {weeks}.");

                return Ok(new { week = weeks, message });
            }
            catch (Exception ex)
            {
                return StatusCode(500, new { error = ex.Message, stackTrace = ex.StackTrace });
            }
        }

        [HttpGet("get_partner_weekly_update_next")]
        public async Task<IActionResult> GetNextPartnerMessageAsync(int weeks)
        {
            try
            {
                if (weeks >= 40)
                    return BadRequest("You have reached week 40. No further updates available.");

                int week = weeks + 1;
                var message = UpdateServicePartner.PartnerWeeklyMessage(week);

                if (message == null)
                    return NotFound($"No partner update found for week {week}.");

                return Ok(new { week = week, message });
            }
            catch (Exception ex)
            {
                return StatusCode(500, new { error = ex.Message, stackTrace = ex.StackTrace });
            }
        }

        [HttpGet("get_partner_weekly_update_previous")]
        public async Task<IActionResult> GetPreviousPartnerMessageAsync(int weeks)
        {
            try
            {
                if (weeks <= 1)
                    return BadRequest("You are at week 1. No previous updates available.");

                int week = weeks - 1;
                var message = UpdateServicePartner.PartnerWeeklyMessage(week);

                if (message == null)
                    return NotFound($"No partner update found for week {week}.");

                return Ok(new { week = week, message });
            }
            catch (Exception ex)
            {
                return StatusCode(500, new { error = ex.Message, stackTrace = ex.StackTrace });
            }
        }

        [HttpGet("get_weekly_update_baby")]
        public async Task<IActionResult> GetWeeklyOverviewBaby(string username)
        {
            try
            {
                var babies = await _firebase.Child("Babies").OnceAsync<Baby>();
                var babe = babies.First(b => b.Object.linkedUsers.Contains(username)).Object;

                int totalDays = (DateTime.Now.Date - babe.ConceptionDate.Date).Days;
                int weeks = totalDays / 7;

                var message = UpdateServiceBaby.WeeklyMessage(weeks);

                if (message == null)
                    return Ok(new { week = weeks, message = "No weekly message available yet." });

                return Ok(new { week = weeks, message });
            }
            catch (Exception ex)
            {
                return StatusCode(500, new { error = ex.Message, stackTrace = ex.StackTrace });
            }
        }

        [HttpGet("get_weekly_update_baby_next")]
        public async Task<IActionResult> GetWeeklyOverviewBabyNext(int weeks)
        {
            try
            {
                if (weeks >= 40)
                    return BadRequest("You have reached week 40. No further updates available.");

                int week = weeks + 1;
                var message = UpdateServiceBaby.WeeklyMessage(week);

                if (message == null)
                    return Ok(new { week = week, message = "No weekly message available yet." });

                return Ok(new { week = week, message });
            }
            catch (Exception ex)
            {
                return StatusCode(500, new { error = ex.Message, stackTrace = ex.StackTrace });
            }
        }

        [HttpGet("get_weekly_update_baby_previous")]
        public async Task<IActionResult> GetWeeklyOverviewBabyPrevious(int weeks)
        {
            try
            {
                if (weeks <= 1)
                    return BadRequest("You are at week 1. No previous updates available.");

                int week = weeks - 1;
                var message = UpdateServiceBaby.WeeklyMessage(week);

                if (message == null)
                    return Ok(new { week = week, message = "No weekly message available yet." });

                return Ok(new { week = week, message });
            }
            catch (Exception ex)
            {
                return StatusCode(500, new { error = ex.Message, stackTrace = ex.StackTrace });
            }
        }
        [HttpGet("get_daily_update")]
        public async Task<IActionResult> GetDailyUpdate(string username)
        {
            var service = new PregnancyUpdateService("Data/PregnancyUpdates.json");
            var babies = await _firebase
            .Child("Babies")
            .OnceAsync<Baby>();

            var babe = babies
                .First(b => b.Object.linkedUsers.Contains(username)).Object;

            int day = (DateTime.Now.Date - babe.ConceptionDate.Date).Days;

            string message = service.GetDailyUpdate(day);

            if (string.IsNullOrEmpty(message.ToString()))
                return Ok(new { week = day, message = "No weekly message available yet." });

            return Ok(new { week = day, message = new { day, message } });
        }

        // GET method for getting the weeks pregnant for mom
        [HttpGet("get_weeks_pregnant")]
        public async Task<IActionResult> GetWeeksPregnant(string username)
        {
            var babies = await _firebase
            .Child("Babies")
            .OnceAsync<Baby>();

            var babe = babies
                .First(b => b.Object.linkedUsers.Contains(username)).Object;

            // Work out gestational weeks so far
            int totalDays = (DateTime.Now.Date - babe.ConceptionDate.Date).Days;
            int weeks = totalDays / 7;
            

            if (weeks < 0)
                return Ok(new { week = weeks, message = $"Not Pregnant" });

            return Ok(new { week = weeks });
        }
    }
}
