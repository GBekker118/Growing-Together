using System;
using System.Collections.Generic;
using System.IO;
using System.Linq;
using System.Text.Json;
using GrowingTogetherAPI.Models;

namespace GrowingTogetherAPI.Services
{
    public static class UpdateServicePartner
    {
        private static readonly Lazy<List<PartnerUpdate>> _updatesLazy = new Lazy<List<PartnerUpdate>>(LoadUpdates);
        private static List<PartnerUpdate> Updates => _updatesLazy.Value;

        private static List<PartnerUpdate> LoadUpdates()
        {
            try
            {
                var filePath = Path.Combine(AppContext.BaseDirectory, "Data", "partner_updates.json");
                if (!File.Exists(filePath))
                {
                    filePath = Path.Combine(Directory.GetCurrentDirectory(), "Data", "partner_updates.json");
                }

                var json = File.ReadAllText(filePath);
                var opts = new JsonSerializerOptions { PropertyNameCaseInsensitive = true };
                var list = JsonSerializer.Deserialize<List<PartnerUpdate>>(json, opts);
                return list ?? new List<PartnerUpdate>();
            }
            catch
            {
                return new List<PartnerUpdate>();
            }
        }

        private static PartnerUpdate GetByWeek(int week)
        {
            return Updates.FirstOrDefault(u => u.Week == week);
        }

        public static PartnerUpdate PartnerWeeklyMessage(int weeks)
        {
            if (weeks < 1) weeks = 1;
            if (weeks > 40) weeks = 40;
            return GetByWeek(weeks);
        }
    }
}
