package vcmsa.projects.memegen

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import vcmsa.projects.memegen.databinding.ActivityMainBinding
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // Retrofit API interface for Giphy
    interface GiphyApi {
        @GET("v1/gifs/random")
        fun getRandomGif(
            @Query("api_key") apiKey: String,
            @Query("tag") tag: String = "meme",
            @Query("rating") rating: String = "pg"
        ): Call<GiphyResponse>
    }

    // Giphy response model
    data class GiphyResponse(val data: GifData)
    data class GifData(val images: GifImages)
    data class GifImages(val original: GifOriginal)
    data class GifOriginal(val url: String)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Apply window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.giphy.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val giphyApi = retrofit.create(GiphyApi::class.java)

        // Load meme when button is clicked
        binding.buttonLoadMeme.setOnClickListener {
            giphyApi.getRandomGif("ksRAYbNIptGSDAiJ6N0jlUZA66TTTQd4").enqueue(object : Callback<GiphyResponse> {
                override fun onResponse(call: Call<GiphyResponse>, response: Response<GiphyResponse>) {
                    if (response.isSuccessful) {
                        val gifUrl = response.body()?.data?.images?.original?.url
                        Glide.with(this@MainActivity)
                            .asGif()
                            .load(gifUrl)
                            .into(binding.imageViewMeme)
                    } else {
                        Toast.makeText(this@MainActivity, "Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<GiphyResponse>, t: Throwable) {
                    Toast.makeText(this@MainActivity, "Failed: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }
}
