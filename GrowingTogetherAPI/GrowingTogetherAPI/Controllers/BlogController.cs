using Firebase.Database;
using Firebase.Database.Query;
using GrowingTogetherAPI.Models;
using Microsoft.AspNetCore.Mvc;
using System.Reflection.Metadata;

namespace GrowingTogetherAPI.Controllers
{
    [ApiController]
    [Route("[controller]")]
    public class BlogController : Controller
    {
        // FirebaseClient to connect to the firebase realtime database
        private readonly FirebaseClient _firebase;

        public BlogController(FirebaseClient firebase)
        {
            _firebase = firebase;
        }

        // ---------------------------------------------------------- Blog Methods ----------------------------------------------------------

        // Post method to add a blog
        [HttpPost("add_blog")]
        public async Task<IActionResult> AddBlog([FromForm] Blog blog, IFormFile imageFile)
        {
            if (blog == null)
                return BadRequest("Blog cannot be null.");

            if (imageFile == null || imageFile.Length == 0)
                return BadRequest("Image file is required.");

            try
            {
                // Fetch all users
                var users = await _firebase.Child("Users").OnceAsync<Users>();
                var user = users.FirstOrDefault(u => u.Object.username == blog.username);

                if (user == null)
                    return NotFound($"User '{blog.username}' does not exist.");

                // Get the user's username
                var userId = user.Object.username;

                // Fetch existing blogs for this user
                var existingBlogs = await _firebase
                    .Child("Blogs")
                    .Child(userId)
                    .OnceAsync<Blog>();

                // Determine next blog id number (+1)
                int nextEntry = existingBlogs.Count + 1;
                blog.blogID = $"{blog.username}_{nextEntry:000}";

                // Set the user's username on the blog
                blog.username = userId;

                // Set date to when blog is posted
                blog.datePublished = DateTime.UtcNow;

                // Upload image to Firebase Storage
                var storage = new Firebase.Storage.FirebaseStorage("growingtogether-ae7e2.firebasestorage.app");
                var storagePath = $"blog_images/{blog.blogID}_{imageFile.FileName}";

                using (var stream = imageFile.OpenReadStream())
                {
                    var url = await storage
                        .Child(storagePath)
                        .PutAsync(stream);

                    // Set the download URL on the blog object
                    blog.blogImage = url;
                }

                // Save the blog
                await _firebase
                    .Child("Blogs")
                    .Child(userId)
                    .Child(blog.blogID)
                    .PutAsync(blog);

                return Ok($"Blog {blog.blogID} was added successfully for {blog.username}.");
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error saving blog: {ex.Message}");
            }
        }

        // Get method to retrieve all user's blogs
        [HttpGet("get_users_blogs")]
        public async Task<IActionResult> GetUsersBlogs(string username)
        {
            if (string.IsNullOrEmpty(username))
                return BadRequest("Username cannot be null.");

            try
            {
                // Get all blogs for this user
                var userBlogs = await _firebase
                    .Child("Blogs")
                    .Child(username)
                    .OnceAsync<Blog>();

                if (userBlogs == null || !userBlogs.Any())
                    return NotFound($"No blogs found for user '{username}'.");

                // Convert to a list of blog objects
                var blogs = userBlogs.Select(b => b.Object).ToList();

                // Sort blogs by date published
                var sortedBlogs = blogs
                    .OrderByDescending(b => b.datePublished)
                    .ToList();

                return Ok(sortedBlogs);
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error fetching blogs: {ex.Message}");
            }
        }

        // Get method to retrieve all blogs
        [HttpGet("get_all_blogs")]
        public async Task<IActionResult> GetAllBlogs()
        {
            try
            {
                // Get all blogs
                var allUsersBlogs = await _firebase
                    .Child("Blogs")
                    .OnceAsync<Dictionary<string, Blog>>();

                if (allUsersBlogs == null || !allUsersBlogs.Any())
                    return NotFound("No blogs found.");

                // Transfer all blogs into a single list
                var blogs = new List<Blog>();
                foreach (var userBlogs in allUsersBlogs)
                {
                    foreach (var blog in userBlogs.Object.Values)
                    {
                        blogs.Add(blog);
                    }
                }

                // Sort blogs by date published
                var sortedBlogs = blogs
                    .OrderByDescending(b => b.datePublished)
                    .ToList();


                return Ok(sortedBlogs);
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error fetching blogs: {ex.Message}");
            }
        }

        // Get method to View a blog
        [HttpGet("view_blog")]
        public async Task<IActionResult> ViewBlogInfo(string blogID)
        {
            if (string.IsNullOrEmpty(blogID))
                return BadRequest("BlogID cannot be null.");

            string username = blogID.Split('_')[0];

            try
            {
                // Get blog info
                var blog = await _firebase
                    .Child("Blogs")
                    .Child(username)
                    .Child(blogID)
                    .OnceSingleAsync<Blog>();

                if (blog == null)
                    return NotFound($"Blog '{blogID}' not found for user '{username}'.");

                // Get comments for this blog
                var comments = await _firebase
                    .Child("Comments")
                    .Child(username)
                    .Child(blogID)
                    .OnceAsync<Comment>() ?? new List<FirebaseObject<Comment>>();

                var commentList = comments
                    .Select(c => c.Object)
                    .OrderBy(c => c.datePosted)
                    .ToList();

                return Ok(new { Blog = blog, Comments = commentList });
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error fetching blog with comments: {ex.Message}");
            }
        }

        // ---------------------------------------------------------- Blog Likes Methods ----------------------------------------------------------

