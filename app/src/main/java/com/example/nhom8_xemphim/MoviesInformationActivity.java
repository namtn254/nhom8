
package com.example.nhom8_xemphim;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import android.app.ProgressDialog;
import android.content.Intent;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.example.nhom8_xemphim.Fragment.CommentsFragment;
import com.example.nhom8_xemphim.Fragment.RateStarFragment;
import com.example.nhom8_xemphim.Fragment.RecommendFragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.Locale;

public class MoviesInformationActivity extends AppCompatActivity {

    private ProgressDialog progressDialog;
    private DatabaseReference mDatabase;

    private TextView textView_review,
            btn_show_more_review,
            textView_tab_1,
            textView_tab_2,
            textView_tab_3,
            textView_name_movies,
            textView_category_movies,
            textView_cast_movies,
            textView_year_movies,
            textView_nation_movies,
            textView_director_movies,
            textView_time_movies,
            textView_count_rates,
            textView_view_count_movies;

    private LinearLayout tab_1, tab_2, tab_3;

    private android.view.View line_4, line_5;

    private GridLayout gridlayout;

    private ImageView imageView_poser_3x4,
            imageView_poser_4x3,
            star_1,
            star_2,
            star_3,
            star_4,
            star_5,
            btn_favourite;

    private Button btn_play;
    private ImageButton btn_back;

    // Mã phim trong Firebase
    private String movieId;

    // Tên phim
    private String name;

    private String trailer;
    private String category;
    private String year;

    private String str1 = "";
    private String str2 = "";

    private boolean checkSH = false;
    private boolean isFavouriteUpdating = false;

    private FirebaseUser user;

