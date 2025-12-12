namespace GrowingTogetherAPI.Services;

using System;
using System.Collections.Generic;
using System.IO;
using System.Text.Json;

public class PregnancyUpdateService
{
    private readonly Dictionary<int, string> _updates;

    public PregnancyUpdateService(string jsonFilePath)
    {
        if (!File.Exists(jsonFilePath))
            throw new FileNotFoundException("Pregnancy updates file not found.", jsonFilePath);

        string jsonContent = File.ReadAllText(jsonFilePath);
        _updates = JsonSerializer.Deserialize<Dictionary<int, string>>(jsonContent)
                   ?? throw new Exception("Failed to load pregnancy updates.");
    }
    // Gets the daily pregnancy update message for the given day (1–280).
    public string GetDailyUpdate(int dayPregnant)
    {
        if (dayPregnant < 1 || dayPregnant > 280)
            return "Invalid day. Please enter a number between 1 and 280.";

        return _updates.ContainsKey(dayPregnant)
            ? _updates[dayPregnant]
            : "No update found for this day.";
    }
}