        // Post method to increase likes on a blog
        [HttpPost("increment_likes")]
        public async Task<IActionResult> IncrementLikes(string blogID)
        {
            if (string.IsNullOrEmpty(blogID))
                return BadRequest("blogID cannot be null.");

            // Get username from blogID
            string[] parts = blogID.Split('_');
            string username = parts[0];

            try
            {
                // Navigate to the specific blog 
                var blogNode = await _firebase
                    .Child("Blogs")
                    .Child(username)
                    .Child(blogID)
                    .OnceSingleAsync<Blog>();

                if (blogNode == null)
                    return NotFound($"Blog '{blogID}' not found for user '{username}'.");

                // Increment the number of Likes by 1
                blogNode.likes += 1; 

                // Save updated blog back to Firebase
                await _firebase
                    .Child("Blogs")
                    .Child(username)
                    .Child(blogID)
                    .PutAsync(blogNode);

                return Ok($"{username}'s blog now has {blogNode.likes} likes.");
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error updating likes: {ex.Message}");
            }
        }

        // ---------------------------------------------------------- Blog Comments Methods ----------------------------------------------------------

        // Post method to add a comment
        [HttpPost("add_comment")]
        public async Task<IActionResult> AddComment(AddComment addComment)
        {
            if (addComment == null || string.IsNullOrWhiteSpace(addComment.comment.message))
                return BadRequest("Comment cannot be null or empty.");

            if (string.IsNullOrWhiteSpace(addComment.username))
                return BadRequest("Username cannot be null or empty.");

            try
            {
                string username = addComment.username;
                string blogID = addComment.blogID;
                Comment addingComment = addComment.comment;

                // Check if user exists
                var user = await _firebase
                    .Child("Users")
                    .Child(username)
                    .OnceSingleAsync<object>();

                if (user == null)
                    return NotFound($"User '{username}' does not exist in the system.");


                // Get blog owner's username
                string blogUser = blogID.Split('_')[0];

                // Fetch the blog by its ID
                var blog = await _firebase
                    .Child("Blogs")
                    .Child(blogUser)
                    .Child(blogID)
                    .OnceSingleAsync<Blog>();

                if (blog == null)
                    return NotFound($"Blog '{blogID}' does not exist for user '{blogUser}'.");

                // Fetch existing comments for this blog
                var existingComments = await _firebase
                    .Child("Comments")
                    .Child(blogUser)
                    .Child(blogID)
                    .OnceAsync<Comment>() ?? new List<FirebaseObject<Comment>>();

                // Determine next comment id number (+1)
                int nextEntry = existingComments.Count + 1;
                var commentId = $"{blogID}-Comment{nextEntry:000}";

                addingComment.commentID = commentId;
                addingComment.blogID = blogID;
                addingComment.author = username;
                addingComment.datePosted = DateTime.UtcNow;

                // Save the comment
                await _firebase
                    .Child("Comments")
                    .Child(blogUser)
                    .Child(blogID)
                    .Child(commentId)
                    .PutAsync(addingComment);

                // Re-fetch all comments for that blog
                var updatedComments = await _firebase
                    .Child("Comments")
                    .Child(blogUser)
                    .Child(blogID)
                    .OnceAsync<Comment>() ?? new List<FirebaseObject<Comment>>();

                // Update number of comments in the blog
                blog.comments = updatedComments.Count;
                await _firebase
                    .Child("Blogs")
                    .Child(blogUser)
                    .Child(blogID)
                    .PutAsync(blog);

                return Ok($"Comment '{commentId}' added to blog '{blogID}'.");
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error saving comment: {ex.Message}");
            }
        }

        // Get method to retrieve all comments of a blog
        [HttpGet("get_blog_comments")]
        public async Task<IActionResult> GetBlogComments(string blogID)
        {
            if (string.IsNullOrEmpty(blogID))
                return BadRequest("blogID cannot be null.");

            try
            {
                // Get blog owner's username from blogID
                string blogUser = blogID.Split('_')[0];

                // Get all comments for this user
                var userComments = await _firebase
                    .Child("Comments")
                    .Child(blogUser)
                    .Child(blogID)
                    .OnceAsync<Comment>(); 

                if (userComments == null || !userComments.Any())
                    return NotFound($"No comments found for user '{blogUser}'.");

                // Filter comments by blogID
                var blogComments = userComments
                    .Select(c => c.Object)
                    .Where(c => c.blogID == blogID)
                    .OrderBy(c => c.datePosted)
                    .ToList();

                return Ok(blogComments);
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error fetching comments: {ex.Message}");
            }
        }

        // ---------------------------------------------------------- Blog Search Methods ----------------------------------------------------------

        // Get method to search for blogs based off thier title
        [HttpGet("blog_search")]
        public async Task<IActionResult> BlogSearch(string search)
        {
            try
            { 
                // Get all blogs
                var allUsersBlogs = await _firebase
                    .Child("Blogs")
                    .OnceAsync<Dictionary<string, Blog>>();

                if (allUsersBlogs == null || !allUsersBlogs.Any())
                    return NotFound("No blogs found.");

                // Transfer all blogs into a single list
                var blogs = new List<Blog>();
                foreach (var userBlogs in allUsersBlogs)
                {
                    foreach (var blog in userBlogs.Object.Values)
                    {
                        // Check if search word(s) matches any blog titles
                        if (blog.blogTitle.ToLower().Contains(search.ToLower()))
                        {
                            blogs.Add(blog);
                        }
                    }
                }

                // Sort blogs by date published
                var sortedBlogs = blogs
                    .OrderByDescending(b => b.datePublished)
                    .ToList();


                return Ok(sortedBlogs);
            }
            catch (Exception ex)
            {
                return StatusCode(500, $"Error fetching blogs: {ex.Message}");
            }
        }
    }
}

