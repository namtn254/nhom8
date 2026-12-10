package com.example.nhom8_xemphim;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.content.Intent;
import android.content.res.Resources;
import android.net.Uri;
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

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.ListResult;
import com.google.firebase.storage.StorageReference;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Map;

public class MoviesActivity extends AppCompatActivity {

    private TextView textView_top;
    private GridLayout show_layout;
    private ProgressBar progressBar;
    private DatabaseReference mDatabase;
    private ImageButton btn_back;
    private Map singleUser;
    private String idMovies;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movies);

        textView_top = findViewById(R.id.textView_top);
        show_layout = findViewById(R.id.show_layout);
        progressBar = findViewById(R.id.progressBar);
        btn_back = findViewById(R.id.btn_back);
        mDatabase = FirebaseDatabase.getInstance("https://phimnew-default-rtdb.firebaseio.com").getReference();
        get();
        btnBackOnClick();
    }



    private void get(){
        Intent intent = getIntent();
        String str = intent.getStringExtra("id");
        switch (str){
            case "Phim đề cử":
                browserData("", "name");
                break;
            case "Phim hành động":
                browserData("Hành động", "category");
                break;
            case "Phim mới":
                DateFormat dateFormat = new SimpleDateFormat("yyyy");
                Date date = new Date();
                String year = dateFormat.format(date);
                browserData(year, "year");
                break;
            case "Phim Ai":
                browserData("Ai", "category");
                break;
            case "Phim hoạt hình":
                browserData("Hoạt hình", "category");
                break;
            case "Phim hài hước":
                browserData("Hài hước", "category");
                break;
            case "Phim Châu Á":
                browserData("asia", "region");
                break;
            case "Phim Châu Âu":
                browserData("europe", "region");
                break;
            case "Phim Châu Mỹ":
                browserData("americas", "region");
                break;
            case "Danh sách phim yêu thích":
                getFavourite();
                break;
            case "Danh sách phim đã bình luận":
                getComments();
                break;
            case "Danh sách phim đã đánh giá":
                getStars();
                break;
        }
        textView_top.setText(str);
    }
    private void getStars(){
        Intent intent = getIntent();
        String userID = intent.getStringExtra("userID");
        mDatabase.child("Users").child(userID).get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DataSnapshot> task) {
                if (task.isSuccessful()){
                    if (task.getResult().exists()){
                        DataSnapshot dataSnapshot = task.getResult();
                        String nameMovies = String.valueOf(dataSnapshot.child("stars").child("nameMovies").getValue());
                        System.out.println("nameMovies: " + nameMovies);
                        String[] b = nameMovies.split(",");
                        for (String item : b) {
                            browserData(item, "name");
                        }
                    }
                }
            }
        });
    }
    private void getComments(){
        Intent intent = getIntent();
        String userID = intent.getStringExtra("userID");
        mDatabase.child("Users").child(userID).get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DataSnapshot> task) {
                if (task.isSuccessful()){
                    if (task.getResult().exists()){
                        DataSnapshot dataSnapshot = task.getResult();
                        String favourite = String.valueOf(dataSnapshot.child("comments").getValue());
                        String[] b = favourite.split(",");
                        for (String item : b) {
                            browserData(item, "name");
                        }

                    }
                }
            }
        });
    }

    private void getFavourite(){
        Intent intent = getIntent();
        String userID = intent.getStringExtra("userID");
        mDatabase.child("Users").child(userID).get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DataSnapshot> task) {
                if (task.isSuccessful()){
                    if (task.getResult().exists()){
                        DataSnapshot dataSnapshot = task.getResult();
                        String favourite = String.valueOf(dataSnapshot.child("favourite").getValue());
                        String[] b = favourite.split(",");
                        for (String item : b) {
                            browserData(item, "name");
                        }

                    }
                }
            }
        });
    }

    private void btnBackOnClick(){
        btn_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });
    }

    private void browserData(String query, String folder){
        progressBar.setVisibility(View.VISIBLE);
        mDatabase.child("Movies").addListenerForSingleValueEvent( new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot != null && dataSnapshot.hasChildren()){
                    collectData((Map<String,Object>) dataSnapshot.getValue(), query, folder);
                } else {
                    progressBar.setVisibility(View.GONE);
                }
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {
                progressBar.setVisibility(View.GONE);
            }
        });

    }
    private void collectData(Map<String,Object> listresult, String text, String folder) {

        ArrayList<String> listAfter = new ArrayList<String>();

        for (Map.Entry<String, Object> entry : listresult.entrySet()){
            if (entry.getValue() instanceof Map) {
                singleUser = (Map) entry.getValue();
                String dataField = "region".equals(folder) ? "nation" : folder;
                Object valObj = singleUser.get(dataField);
                Object nameObj = singleUser.get("name");
                if (valObj != null && nameObj != null) {
                    String value = valObj.toString();
                    boolean matches = "region".equals(folder)
                            ? nationBelongsToRegion(value, text)
                            : value.toLowerCase().contains(text.toLowerCase());
                    if (matches) {
                        idMovies = nameObj.toString();
                        listAfter.add(idMovies);
                    }
                }
            }
        }

        Object[] arr = listAfter.toArray();
        if (arr.length > 0){
            for (int i = 0; i < arr.length; i ++){
                getInfor(arr[i].toString());
            }
        } else {
            progressBar.setVisibility(View.INVISIBLE);
            LinearLayout.LayoutParams params2 = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(45));
            params2.setMargins(0, dpToPx(10), 0, 0);
            TextView textView = new TextView(this);
            textView.setLayoutParams(params2);
            textView.setText("Không tìm thấy kết quả!");
            textView.setTextSize(18);
            show_layout.addView(textView);
        }
    }
    private boolean nationBelongsToRegion(String nation, String region) {
        String[] countryNames = nation.split("[,;/|]");
        for (String countryName : countryNames) {
            String country = java.text.Normalizer.normalize(
                    countryName, java.text.Normalizer.Form.NFD)
                    .replaceAll("\\p{M}+", "")
                    .replace('đ', 'd')
                    .replace('Đ', 'D')
                    .toLowerCase(java.util.Locale.ROOT)
                    .trim();

            if ("asia".equals(region) && isOneOf(country,
                    "chau a", "asia", "viet nam", "vietnam", "thai lan", "thailand",
                    "han quoc", "south korea", "korea", "hong kong", "hongkong",
                    "nhat ban", "japan", "trung quoc", "china", "dai loan", "taiwan",
                    "an do", "india", "singapore", "malaysia", "indonesia", "philippines",
                    "laos", "cambodia", "myanmar", "nepal", "pakistan", "bangladesh",
                    "sri lanka", "iran", "iraq", "saudi arabia", "uae", "afghanistan",
                    "mongolia", "brunei")) {
                return true;
            }
            if ("europe".equals(region) && isOneOf(country,
                    "chau au", "europe", "au", "anh", "united kingdom", "uk",
                    "phap", "france", "duc", "germany", "y", "italy", "tay ban nha",
                    "spain", "bo dao nha", "portugal", "ha lan", "netherlands", "bi",
                    "belgium", "thuy si", "switzerland", "ba lan", "poland", "nga",
                    "russia", "ukraine", "thuy dien", "sweden", "na uy", "norway",
                    "dan mach", "denmark", "hy lap", "greece", "ireland", "austria",
                    "czech republic", "romania", "hungary", "finland", "scotland")) {
                return true;
            }
            if ("americas".equals(region) && isOneOf(country,
                    "chau my", "americas", "my", "hoa ky", "usa", "united states",
                    "canada", "mexico", "brazil", "argentina", "chile", "colombia",
                    "peru", "cuba", "venezuela", "ecuador", "bolivia", "paraguay",
                    "uruguay", "panama", "dominican republic", "jamaica", "haiti",
                    "guatemala", "costa rica", "puerto rico")) {
                return true;
            }
        }
        return false;
    }

    private boolean isOneOf(String value, String... options) {
        for (String option : options) {
            if (value.equals(option)) {
                return true;
            }
        }
        return false;
    }

    private void getInfor(String IDMOVIES){
        mDatabase.child("Movies").child(IDMOVIES).get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DataSnapshot> task) {
                if (isFinishing() || isDestroyed()) return;
                if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()){
                    DataSnapshot dataSnapshot = task.getResult();
                    String nameMovies = String.valueOf(dataSnapshot.child("name").getValue());
                    String poster3x4 = PosterUtils.getPosterFromSnapshot(dataSnapshot, "poster3x4", "poster", "image", "poster_url", "image_url", "thumbnail");

                    ImageView imageView = setLayoutSearch(nameMovies, poster3x4);

                    if (!PosterUtils.isValidPoster(poster3x4) && imageView != null) {
                        PosterUtils.fetchAndSyncPoster(mDatabase, IDMOVIES, nameMovies, (p34, p43) -> {
                            PosterUtils.loadPoster(MoviesActivity.this, imageView, p34, R.drawable.null_image34);
                        });
                        FirebaseStorage storage = FirebaseStorage.getInstance();
                        StorageReference listRef = storage.getReference().child("Images").child(nameMovies);
                        listRef.listAll().addOnSuccessListener(new OnSuccessListener<ListResult>() {
                            @Override
                            public void onSuccess(ListResult listResult) {
                                for(StorageReference file : listResult.getItems()){
                                    file.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                                        @Override
                                        public void onSuccess(Uri uri) {
                                            StorageReference storageReference = storage.getReferenceFromUrl(String.valueOf(uri));
                                            String link = storageReference.getName();
                                            if (link.equals(nameMovies + "_3x4")){
                                                PosterUtils.loadPoster(MoviesActivity.this, imageView, uri.toString(), R.drawable.null_image34);
                                            }
                                        }
                                    });
                                }
                            }
                        });
                    }
                } else {
                    progressBar.setVisibility(View.GONE);
                }
            }
        });
    }
    private ImageView setLayoutSearch(String text, String poster_link){
        LinearLayout parent = new LinearLayout(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(dpToPx(10), dpToPx(10), dpToPx(10), 0);
        parent.setLayoutParams(params);
        parent.setOrientation(LinearLayout.VERTICAL);
        parent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(MoviesActivity.this ,MoviesInformationActivity.class);
                intent.putExtra("id",  text);
                startActivity(intent);
            }
        });

        CardView cardView1 = new CardView(this);
        cardView1.setLayoutParams(new CardView.LayoutParams(dpToPx(162), dpToPx(217)));
        cardView1.setRadius(dpToPx(15));
        cardView1.setCardBackgroundColor(getResources().getColor(R.color.white));

        CardView.LayoutParams params3 = new CardView.LayoutParams(dpToPx(157), dpToPx(212), Gravity.CENTER);
        CardView cardView2 = new CardView(this);
        cardView2.setLayoutParams(params3);
        cardView2.setRadius(dpToPx(15));

        ImageView imageView = new ImageView(this);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
        imageView.setBackgroundResource(R.drawable.null_image34);
        PosterUtils.loadPoster(this, imageView, poster_link, R.drawable.null_image34);

        LinearLayout.LayoutParams params2 = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(45));
        params2.setMargins(0, dpToPx(10), 0, 0);
        TextView textView = new TextView(this);
        textView.setLayoutParams(params2);
        textView.setText(text);
        textView.setTextSize(18);
        textView.setMaxLines(2);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        textView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        textView.setTextColor(getResources().getColor(R.color.white));

        show_layout.addView(parent);
        parent.addView(cardView1);
        cardView1.addView(cardView2);
        cardView2.addView(imageView);
        parent.addView(textView);

        progressBar.setVisibility(View.INVISIBLE);
        return imageView;
    }
    public static int dpToPx(int dp) {
        return (int) (dp * Resources.getSystem().getDisplayMetrics().density);
    }
}