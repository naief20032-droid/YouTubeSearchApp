package com.example.youtubesearchapp;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText etSearch;
    private Button btnSearch;
    private ProgressBar progressBar;
    private RecyclerView recyclerView;
    private VideoAdapter adapter;
    private List<VideoItem> videoList;
    private final String API_KEY = "AIzaSyAEk7F_bbhTFUWxwJXDn5fzxviwCJYk7EY";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        progressBar = findViewById(R.id.progressBar);
        recyclerView = findViewById(R.id.recyclerView);

        videoList = new ArrayList<>();
        adapter = new VideoAdapter(this, videoList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        btnSearch.setOnClickListener(v -> performSearch());

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch();
                return true;
            }
            return false;
        });
    }

    private void performSearch() {
        String query = etSearch.getText().toString().trim();
        if (query.isEmpty()) {
            Toast.makeText(this, "الرجاء إدخال كلمة للبحث", Toast.LENGTH_SHORT).show();
            return;
        }

        if (API_KEY.isEmpty()) {
            Toast.makeText(this, "مفتاح API غير موجود", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        videoList.clear();
        adapter.notifyDataSetChanged();

        String encodedQuery = Uri.encode(query);
        String url = "https://googleapis.com"
                + encodedQuery + "&maxResults=15&key=" + API_KEY;

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    try {
                        JSONArray items = response.getJSONArray("items");
                        if (items.length() == 0) {
                            Toast.makeText(this, "لا توجد نتائج مطابقة", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        for (int i = 0; i < items.length(); i++) {
                            JSONObject snippet = items.getJSONObject(i).getJSONObject("snippet");
                            String title = snippet.getString("title");
                            String description = snippet.getString("description");
                            String publishTime = snippet.getString("publishedAt");
                            String channelTitle = snippet.getString("channelTitle");
                            String thumbnail = snippet.getJSONObject("thumbnails")
                                    .getJSONObject("medium").getString("url");

                            videoList.add(new VideoItem(title, description, publishTime, channelTitle, thumbnail));
                        }
                        adapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        Toast.makeText(this, "خطأ في قراءة البيانات", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    if (error.networkResponse != null && (error.networkResponse.statusCode == 400 || error.networkResponse.statusCode == 403)) {
                        Toast.makeText(this, "مفتاح API غير صالح أو انتهت صلاحيته", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "فشل الاتصال بالشبكة، تأكد من الإنترنت", Toast.LENGTH_LONG).show();
                    }
                });

        queue.add(request);
    }
}
