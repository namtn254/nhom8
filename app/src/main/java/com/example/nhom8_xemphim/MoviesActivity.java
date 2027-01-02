
package com.example.nhom8_xemphim;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.content.res.Resources;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class MoviesActivity extends AppCompatActivity {

    private TextView textView_top;
    private GridLayout show_layout;
    private ProgressBar progressBar;
    private ImageButton btn_back;
    private DatabaseReference mDatabase;

    private String category;
    private String query;
    private String folder;

    private int pendingMovies = 0;
    private final Set<String> displayedMovies = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movies);

        textView_top = findViewById(R.id.textView_top);
        show_layout = findViewById(R.id.show_layout);
        progressBar = findViewById(R.id.progressBar);
        btn_back = findViewById(R.id.btn_back);

        mDatabase = FirebaseDatabase
                .getInstance("https://phimnew-default-rtdb.firebaseio.com")
                .getReference();

        btnBackOnClick();
        get();
    }

    private void get() {
        String selected = getIntent().getStringExtra("id");

        if (selected == null || selected.trim().isEmpty()) {
            selected = "Phim đề cử";
        }

        textView_top.setText(selected);

        switch (selected) {
            case "Phim đề cử":
                query = "";
                folder = "name";
                loadMovies();
                break;

            case "Phim hành động":
                query = "Hành động";
                folder = "category";
                loadMovies();
                break;

            case "Phim mới":
                query = new SimpleDateFormat("yyyy", Locale.getDefault())
                        .format(new Date());
                folder = "year";
                loadMovies();
                break;

            case "Phim Ai":
                query = "Ai";
                folder = "category";
                loadMovies();
                break;

            case "Phim hoạt hình":
                query = "Hoạt hình";
                folder = "category";
                loadMovies();
                break;

            case "Phim hài hước":
                query = "Hài hước";
                folder = "category";
                loadMovies();
                break;

            case "Phim Châu Á":
                query = "asia";
                folder = "region";
                loadMovies();
                break;

            case "Phim Châu Âu":
                query = "europe";
                folder = "region";
                loadMovies();
                break;

            case "Phim Châu Mỹ":
                query = "americas";
                folder = "region";
                loadMovies();
                break;

            case "Danh sách phim yêu thích":
                loadUserMovies("favourite");
                break;

            case "Danh sách phim đã bình luận":
                loadUserMovies("comments");
                break;

            case "Danh sách phim đã đánh giá":
                loadUserMovies("stars/nameMovies");
                break;

            default:
                showEmptyMessage("Danh mục phim không hợp lệ!");
                break;
        }
    }

    // Tải toàn bộ danh sách phim một lần
    private void loadMovies() {
        showLoading(true);

        mDatabase.child("Movies")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (isFinishing() || isDestroyed()) return;

                        if (!snapshot.exists()) {
                            showEmptyMessage("Chưa có dữ liệu phim!");
                            return;
                        }

                        ArrayList<DataSnapshot> results = new ArrayList<>();

                        for (DataSnapshot movie : snapshot.getChildren()) {
                            String name = movie.child("name").getValue(String.class);

                            if (name == null || name.trim().isEmpty()) {
                                continue;
                            }

                            Object valueObject;

                            if ("region".equals(folder)) {
                                valueObject = movie.child("nation").getValue();
                            } else {
                                valueObject = movie.child(folder).getValue();
                            }

                            if (valueObject == null) continue;

                            String value = String.valueOf(valueObject);

                            boolean matches;

                            if ("region".equals(folder)) {
                                matches = nationBelongsToRegion(value, query);
                            } else if ("name".equals(folder) && query.isEmpty()) {
                                matches = true;
                            } else {
                                matches = value.toLowerCase(Locale.ROOT)
                                        .contains(query.toLowerCase(Locale.ROOT));
                            }

                            if (matches) {
                                results.add(movie);
                            }
                        }

                        displayMovies(results);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        showEmptyMessage("Không thể tải danh sách phim: "
                                + error.getMessage());
                    }
                });
    }

    // Tải danh sách phim của người dùng
    private void loadUserMovies(String path) {
        showLoading(true);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        String userID = getIntent().getStringExtra("userID");

        if (userID == null || userID.trim().isEmpty()) {
            if (currentUser != null) {
                userID = currentUser.getUid();
            }
        }

        if (userID == null || userID.trim().isEmpty()) {
            showEmptyMessage("Vui lòng đăng nhập để xem danh sách này!");
            return;
        }

        mDatabase.child("Users")
                .child(userID)
                .child(path)
                .get()
                .addOnCompleteListener(task -> {
                    if (isFinishing() || isDestroyed()) return;

                    if (!task.isSuccessful() || task.getResult() == null) {
                        showEmptyMessage("Không thể tải danh sách cá nhân!");
                        return;
                    }

                    Object value = task.getResult().getValue();

                    if (value == null) {
                        showEmptyMessage("Danh sách này hiện đang trống!");
                        return;
                    }

                    String savedNames = String.valueOf(value);

                    Set<String> names = new HashSet<>();

                    for (String item : savedNames.split(",")) {
                        String name = item.trim();

                        if (!name.isEmpty() && !"null".equalsIgnoreCase(name)) {
                            names.add(name);
                        }
                    }

                    if (names.isEmpty()) {
                        showEmptyMessage("Danh sách này hiện đang trống!");
                        return;
                    }

                    loadMoviesByNames(names);
                });
    }

    // Chỉ truy vấn Movies một lần rồi tìm các phim theo tên đã lưu
    private void loadMoviesByNames(Set<String> names) {
        mDatabase.child("Movies")
                .get()
                .addOnCompleteListener(task -> {
                    if (isFinishing() || isDestroyed()) return;

                    if (!task.isSuccessful() || task.getResult() == null) {
                        showEmptyMessage("Không thể tải dữ liệu phim!");
                        return;
                    }

                    ArrayList<DataSnapshot> results = new ArrayList<>();

                    for (DataSnapshot movie : task.getResult().getChildren()) {
                        String name = movie.child("name").getValue(String.class);

                        if (name != null && names.contains(name.trim())) {
                            results.add(movie);
                        }
                    }

                    displayMovies(results);
                });
    }

    // Hiển thị các phim tìm được
    private void displayMovies(ArrayList<DataSnapshot> movies) {
        show_layout.removeAllViews();
        displayedMovies.clear();

        if (movies.isEmpty()) {
            showEmptyMessage("Không tìm thấy kết quả!");
            return;
        }

        pendingMovies = movies.size();
        showLoading(true);

        for (DataSnapshot movie : movies) {
            String movieKey = movie.getKey();

            if (movieKey == null || !displayedMovies.add(movieKey)) {
                pendingMovies--;
                continue;
            }

            String movieName = movie.child("name").getValue(String.class);

            if (movieName == null) {
                pendingMovies--;
                continue;
            }

            String poster = PosterUtils.getPosterFromSnapshot(
                    movie,
                    "poster3x4",
                    "poster",
                    "image",
                    "poster_url",
                    "image_url",
                    "thumbnail"
            );

            createMovieItem(movieKey, movieName, poster);

            if (!PosterUtils.isValidPoster(poster)) {
                PosterUtils.fetchAndSyncPoster(
                        mDatabase,
                        movieKey,
                        movieName,
                        (poster34, poster43) -> {
                            if (!isFinishing() && !isDestroyed()) {
                                // PosterUtils đã đồng bộ đường dẫn mới.
                                // Không tạo thêm một mục phim khác.
                            }
                        }
                );
            }

            pendingMovies--;
        }

        showLoading(false);
    }

    // Tạo một thẻ phim
    private void createMovieItem(String movieKey, String movieName, String posterLink) {
        LinearLayout parent = new LinearLayout(this);

        LinearLayout.LayoutParams parentParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        parentParams.setMargins(dpToPx(8), dpToPx(10),
                dpToPx(8), dpToPx(8));

        parent.setLayoutParams(parentParams);
        parent.setOrientation(LinearLayout.VERTICAL);

        CardView cardView = new CardView(this);
        cardView.setLayoutParams(
                new LinearLayout.LayoutParams(dpToPx(155), dpToPx(215))
        );
        cardView.setRadius(dpToPx(14));
        cardView.setCardElevation(dpToPx(4));
        cardView.setCardBackgroundColor(
                ContextCompat.getColor(this, R.color.white)
        );

        ImageView imageView = new ImageView(this);
        imageView.setLayoutParams(
                new CardView.LayoutParams(
                        CardView.LayoutParams.MATCH_PARENT,
                        CardView.LayoutParams.MATCH_PARENT
                )
        );
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

        PosterUtils.loadPoster(
                this,
                imageView,
                posterLink,
                R.drawable.null_image34
        );

        TextView title = new TextView(this);

        LinearLayout.LayoutParams titleParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dpToPx(48)
                );

        titleParams.setMargins(0, dpToPx(8), 0, 0);

        title.setLayoutParams(titleParams);
        title.setText(movieName);
        title.setTextSize(15);
        title.setTextColor(ContextCompat.getColor(this, R.color.white));
        title.setGravity(Gravity.CENTER);
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);

        parent.addView(cardView);
        cardView.addView(imageView);
        parent.addView(title);

        parent.setOnClickListener(view -> {
            Intent intent = new Intent(
                    MoviesActivity.this,
                    MoviesInformationActivity.class
            );

            // Truyền khóa Firebase, không truyền tên phim
            intent.putExtra("id", movieKey);

            startActivity(intent);
        });

        show_layout.addView(parent);
    }

    private void showEmptyMessage(String message) {
        showLoading(false);
        show_layout.removeAllViews();

        TextView textView = new TextView(this);

        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = GridLayout.LayoutParams.MATCH_PARENT;
        params.height = GridLayout.LayoutParams.WRAP_CONTENT;
        params.setMargins(dpToPx(12), dpToPx(20),
                dpToPx(12), dpToPx(20));

        textView.setLayoutParams(params);
        textView.setText(message);
        textView.setTextSize(16);
        textView.setGravity(Gravity.CENTER);
        textView.setTextColor(
                ContextCompat.getColor(this, R.color.white)
        );

        show_layout.addView(textView);
    }

    private void showLoading(boolean loading) {
        if (progressBar != null) {
            progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        }
    }

    private void btnBackOnClick() {
        btn_back.setOnClickListener(view -> getOnBackPressedDispatcher().onBackPressed());
    }

    private boolean nationBelongsToRegion(String nation, String region) {
        String[] countryNames = nation.split("[,;/|]");

        for (String countryName : countryNames) {
            String country = normalize(countryName);

            if ("asia".equals(region) && isOneOf(country,
                    "chau a", "asia", "viet nam", "vietnam",
                    "thai lan", "thailand", "han quoc", "south korea",
                    "korea", "hong kong", "hongkong", "nhat ban", "japan",
                    "trung quoc", "china", "dai loan", "taiwan", "an do",
                    "india", "singapore", "malaysia", "indonesia",
                    "philippines", "laos", "cambodia", "myanmar",
                    "nepal", "pakistan", "bangladesh", "sri lanka",
                    "iran", "iraq", "saudi arabia", "uae",
                    "afghanistan", "mongolia", "brunei")) {
                return true;
            }

            if ("europe".equals(region) && isOneOf(country,
                    "chau au", "europe", "au", "anh", "united kingdom",
                    "uk", "phap", "france", "duc", "germany", "y",
                    "italy", "tay ban nha", "spain", "bo dao nha",
                    "portugal", "ha lan", "netherlands", "bi", "belgium",
                    "thuy si", "switzerland", "ba lan", "poland", "nga",
                    "russia", "ukraine", "thuy dien", "sweden", "na uy",
                    "norway", "dan mach", "denmark", "hy lap", "greece",
                    "ireland", "austria", "czech republic", "romania",
                    "hungary", "finland", "scotland")) {
                return true;
            }

            if ("americas".equals(region) && isOneOf(country,
                    "chau my", "americas", "my", "hoa ky", "usa",
                    "united states", "canada", "mexico", "brazil",
                    "argentina", "chile", "colombia", "peru", "cuba",
                    "venezuela", "ecuador", "bolivia", "paraguay",
                    "uruguay", "panama", "dominican republic", "jamaica",
                    "haiti", "guatemala", "costa rica", "puerto rico")) {
                return true;
            }
        }

        return false;
    }

    private String normalize(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    private boolean isOneOf(String value, String... options) {
        for (String option : options) {
            if (value.equals(option)) {
                return true;
            }
        }
        return false;
    }

    public static int dpToPx(int dp) {
        return (int) (dp * Resources.getSystem()
                .getDisplayMetrics().density);
    }
}
