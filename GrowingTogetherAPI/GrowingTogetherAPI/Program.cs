using Firebase.Database;

namespace GrowingTogetherAPI
{
    public class Program
    {
        public static void Main(string[] args)
        {
            var builder = WebApplication.CreateBuilder(args);

            // Add services to the container.


            builder.Services.AddControllers();
            // Learn more about configuring Swagger/OpenAPI at https://aka.ms/aspnetcore/swashbuckle
            builder.Services.AddEndpointsApiExplorer();
            builder.Services.AddSwaggerGen();

            // Load Firebase configuration from appsettings.json
            var firebaseConfig = builder.Configuration.GetSection("Firebase");
            // Firebase Realtime Database ConnectionString
            string databaseUrl = firebaseConfig["DatabaseUrl"];
            // Firebase Realtime Database DataSecret (Auth Token)
            string databaseSecret = firebaseConfig["DatabaseSecret"];

            // Register FirebaseClient for dependency injection
            builder.Services.AddSingleton(new FirebaseClient(
                databaseUrl,
                new FirebaseOptions
                {
                    AuthTokenAsyncFactory = () => Task.FromResult(databaseSecret)
                }));


            var app = builder.Build();

            // Configure the HTTP request pipeline.
            if (app.Environment.IsDevelopment())
            {
                app.UseSwagger();
                app.UseSwaggerUI();
            }

            app.UseHttpsRedirection();

            app.UseAuthorization();

            app.MapControllers();

            app.Run();
        }
    }
}

