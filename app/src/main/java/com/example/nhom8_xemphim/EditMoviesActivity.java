package com.example.nhom8_xemphim;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class EditMoviesActivity extends AppCompatActivity {
    private DatabaseReference usersDatabase;
    private DatabaseReference moviesDatabase;
    private FirebaseUser user;
    private ProgressBar progressBar;
    private TextView emptyMessage;
    private final ArrayList<String> movieKeys = new ArrayList<>();
    private final ArrayList<String> movieTitles = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private boolean isAdminVerified = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_movies);

        ListView movieList = findViewById(R.id.list_movies);
        findViewById(R.id.btn_back_edit_movies).setOnClickListener(view -> finish());
        progressBar = findViewById(R.id.progress_movies);
        emptyMessage = findViewById(R.id.empty_movies);
        adapter = new ArrayAdapter<>(this, R.layout.item_edit_movie, R.id.text_movie_name, movieTitles);
        movieList.setAdapter(adapter);
        movieList.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(EditMoviesActivity.this, AddMoviesActivity.class);
            intent.putExtra("edit_movie_key", movieKeys.get(position));
            startActivity(intent);
        });

        usersDatabase = FirebaseDatabase.getInstance("https://phimnew-default-rtdb.firebaseio.com")
                .getReference("Users");
        moviesDatabase = FirebaseDatabase.getInstance("https://phimnew-default-rtdb.firebaseio.com")
                .getReference("Movies");
        user = FirebaseAuth.getInstance().getCurrentUser();
        checkAdmin();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isAdminVerified) {
            loadMovies();
        }
    }

    private void checkAdmin() {
        if (user == null) {
            Toast.makeText(this, "Vui lòng đăng nhập bằng tài khoản admin.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        usersDatabase.child(user.getUid()).get().addOnCompleteListener(task -> {
            if (isFinishing()) {
                return;
            }
            Object adminValue = task.isSuccessful() && task.getResult().exists()
                    ? task.getResult().child("Admin").getValue() : null;
            isAdminVerified = adminValue instanceof Number
                    && ((Number) adminValue).intValue() == 1;
            if (isAdminVerified) {
                loadMovies();
            } else {
                Toast.makeText(this, "Chỉ admin mới được chỉnh sửa phim.", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void loadMovies() {
        progressBar.setVisibility(View.VISIBLE);
        emptyMessage.setVisibility(View.GONE);
        moviesDatabase.get().addOnCompleteListener(task -> {
            progressBar.setVisibility(View.GONE);
            if (!task.isSuccessful()) {
                Toast.makeText(this, "Không tải được danh sách phim.", Toast.LENGTH_SHORT).show();
                return;
            }

            movieKeys.clear();
            movieTitles.clear();
            for (DataSnapshot movie : task.getResult().getChildren()) {
                String key = movie.getKey();
                if (key == null) {
                    continue;
                }
                String title = movie.child("name").getValue(String.class);
                movieKeys.add(key);
                movieTitles.add(title == null || title.trim().isEmpty() ? key : title);
            }
            adapter.notifyDataSetChanged();
            emptyMessage.setVisibility(movieTitles.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}