    private int STAR = 0;
    private int OTAL_RATING = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movies_information);

        initUi();

        setValueMovies();
        btnWatchTrailerOnClick();
        btnShowHideReviewOnClick();
        btnBackOnClick();
        changeTab();
        btnFavouriteOnClick();
    }

    // =========================
    // KHỞI TẠO GIAO DIỆN
    // =========================

    private void initUi() {

        progressDialog = new ProgressDialog(this);

        mDatabase = FirebaseDatabase
                .getInstance("https://phimnew-default-rtdb.firebaseio.com")
                .getReference();

        user = FirebaseAuth.getInstance().getCurrentUser();

        textView_review = findViewById(R.id.textView_review);
        textView_name_movies = findViewById(R.id.textView_name_movies);
        textView_category_movies = findViewById(R.id.textView_category_movies);
        textView_cast_movies = findViewById(R.id.textView_cast_movies);
        textView_year_movies = findViewById(R.id.textView_year_movies);
        textView_nation_movies = findViewById(R.id.textView_nation_movies);
        textView_director_movies = findViewById(R.id.textView_director_movies);
        textView_time_movies = findViewById(R.id.textView_time_movies);
        textView_count_rates = findViewById(R.id.textView_count_rates);
        textView_view_count_movies = findViewById(R.id.textView_view_count_movies);

        textView_tab_1 = findViewById(R.id.textView_tab_1);
        textView_tab_2 = findViewById(R.id.textView_tab_2);
        textView_tab_3 = findViewById(R.id.textView_tab_3);

        gridlayout = findViewById(R.id.gridlayout);

        btn_favourite = findViewById(R.id.btn_favourite);
        btn_show_more_review = findViewById(R.id.btn_show_more_review);
        btn_play = findViewById(R.id.btn_play);
        btn_back = findViewById(R.id.btn_back);

        tab_1 = findViewById(R.id.tab_1);
        tab_2 = findViewById(R.id.tab_2);
        tab_3 = findViewById(R.id.tab_3);

        line_4 = findViewById(R.id.line_4);
        line_5 = findViewById(R.id.line_5);

        star_1 = findViewById(R.id.star_1);
        star_2 = findViewById(R.id.star_2);
        star_3 = findViewById(R.id.star_3);
        star_4 = findViewById(R.id.star_4);
        star_5 = findViewById(R.id.star_5);

        imageView_poser_3x4 = findViewById(R.id.imageView_poser_3x4);
        imageView_poser_4x3 = findViewById(R.id.imageView_poser_4x3);

        // Ảnh mặc định
        imageView_poser_3x4.setImageResource(R.drawable.null_image34);
        imageView_poser_4x3.setImageResource(R.drawable.null_image43);
    }

    // =========================
    // CHỨC NĂNG PHIM YÊU THÍCH
    // =========================

    private void btnFavouriteOnClick() {

        btn_favourite.setOnClickListener(view -> {

            if (user == null) {
                Toast.makeText(
                        this,
                        "Vui lòng đăng nhập để sử dụng danh sách yêu thích.",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            if (name == null || name.trim().isEmpty()) {
                Toast.makeText(
                        this,
                        "Chưa tải được thông tin phim.",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            if (isFavouriteUpdating) return;

            isFavouriteUpdating = true;
            btn_favourite.setEnabled(false);

            DatabaseReference favouriteRef = mDatabase
                    .child("Users")
                    .child(user.getUid())
                    .child("favourite");

            favouriteRef.runTransaction(new Transaction.Handler() {

                private boolean wasFavourite = false;

                @NonNull
                @Override
                public Transaction.Result doTransaction(
                        @NonNull MutableData currentData
                ) {

                    String favourite = currentData.getValue(String.class);

                    StringBuilder result = new StringBuilder();
                    boolean found = false;

                    if (favourite != null && !favourite.trim().isEmpty()) {

                        String[] movieNames = favourite.split(",");

                        for (String item : movieNames) {

                            String movieName = item.trim();

                            if (movieName.isEmpty()) continue;

                            if (movieName.equalsIgnoreCase(name.trim())) {
                                found = true;
                            } else {
                                result.append(movieName).append(",");
                            }
                        }
                    }

                    wasFavourite = found;

                    if (!found) {
                        result.append(name.trim()).append(",");
                    }

                    currentData.setValue(result.toString());

                    return Transaction.success(currentData);
                }

                @Override
                public void onComplete(
                        com.google.firebase.database.DatabaseError error,
                        boolean committed,
                        DataSnapshot snapshot
                ) {

                    isFavouriteUpdating = false;
                    btn_favourite.setEnabled(true);

                    if (error != null || !committed) {

                        Toast.makeText(
                                MoviesInformationActivity.this,
                                "Không thể cập nhật danh sách yêu thích.",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    if (wasFavourite) {

                        btn_favourite.setBackgroundResource(
                                R.drawable.ic_baseline_favorite_border_30
                        );

                        Toast.makeText(
                                MoviesInformationActivity.this,
                                "Đã xóa khỏi danh sách yêu thích.",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        btn_favourite.setBackgroundResource(
                                R.drawable.ic_round_favorite_30
                        );

                        Toast.makeText(
                                MoviesInformationActivity.this,
                                "Đã thêm vào danh sách yêu thích.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
            });
        });
    }

    // Kiểm tra trạng thái yêu thích
    private void getFavourite(String movieName) {

        if (user == null || movieName == null || movieName.trim().isEmpty()) {

            btn_favourite.setBackgroundResource(
                    R.drawable.ic_baseline_favorite_border_30
            );

            return;
        }

        mDatabase.child("Users")
                .child(user.getUid())
                .child("favourite")
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (isFinishing() || isDestroyed()) return;

                    String favourite = snapshot.getValue(String.class);
                    boolean isFavourite = false;

                    if (favourite != null) {

                        for (String item : favourite.split(",")) {

                            if (item.trim().equalsIgnoreCase(movieName.trim())) {
                                isFavourite = true;
                                break;
                            }
                        }
                    }

                    btn_favourite.setBackgroundResource(
                            isFavourite
                                    ? R.drawable.ic_round_favorite_30
                                    : R.drawable.ic_baseline_favorite_border_30
                    );
                })
                .addOnFailureListener(error -> {

                    if (isFinishing() || isDestroyed()) return;

                    btn_favourite.setBackgroundResource(
                            R.drawable.ic_baseline_favorite_border_30
                    );
                });
    }

    // =========================
    // TẢI POSTER
    // =========================

    private void setImagePoster() {

        if (name == null || name.trim().isEmpty()) {
            return;
        }

        // Hiển thị ảnh mặc định
        imageView_poser_3x4.setImageResource(R.drawable.null_image34);
        imageView_poser_4x3.setImageResource(R.drawable.null_image43);

        FirebaseStorage storage = FirebaseStorage.getInstance();

        StorageReference listRef = storage
                .getReference()
                .child("Images")
                .child(name);

        listRef.listAll()
                .addOnSuccessListener(listResult -> {

                    for (StorageReference file : listResult.getItems()) {

                        file.getDownloadUrl()
                                .addOnSuccessListener(uri -> {

                                    if (isFinishing() || isDestroyed()) {
                                        return;
                                    }

                                    String fileName = file.getName();
                                    String link = uri.toString();

                                    if (fileName.equals(name + "_3x4")) {

                                        str1 = link;

                                        Glide.with(MoviesInformationActivity.this)
                                                .load(str1)
                                                .into(imageView_poser_3x4);
                                    }

                                    if (fileName.equals(name + "_4x3")) {

                                        str2 = link;

                                        Glide.with(MoviesInformationActivity.this)
                                                .load(str2)
                                                .into(imageView_poser_4x3);
                                    }
                                });
                    }
                })
                .addOnFailureListener(error -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    Toast.makeText(
                            MoviesInformationActivity.this,
                            "Không thể tải poster phim.",
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }

    // =========================
    // TẢI THÔNG TIN PHIM
    // =========================

    private void setValueMovies() {

        progressDialog.setMessage("Đang tải thông tin phim...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        // Nhận mã phim từ MoviesActivity
        movieId = getIntent().getStringExtra("id");

        if (movieId == null || movieId.trim().isEmpty()) {

            progressDialog.dismiss();

            Toast.makeText(
                    this,
                    "Không tìm thấy mã phim.",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        mDatabase.child("Movies")
                .child(movieId)
                .get()
                .addOnCompleteListener(task -> {

                    if (isFinishing() || isDestroyed()) {

                        if (progressDialog.isShowing()) {
                            progressDialog.dismiss();
                        }

                        return;
                    }

                    if (!task.isSuccessful()) {

                        Toast.makeText(
                                MoviesInformationActivity.this,
                                "Không thể tải dữ liệu phim.",
                                Toast.LENGTH_SHORT
                        ).show();

                        progressDialog.dismiss();
                        return;
                    }

                    DataSnapshot dataSnapshot = task.getResult();

                    if (dataSnapshot == null || !dataSnapshot.exists()) {

                        Toast.makeText(
                                MoviesInformationActivity.this,
                                "Không tìm thấy phim.",
                                Toast.LENGTH_SHORT
                        ).show();

                        progressDialog.dismiss();
                        return;
                    }

                    // Đọc dữ liệu phim
                    name = getStringValue(dataSnapshot, "name");
                    trailer = getStringValue(dataSnapshot, "trailer");

                    String cast = getStringValue(dataSnapshot, "cast");
                    category = getStringValue(dataSnapshot, "category");
                    String content = getStringValue(dataSnapshot, "content");
                    String nation = getStringValue(dataSnapshot, "nation");
                    year = getStringValue(dataSnapshot, "year");
                    String director = getStringValue(dataSnapshot, "director");
                    String time = getStringValue(dataSnapshot, "time");
                    String viewcount = getStringValue(dataSnapshot, "viewcount");

                    STAR = getIntValue(
                            dataSnapshot.child("stars").child("star")
                    );

                    OTAL_RATING = getIntValue(
                            dataSnapshot.child("stars").child("total_rating")
                    );

                    // Đọc danh sách tập phim
                    String linkData = String.valueOf(
                            dataSnapshot.child("link").getValue()
                    );

                    if (!"null".equals(linkData)
                            && !linkData.trim().isEmpty()) {

                        String[] splits = linkData.split(", ");

                        for (int i = 0; i < splits.length; i++) {

                            String newLink = splits[i].replace(
                                    "Tap_" + (i + 1) + "=",
                                    ""
                            );

                            newLink = newLink.replace("{", "");
                            newLink = newLink.replace("}", "");
                            newLink = newLink.trim();

                            if (!newLink.isEmpty()
                                    && !"null".equals(newLink)) {

                                setLayoutEpisode(
                                        "Tập " + (i + 1),
                                        newLink
                                );
                            }
                        }
                    }

                    // Hiển thị thông tin
                    updateRatingDisplay();

                    textView_name_movies.setText(name);
                    textView_cast_movies.setText(cast);
                    textView_category_movies.setText(category);
                    textView_review.setText(content);
                    textView_nation_movies.setText(nation);
                    textView_year_movies.setText(year);
                    textView_director_movies.setText(director);
                    textView_time_movies.setText(time + " phút");
                    textView_count_rates.setText(OTAL_RATING + " đánh giá");
                    textView_view_count_movies.setText(viewcount + " lượt");

                    // Đọc poster từ Realtime Database
                    String poster3x4 = PosterUtils.getPosterFromSnapshot(
                            dataSnapshot,
                            "poster3x4",
                            "poster",
                            "image",
                            "poster_url",
                            "image_url",
                            "thumbnail"
                    );

                    String poster4x3 = PosterUtils.getPosterFromSnapshot(
                            dataSnapshot,
                            "poster4x3",
                            "poster3x4",
                            "poster",
                            "image",
                            "poster_url",
                            "image_url",
                            "thumbnail"
                    );

                    if (PosterUtils.isValidPoster(poster3x4)) {

                        PosterUtils.loadPoster(
                                MoviesInformationActivity.this,
                                imageView_poser_3x4,
                                poster3x4,
                                R.drawable.null_image34
                        );
                    }

                    if (PosterUtils.isValidPoster(poster4x3)) {

                        PosterUtils.loadPoster(
                                MoviesInformationActivity.this,
                                imageView_poser_4x3,
                                poster4x3,
                                R.drawable.null_image43
                        );
                    }

                    // Nếu thiếu poster thì tìm trong Firebase Storage
                    if (!PosterUtils.isValidPoster(poster3x4)
                            || !PosterUtils.isValidPoster(poster4x3)) {

                        PosterUtils.fetchAndSyncPoster(
                                mDatabase,
                                movieId,
                                name,
                                (p34, p43) -> {

                                    if (isFinishing() || isDestroyed()) {
                                        return;
                                    }

                                    if (!PosterUtils.isValidPoster(poster3x4)) {

                                        PosterUtils.loadPoster(
                                                MoviesInformationActivity.this,
                                                imageView_poser_3x4,
                                                p34,
                                                R.drawable.null_image34
                                        );
                                    }

                                    if (!PosterUtils.isValidPoster(poster4x3)) {

                                        PosterUtils.loadPoster(
                                                MoviesInformationActivity.this,
                                                imageView_poser_4x3,
                                                p43,
                                                R.drawable.null_image43
                                        );
                                    }
                                }
                        );

                        setImagePoster();
                    }

                    getFavourite(name);

                    // Mở tab đánh giá mặc định
                    replaceMovieFragment(new RateStarFragment());

                    progressDialog.dismiss();
                });
    }

    // Lấy dữ liệu dạng String
    private String getStringValue(DataSnapshot snapshot, String key) {

        Object value = snapshot.child(key).getValue();

        if (value == null) {
            return "";
        }

        return String.valueOf(value);
    }

    // Lấy dữ liệu dạng số nguyên
    private int getIntValue(DataSnapshot snapshot) {

        Object value = snapshot.getValue();

        if (value instanceof Number) {
            return ((Number) value).intValue();
        }

        return 0;
    }

    // =========================
    // HIỂN THỊ ĐÁNH GIÁ
    // =========================

    private void updateRatingDisplay() {

        if (OTAL_RATING <= 0) {
            setStar0();
            return;
        }

        double average = (double) STAR / OTAL_RATING;

        int rating = (int) Math.round(average);

        if (rating < 1) rating = 1;
        if (rating > 5) rating = 5;

        showSelectedStars(rating);
    }

    private void showSelectedStars(int rating) {

        switch (rating) {

            case 1:
                setStar1();
                break;

            case 2:
                setStar2();
                break;

            case 3:
                setStar3();
                break;

            case 4:
                setStar4();
                break;

            case 5:
                setStar5();
                break;

            default:
                setStar0();
                break;
        }
    }

    // =========================
    // ĐIỀU HƯỚNG FRAGMENT
    // =========================

    private void btnBackOnClick() {
        btn_back.setOnClickListener(view -> finish());
    }

    private void changeTab() {

        tab_1.setOnClickListener(view -> {

            line_4.setBackgroundResource(R.color.red_40);
            line_5.setBackgroundResource(0);

            textView_tab_1.setTextColor(getResources().getColor(R.color.red));
            textView_tab_2.setTextColor(getResources().getColor(R.color.white));
            textView_tab_3.setTextColor(getResources().getColor(R.color.white));

            replaceMovieFragment(new RateStarFragment());
        });

        tab_2.setOnClickListener(view -> {

            line_4.setBackgroundResource(R.color.red_40);
            line_5.setBackgroundResource(R.color.red_40);

            textView_tab_1.setTextColor(getResources().getColor(R.color.white));
            textView_tab_2.setTextColor(getResources().getColor(R.color.red));
            textView_tab_3.setTextColor(getResources().getColor(R.color.white));

            replaceMovieFragment(new CommentsFragment());
        });

        tab_3.setOnClickListener(view -> {

            line_4.setBackgroundResource(0);
            line_5.setBackgroundResource(R.color.red_40);

            textView_tab_1.setTextColor(getResources().getColor(R.color.white));
            textView_tab_2.setTextColor(getResources().getColor(R.color.white));
            textView_tab_3.setTextColor(getResources().getColor(R.color.red));

            replaceCategoryFragment(new RecommendFragment());
        });
    }

    // Truyền cả mã phim và tên phim vào Fragment
    private void replaceMovieFragment(Fragment fragment) {

        Bundle args = new Bundle();

        args.putString("id", movieId);
        args.putString("name", name);

        fragment.setArguments(args);

        FragmentTransaction transaction =
                getSupportFragmentManager().beginTransaction();

        transaction.replace(R.id.fragment, fragment);
        transaction.commit();
    }

    // Truyền thể loại vào RecommendFragment
    private void replaceCategoryFragment(Fragment fragment) {

        Bundle args = new Bundle();

        args.putString("category", category);

        fragment.setArguments(args);

        FragmentTransaction transaction =
                getSupportFragmentManager().beginTransaction();

        transaction.replace(R.id.fragment, fragment);
        transaction.commit();
    }

    // =========================
    // XEM THÊM / ẨN NỘI DUNG
    // =========================

    private void btnShowHideReviewOnClick() {

        btn_show_more_review.setOnClickListener(view -> {

            if (!checkSH) {

                textView_review.setMaxLines(Integer.MAX_VALUE);
                btn_show_more_review.setText("Ẩn bớt");

                checkSH = true;

            } else {

                textView_review.setMaxLines(3);
                btn_show_more_review.setText("Xem thêm...");

                checkSH = false;
            }
        });
    }

    // =========================
    // PHÁT TRAILER
    // =========================

    private void btnWatchTrailerOnClick() {

        btn_play.setOnClickListener(view -> {

            if (trailer == null
                    || trailer.trim().isEmpty()
                    || "null".equalsIgnoreCase(trailer.trim())) {

                Toast.makeText(
                        this,
                        "Phim chưa có liên kết trailer.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            String trailerUrl = trailer.trim();

            if (!trailerUrl.startsWith("https://")
                    && !trailerUrl.startsWith("http://")) {

                trailerUrl = "https://" + trailerUrl;
            }

            if (isYouTubeUrl(trailerUrl)) {

                try {

                    startActivity(
                            new Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse(trailerUrl)
                            )
                    );

                } catch (android.content.ActivityNotFoundException exception) {

                    Toast.makeText(
                            this,
                            "Không tìm thấy ứng dụng để mở trailer.",
                            Toast.LENGTH_SHORT
                    ).show();
                }

                return;
            }

            playVideoInApp(trailerUrl);
        });
    }

    private void playVideoInApp(String videoUrl) {

        Intent playerIntent = new Intent(
                MoviesInformationActivity.this,
                WatchMoviesActivity.class
        );

        playerIntent.putExtra("link", videoUrl);
        playerIntent.putExtra("name", name);
        playerIntent.putExtra("year", year);

        startActivity(playerIntent);
    }

    private boolean isYouTubeUrl(String url) {

        String host = Uri.parse(url).getHost();

        if (host == null) {
            return false;
        }

        host = host.toLowerCase(Locale.ROOT);

        return host.equals("youtu.be")
                || host.equals("youtube.com")
                || host.endsWith(".youtube.com")
                || host.equals("youtube-nocookie.com")
                || host.endsWith(".youtube-nocookie.com");
    }

    // =========================
    // DANH SÁCH TẬP PHIM
    // =========================

    private void setLayoutEpisode(String text, String newLink) {

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        dpToPx(45)
                );

        params.setMargins(
                dpToPx(5),
                0,
                dpToPx(5),
                0
        );

        Button button = new Button(this);

        button.setLayoutParams(params);
        button.setText(text);
        button.setBackgroundResource(R.color.red_40);
        button.setAllCaps(false);

        button.setOnClickListener(view -> {

            String episodeUrl = newLink == null ? "" : newLink.trim();

            if (episodeUrl.isEmpty()
                    || "null".equalsIgnoreCase(episodeUrl)) {

                Toast.makeText(
                        this,
                        "Tập này chưa có liên kết video.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (!episodeUrl.startsWith("https://")
                    && !episodeUrl.startsWith("http://")) {

                episodeUrl = "https://" + episodeUrl;
            }

            if (isYouTubeUrl(episodeUrl)) {

                try {

                    startActivity(
                            new Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse(episodeUrl)
                            )
                    );

                } catch (android.content.ActivityNotFoundException exception) {

                    Toast.makeText(
                            this,
                            "Không tìm thấy ứng dụng để mở video.",
                            Toast.LENGTH_SHORT
                    ).show();
                }

                return;
            }

            playVideoInApp(episodeUrl);
        });

        gridlayout.addView(button);
    }

    public static int dpToPx(int dp) {

        return (int) (
                dp * Resources.getSystem()
                        .getDisplayMetrics().density
        );
    }

    // =========================
    // HIỂN THỊ SAO
    // =========================

    private void setStar5() {

        star_1.setBackgroundResource(R.drawable.ic_round_star_24);
        star_2.setBackgroundResource(R.drawable.ic_round_star_24);
        star_3.setBackgroundResource(R.drawable.ic_round_star_24);
        star_4.setBackgroundResource(R.drawable.ic_round_star_24);
        star_5.setBackgroundResource(R.drawable.ic_round_star_24);
    }

    private void setStar4() {

        star_1.setBackgroundResource(R.drawable.ic_round_star_24);
        star_2.setBackgroundResource(R.drawable.ic_round_star_24);
        star_3.setBackgroundResource(R.drawable.ic_round_star_24);
        star_4.setBackgroundResource(R.drawable.ic_round_star_24);
        star_5.setBackgroundResource(R.drawable.ic_round_star_border_24);
    }

    private void setStar3() {

        star_1.setBackgroundResource(R.drawable.ic_round_star_24);
        star_2.setBackgroundResource(R.drawable.ic_round_star_24);
        star_3.setBackgroundResource(R.drawable.ic_round_star_24);
        star_4.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_5.setBackgroundResource(R.drawable.ic_round_star_border_24);
    }

    private void setStar2() {

        star_1.setBackgroundResource(R.drawable.ic_round_star_24);
        star_2.setBackgroundResource(R.drawable.ic_round_star_24);
        star_3.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_4.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_5.setBackgroundResource(R.drawable.ic_round_star_border_24);
    }

    private void setStar1() {

        star_1.setBackgroundResource(R.drawable.ic_round_star_24);
        star_2.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_3.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_4.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_5.setBackgroundResource(R.drawable.ic_round_star_border_24);
    }

    private void setStar0() {

        star_1.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_2.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_3.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_4.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_5.setBackgroundResource(R.drawable.ic_round_star_border_24);
    }

    // =========================
    // HỦY ACTIVITY
    // =========================

    @Override
    protected void onDestroy() {

        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }

        super.onDestroy();
    }
}
