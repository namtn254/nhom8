package com.example.nhom8_xemphim;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.widget.TextView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;

public class AddMoviesActivity extends AppCompatActivity {

    private LinearLayout link_movies;
    private ImageButton btn_add_more_link, btn_remove_link, btn_image_1, btn_image_2, btn_back;
    private Button btn_add;
    private Button btn_delete_movie;
    private TextView textAddMoviesTitle;
    private String editMovieKey;
    private String existingPoster3x4 = "";
    private String existingPoster4x3 = "";
    private boolean isEditMode;
    private EditText link_0, editText_year, editText_nation, editText_content, editText_trailer, editText_name, editText_cast, editText_director, editText_time;
    private CheckBox checkbox_1, checkbox_2, checkbox_3, checkbox_4;
    private int EDITTEXT_COUNT = 2;
    private EditText editText_link;
    private DatabaseReference mDatabase;
    private ImageView image1, image2;
    private int SELECT_PICTURE = 200;
    private int IMAGE_CLICK = 1;
    private Uri ImageUri_1, ImageUri_2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_movies);

        initUi();
        editMovieKey = getIntent().getStringExtra("edit_movie_key");
        isEditMode = editMovieKey != null && !editMovieKey.trim().isEmpty();
        if (isEditMode) {
            prepareEditMode();
        }
        btnAddMoreLinkOnClick();
        btnRemoveLinkOnClick();
        btnAddOnClick();
        btnDeleteMovieOnClick();
        addImage();
        btnBackOnClick();
    }
    private void initUi(){
        link_movies = findViewById(R.id.link_movies);
        image1 = findViewById(R.id.image1);
        image2 = findViewById(R.id.image2);
        btn_image_1 = findViewById(R.id.btn_image_1);
        btn_image_2 = findViewById(R.id.btn_image_2);
        btn_back = findViewById(R.id.btn_back);
        btn_add_more_link = findViewById(R.id.btn_add_more_link);
        btn_remove_link = findViewById(R.id.btn_remove_link);
        btn_add = findViewById(R.id.btn_add);
        btn_delete_movie = findViewById(R.id.btn_delete_movie);
        textAddMoviesTitle = findViewById(R.id.text_add_movies_title);
        link_0 = findViewById(R.id.link_0);
        editText_year = findViewById(R.id.editText_year);
        editText_nation = findViewById(R.id.editText_nation);
        editText_trailer = findViewById(R.id.editText_trailer);
        editText_content = findViewById(R.id.editText_content);
        editText_name = findViewById(R.id.editText_name);
        editText_cast = findViewById(R.id.editText_cast);
        editText_director = findViewById(R.id.editText_director);
        editText_time = findViewById(R.id.editText_time);
        checkbox_1 = findViewById(R.id.checkbox_1);
        checkbox_2 = findViewById(R.id.checkbox_2);
        checkbox_3 = findViewById(R.id.checkbox_3);
        checkbox_4 = findViewById(R.id.checkbox_4);
        mDatabase = FirebaseDatabase.getInstance("https://phimnew-default-rtdb.firebaseio.com").getReference();
    }

    private void btnBackOnClick(){
        btn_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
    }

    private boolean checkError(){
        int check = 0;

        if (link_0.getText().toString().trim().matches("")){
            check = 1;
        }
        EditText et;
        if (EDITTEXT_COUNT > 2){
            for (int i = 2; i < EDITTEXT_COUNT; i++) {
                et = link_movies.findViewById(i);
                if (et.getText().toString().trim().matches("")){
                    check = 1;
                }
            }
        }

        if (!checkbox_1.isChecked() && !checkbox_2.isChecked()
                && !checkbox_3.isChecked() && !checkbox_4.isChecked()) {
            check = 1;
        }

        if (editText_name.getText().toString().trim().matches("") || editText_year.getText().toString().trim().matches("")
                || editText_nation.getText().toString().trim().matches("") || editText_trailer.getText().toString().trim().matches("")
                || editText_content.getText().toString().trim().matches("") || editText_cast.getText().toString().trim().matches("")
                || editText_director.getText().toString().trim().matches("") || editText_time.getText().toString().trim().matches("")){
            check = 1;
        }

        if (!isEditMode && (ImageUri_1 == null || ImageUri_2 == null)) {
            check = 1;
        }
        if (isEditMode && ((ImageUri_1 == null && !PosterUtils.isValidPoster(existingPoster3x4))
                || (ImageUri_2 == null && !PosterUtils.isValidPoster(existingPoster4x3)))) {
            check = 1;
        }

        if (check == 0){
            return true;
        } else {
            return false;
        }
    }

    private void addImage(){
        btn_image_1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                IMAGE_CLICK = 1;
                imageChooser();
            }
        });
        btn_image_2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                IMAGE_CLICK = 2;
                imageChooser();

            }
        });
    }

    private void imageChooser() {
        Intent i = new Intent();
        i.setType("image/*");
        i.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(i, "Select Picture"), SELECT_PICTURE);
    }

    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            if (requestCode == SELECT_PICTURE) {
                Uri selectedImageUri = data.getData();
                if (null != selectedImageUri) {
                    if (IMAGE_CLICK == 1){
                        image1.setImageURI(selectedImageUri);
                        ImageUri_1 = selectedImageUri;
                    } else {
                        image2.setImageURI(selectedImageUri);
                        ImageUri_2 = selectedImageUri;
                    }
                }
            }
        }
    }

    private String getCategory() {
        StringBuilder category = new StringBuilder();
        CheckBox[] categories = {checkbox_1, checkbox_2, checkbox_3, checkbox_4};
        for (CheckBox checkBox : categories) {
            if (checkBox.isChecked()) {
                category.append(checkBox.getText()).append(", ");
            }
        }
        return category.toString();
    }


    private void btnAddOnClick(){
        btn_add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (checkError() == true){
                    String YEAR = editText_year.getText().toString().trim();
                    String CAST = editText_cast.getText().toString().trim();
                    String TRAILER = editText_trailer.getText().toString().trim();
                    String CONTENT = editText_content.getText().toString().trim();
                    String NATIONS = editText_nation.getText().toString().trim();
                    String NAME = editText_name.getText().toString().trim();
                    String DIRECTOR = editText_director.getText().toString().trim();
                    String TIME = editText_time.getText().toString().trim();

                    String poster3x4 = ImageUri_1 == null ? existingPoster3x4
                            : PosterUtils.encodeImageToBase64(AddMoviesActivity.this, ImageUri_1, 480, 75);
                    String poster4x3 = ImageUri_2 == null ? existingPoster4x3
                            : PosterUtils.encodeImageToBase64(AddMoviesActivity.this, ImageUri_2, 640, 75);

                    HashMap<String, String> linksMap = new HashMap<>();
                    for (int i = 1; i < EDITTEXT_COUNT; i++){
                        String TAP = "Tap_" + i;
                        String LINK;
                        if (i == 1){
                            LINK = link_0.getText().toString().trim();
                        } else {
                            EditText et = link_movies.findViewById(i);
                            LINK = et.getText().toString().trim();
                        }
                        linksMap.put(TAP, LINK);
                    }

                    if (isEditMode) {
                        updateMovie(NAME, CAST, TRAILER, CONTENT, NATIONS, getCategory(), YEAR,
                                DIRECTOR, TIME, poster3x4, poster4x3, linksMap);
                    } else {
                        addMovies(NAME, CAST, TRAILER, CONTENT, NATIONS, getCategory(), YEAR,
                                DIRECTOR, TIME, poster3x4, poster4x3, linksMap);
                    }
                } else {
                    Toast.makeText(AddMoviesActivity.this, "Vui lòng nhập đầy đủ thông tin phim", Toast.LENGTH_SHORT).show();
                }

            }
        });
    }

    private void prepareEditMode() {
        btn_add.setText("Lưu chỉnh sửa");
        btn_delete_movie.setVisibility(View.VISIBLE);
        textAddMoviesTitle.setText("Chỉnh sửa phim đã phát hành");
        editText_name.setEnabled(false);
        editText_name.setHint("Tên phim (giữ nguyên để bảo toàn liên kết)");
        btn_add.setEnabled(false);
        loadMovieForEditing();
    }

    private void loadMovieForEditing() {
        mDatabase.child("Movies").child(editMovieKey).get().addOnCompleteListener(task -> {
            if (!task.isSuccessful() || !task.getResult().exists()) {
                Toast.makeText(this, "Không tìm thấy phim cần chỉnh sửa.", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            com.google.firebase.database.DataSnapshot movie = task.getResult();
            editText_name.setText(valueOrEmpty(movie, "name"));
            editText_cast.setText(valueOrEmpty(movie, "cast"));
            editText_director.setText(valueOrEmpty(movie, "director"));
            editText_time.setText(valueOrEmpty(movie, "time"));
            editText_year.setText(valueOrEmpty(movie, "year"));
            editText_nation.setText(valueOrEmpty(movie, "nation"));
            editText_content.setText(valueOrEmpty(movie, "content"));
            editText_trailer.setText(valueOrEmpty(movie, "trailer"));

            setMovieCategories(valueOrEmpty(movie, "category"));
            existingPoster3x4 = PosterUtils.getPosterFromSnapshot(movie,
                    "poster3x4", "poster", "image", "poster_url", "image_url", "thumbnail");
            existingPoster4x3 = PosterUtils.getPosterFromSnapshot(movie,
                    "poster4x3", "poster3x4", "poster", "image", "poster_url", "image_url", "thumbnail");
            PosterUtils.loadPoster(this, image1, existingPoster3x4, R.drawable.null_image34);
            PosterUtils.loadPoster(this, image2, existingPoster4x3, R.drawable.null_image43);

            com.google.firebase.database.DataSnapshot links = movie.child("link");
            int episode = 1;
            while (links.hasChild("Tap_" + episode)) {
                String link = links.child("Tap_" + episode).getValue(String.class);
                if (episode == 1) {
                    link_0.setText(link == null ? "" : link);
                } else {
                    createEditText();
                    EditText episodeLink = link_movies.findViewById(episode);
                    if (episodeLink != null) {
                        episodeLink.setText(link == null ? "" : link);
                    }
                }
                episode++;
            }
            btn_add.setEnabled(true);
        });
    }

    private String valueOrEmpty(com.google.firebase.database.DataSnapshot snapshot, String key) {
        String value = snapshot.child(key).getValue(String.class);
        return value == null ? "" : value;
    }

    private void setMovieCategories(String category) {
        CheckBox[] categories = {checkbox_1, checkbox_2, checkbox_3, checkbox_4};
        for (CheckBox checkBox : categories) {
            checkBox.setChecked(category.contains(checkBox.getText().toString()));
        }
    }

    private void updateMovie(String name, String cast, String trailer, String content,
                             String nation, String category, String year, String director, String time,
                             String poster3x4, String poster4x3, HashMap<String, String> links) {
        HashMap<String, Object> updates = new HashMap<>();
        updates.put("name", name);
        updates.put("cast", cast);
        updates.put("trailer", trailer);
        updates.put("content", content);
        updates.put("nation", nation);
        updates.put("category", category);
        updates.put("year", year);
        updates.put("director", director);
        updates.put("time", time);
        updates.put("poster3x4", poster3x4);
        updates.put("poster4x3", poster4x3);
        updates.put("link", links);

        mDatabase.child("Movies").child(editMovieKey).updateChildren(updates)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Cập nhật phim thành công.", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Cập nhật phim thất bại. Vui lòng thử lại.", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void btnDeleteMovieOnClick() {
        btn_delete_movie.setOnClickListener(view -> {
            if (!isEditMode) {
                return;
            }
            new AlertDialog.Builder(this)
                    .setTitle("Xóa phim")
                    .setMessage("Bạn có chắc muốn xóa phim này? Tổng đánh giá và bình luận của phim cũng sẽ bị xóa.")
                    .setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss())
                    .setPositiveButton("Xóa", (dialog, which) -> deleteMovie())
                    .show();
        });
    }

    private void deleteMovie() {
        btn_delete_movie.setEnabled(false);
        btn_add.setEnabled(false);
        mDatabase.child("Movies").child(editMovieKey).removeValue()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Đã xóa phim.", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        btn_delete_movie.setEnabled(true);
                        btn_add.setEnabled(true);
                        Toast.makeText(this, "Xóa phim thất bại. Vui lòng thử lại.", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void createEditText(){
        editText_link = new EditText(this);
        editText_link.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        editText_link.setHint("link " + EDITTEXT_COUNT);
        editText_link.setId(EDITTEXT_COUNT);
        link_movies.addView(editText_link);
        EDITTEXT_COUNT++;
    }
    private void btnAddMoreLinkOnClick(){
        btn_add_more_link.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                createEditText();
            }
        });
    }

    private void btnRemoveLinkOnClick(){
        btn_remove_link.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (EDITTEXT_COUNT > 2){
                    EDITTEXT_COUNT--;
                    link_movies.removeView(findViewById(EDITTEXT_COUNT));
                }
            }
        });
    }

    private String getDateTime(String format){
        DateFormat dateFormat = new SimpleDateFormat(format);
        Date date = new Date();
        String time = dateFormat.format(date);
        return time;
    }

    private void addMovies(String name, String cast, String trailer, String content, String nation, String category, String year, String director, String time, String poster3x4, String poster4x3, HashMap<String, String> link){
        stars stars = new stars(0,0);

        String id = name.replaceAll(" ", "") + "_" + getDateTime("HH:mm:ss_dd_MM_yyyy") ;

        int viewcount = 0;

        Movies movies = new Movies(name, cast, trailer, content, nation, category, year, stars, id, String.valueOf(viewcount), director, time, getDateTime("HH:mm:ss dd/MM/yyyy"), poster3x4, poster4x3, link);

        mDatabase.child("Movies").child(name).setValue(movies).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()) {
                    Toast.makeText(AddMoviesActivity.this,"Thêm phim thành công!", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(AddMoviesActivity.this,"Thêm phim thất bại! vui lòng thử lại sau.", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    public class Movies {
        public String name, cast, trailer, content, nation, category, year, id, viewcount, director, time, postingdate, poster3x4, poster4x3;
        public stars stars;
        public HashMap<String, String> link;

        public Movies(){

        }

        public Movies(String name, String cast, String trailer, String content, String nation, String category,
                      String year, stars stars, String id, String viewcount, String director, String time, String postingdate,
                      String poster3x4, String poster4x3, HashMap<String, String> link) {
            this.name = name;
            this.cast = cast;
            this.trailer = trailer;
            this.content = content;
            this.nation = nation;
            this.category = category;
            this.year = year;
            this.stars = stars;
            this.id = id;
            this.viewcount = viewcount;
            this.director = director;
            this.time = time;
            this.postingdate = postingdate;
            this.poster3x4 = poster3x4;
            this.poster4x3 = poster4x3;
            this.link = link;
        }
    }

    public class stars {
        public int star, total_rating;

        public stars(){

        }

        public stars(int star, int total_rating) {
            this.star = star;
            this.total_rating = total_rating;
        }
    }
}