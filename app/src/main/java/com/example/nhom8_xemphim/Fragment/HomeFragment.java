package com.example.nhom8_xemphim.Fragment;

import android.content.Intent;
import android.content.res.Resources;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.example.nhom8_xemphim.MoviesActivity;
import com.example.nhom8_xemphim.MoviesInformationActivity;
import com.example.nhom8_xemphim.PosterUtils;
import com.example.nhom8_xemphim.R;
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

import java.util.ArrayList;
import java.util.Map;


public class HomeFragment extends Fragment {

    private TextView textView_category, textView_nation, textView_category_movies_home, textView_name_movies_home,
            btn_more_recommend_movies, btn_more_action_movies, btn_more_comedy_movies, btn_more_fiction_movies,
            btn_more_cartoon_movies;
    private Button btn_play;
    private ImageView imageView_poster_home_3x4;
    private ProgressBar progressBar_recommend_movies, progressBar_action_movies, progressBar_comedy_movies,
            progressBar_fiction_movies, progressBar_cartoon_movies;
    private DatabaseReference mDatabase;
    private LinearLayout recommend_movies_layout, action_movies_layout, btn_information_home,
            comedy_movies_layout, fiction_movies_layout, cartoon_movies_layout;
    private ArrayList<String> listPoster;
    private String str1;

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;


    public HomeFragment() {
        // Required empty public constructor
    }

    public static HomeFragment newInstance(String param1, String param2) {
        HomeFragment fragment = new HomeFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        recommend_movies_layout = view.findViewById(R.id.recommend_movies_layout);
        textView_category_movies_home = view.findViewById(R.id.textView_category_movies_home);
        textView_name_movies_home = view.findViewById(R.id.textView_name_movies_home);
        progressBar_recommend_movies = view.findViewById(R.id.progressBar_recommend_movies);
        progressBar_action_movies = view.findViewById(R.id.progressBar_action_movies);
        action_movies_layout = view.findViewById(R.id.action_movies_layout);
        imageView_poster_home_3x4 = view.findViewById(R.id.imageView_poster_home_3x4);
        btn_information_home = view.findViewById(R.id.btn_information_home);
        btn_more_recommend_movies = view.findViewById(R.id.btn_more_recommend_movies);
        btn_more_action_movies = view.findViewById(R.id.btn_more_action_movies);
        mDatabase = FirebaseDatabase.getInstance("https://phimnew-default-rtdb.firebaseio.com").getReference();
        btn_play = view.findViewById(R.id.btn_play);
        textView_category = view.findViewById(R.id.textView_category);
        textView_nation = view.findViewById(R.id.textView_nation);
        btn_more_comedy_movies = view.findViewById(R.id.btn_more_comedy_movies);
        progressBar_comedy_movies = view.findViewById(R.id.progressBar_comedy_movies);
        comedy_movies_layout = view.findViewById(R.id.comedy_movies_layout);
        btn_more_fiction_movies = view.findViewById(R.id.btn_more_fiction_movies);
        progressBar_fiction_movies = view.findViewById(R.id.progressBar_fiction_movies);
        fiction_movies_layout = view.findViewById(R.id.fiction_movies_layout);
        btn_more_cartoon_movies = view.findViewById(R.id.btn_more_cartoon_movies);
        progressBar_cartoon_movies = view.findViewById(R.id.progressBar_cartoon_movies);
        cartoon_movies_layout = view.findViewById(R.id.cartoon_movies_layout);

        browserData();
        nemuCategoryOnClick();
        showMoreMoviesOnClick();
        return view;
    }

    private void showMoreMoviesOnClick(){
        btn_more_recommend_movies.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sendData("Phim đề cử");
            }
        });
        btn_more_action_movies.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sendData("Phim hành động");
            }
        });
        btn_more_comedy_movies.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sendData("Phim hài hước");
            }
        });
        btn_more_fiction_movies.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sendData("Phim Ai");
            }
        });
        btn_more_cartoon_movies.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                sendData("Phim hoạt hình");
            }
        });
    }
    private void sendData(String value){
        Intent intent = new Intent(getActivity() ,MoviesActivity.class);
        intent.putExtra("id",  value);
        startActivity(intent);
    }

    private void nemuCategoryOnClick(){
        textView_category.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PopupMenu pm = new PopupMenu(getActivity(), v);
                pm.getMenuInflater().inflate(R.menu.category_popup_menu, pm.getMenu());
                pm.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    public boolean onMenuItemClick(MenuItem item) {
                        switch (item.getItemId()) {
                            case R.id.category_item1:
                                sendData("Phim Ai");
                                break;
                            case R.id.category_item2:
                                sendData("Phim hành động");
                                break;
                            case R.id.category_item3:
                                sendData("Phim hài hước");
                                break;
                            case R.id.category_item4:
                                sendData("Phim hoạt hình");
                                break;
                        }
                        return true;
                    }
                });
                pm.show();
            }
        });

        textView_nation.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v) {
                PopupMenu pm = new PopupMenu(getActivity(), v);
                pm.getMenuInflater().inflate(R.menu.nation_popup_menu, pm.getMenu());
                pm.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
                    public boolean onMenuItemClick(MenuItem item) {
                        switch (item.getItemId()) {
                            case R.id.nation_item1:
                                sendData("Phim Châu Á");
                                break;
                            case R.id.nation_item2:
                                sendData("Phim Châu Âu");
                                break;
                            case R.id.nation_item3:
                                sendData("Phim Châu Mỹ");
                                break;
                        }
                        return true;
                    }
                });
                pm.show();
            }
        });
    }

    private void hideAllProgressBars() {
        if (progressBar_recommend_movies != null) progressBar_recommend_movies.setVisibility(View.GONE);
        if (progressBar_action_movies != null) progressBar_action_movies.setVisibility(View.GONE);
        if (progressBar_comedy_movies != null) progressBar_comedy_movies.setVisibility(View.GONE);
        if (progressBar_fiction_movies != null) progressBar_fiction_movies.setVisibility(View.GONE);
        if (progressBar_cartoon_movies != null) progressBar_cartoon_movies.setVisibility(View.GONE);
    }

    private void browserData(){

        mDatabase.child("Movies").addListenerForSingleValueEvent( new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot != null && dataSnapshot.hasChildren()){
                    try {
                        collectData((Map<String,Object>) dataSnapshot.getValue());
                    } catch (Exception e) {
                        e.printStackTrace();
                        hideAllProgressBars();
                    }
                } else {
                    hideAllProgressBars();
                }
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {
                System.out.println("Firebase Error: " + databaseError.getMessage());
                hideAllProgressBars();
            }
        });

    }
    private void collectData(Map<String,Object> listresult) {

        collectDataRecommend(listresult);

        collectDataAction(listresult, "Hành động", action_movies_layout, progressBar_action_movies);

        collectDataAction(listresult, "Hài hước", comedy_movies_layout, progressBar_comedy_movies);
        collectDataAction(listresult, "Ai", fiction_movies_layout, progressBar_fiction_movies);
        collectDataAction(listresult, "Hoạt hình", cartoon_movies_layout, progressBar_cartoon_movies);
    }

    private void collectDataRecommend(Map<String,Object> listresult) {

        ArrayList<String> listAfter = new ArrayList<String>();
        listPoster = new ArrayList<String>();
        int z = 0;
        for (Map.Entry<String, Object> entry : listresult.entrySet()){
            if (entry.getValue() instanceof Map) {
                Map singleUser = (Map) entry.getValue();
                Object nameObj = singleUser.get("name");
                if (nameObj != null) {
                    String name = nameObj.toString();
                    listAfter.add(name);
                    if (z < 3 ){
                        listPoster.add(name);
                    }
                    z++;
                }
            }
        }

        Object[] arr = listAfter.toArray();
        if (arr.length == 0) {
            if (progressBar_recommend_movies != null) progressBar_recommend_movies.setVisibility(View.GONE);
        } else {
            for (int i = 0; i < arr.length; i ++){
                getInfor(arr[i].toString(), recommend_movies_layout, progressBar_recommend_movies);
            }
            if (listPoster.size() > 0) {
                setBigPoster();
            }
        }
    }

    private void setBigPoster(){
        Object[] arr = listPoster.toArray();
        int random_int = (int)(Math.random() * (arr.length));
        System.out.println(" listPoster: " + listPoster.get(random_int));
        System.out.println(" arr: " + arr[random_int].toString());
        System.out.println(" ramdome: " + (random_int));
        setValueMovies(arr[random_int].toString());
        btnPlayOnClick(arr[random_int].toString());

    }
    private void btnPlayOnClick(String id){
        btn_play.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getActivity() ,MoviesInformationActivity.class);
                intent.putExtra("id",  id);
                startActivity(intent);
            }
        });
        btn_information_home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getActivity() ,MoviesInformationActivity.class);
                intent.putExtra("id",  id);
                startActivity(intent);
            }
        });
    }

    private void setValueMovies(String id){
        mDatabase.child("Movies").child(id).get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DataSnapshot> task) {
                if (getActivity() == null || !isAdded()) return;
                if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()){
                    DataSnapshot dataSnapshot = task.getResult();
                    String name = String.valueOf(dataSnapshot.child("name").getValue());
                    String category = String.valueOf(dataSnapshot.child("category").getValue());
                    String poster3x4 = PosterUtils.getPosterFromSnapshot(dataSnapshot, "poster3x4", "poster", "image", "poster_url", "image_url", "thumbnail");
                    textView_name_movies_home.setText(name);
                    textView_category_movies_home.setText(category);
                    if (PosterUtils.isValidPoster(poster3x4)) {
                        PosterUtils.loadPoster(getActivity(), imageView_poster_home_3x4, poster3x4, R.drawable.null_image34);
                    } else {
                        PosterUtils.fetchAndSyncPoster(mDatabase, id, name, (p34, p43) -> {
                            if (getActivity() != null && isAdded()) {
                                PosterUtils.loadPoster(getActivity(), imageView_poster_home_3x4, p34, R.drawable.null_image34);
                            }
                        });
                        setImagePoster(id);
                    }
                }
            }
        });
    }

    private void setImagePoster(String id){

        FirebaseStorage storage = FirebaseStorage.getInstance();
        StorageReference listRef = storage.getReference().child("Images").child(id);

        listRef.listAll().addOnSuccessListener(new OnSuccessListener<ListResult>() {
            @Override
            public void onSuccess(ListResult listResult) {
                for(StorageReference file:listResult.getItems()){
                    file.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                        @Override
                        public void onSuccess(Uri uri) {
                            StorageReference storageReference = storage.getReferenceFromUrl(String.valueOf(uri));
                            String link = storageReference.getName();
                            if (link.equals(id + "_3x4")){
                                str1 = uri.toString();
                            }
                            try {
                                Glide.with(getActivity()).load(str1).into(imageView_poster_home_3x4);
                            } catch (NullPointerException e){
                                System.out.println("Lỗi: " + e);
                            }

                        }
                    }).addOnSuccessListener(new OnSuccessListener<Uri>() {
                        @Override
                        public void onSuccess(Uri uri) {

                        }
                    });
                }
            }
        });
    }

    private void collectDataAction(Map<String,Object> listresult, String text, LinearLayout linearlayout, ProgressBar progressbar) {

        ArrayList<String> listAfter = new ArrayList<String>();

        for (Map.Entry<String, Object> entry : listresult.entrySet()){
            if (entry.getValue() instanceof Map) {
                Map singleUser = (Map) entry.getValue();
                Object valObj = singleUser.get("category");
                if (valObj != null && valObj.toString().contains(text)) {
                    Object nameObj = singleUser.get("name");
                    if (nameObj != null) {
                        listAfter.add(nameObj.toString());
                    }
                }
            }
        }

        Object[] arr = listAfter.toArray();
        if (arr.length == 0) {
            if (progressbar != null) progressbar.setVisibility(View.GONE);
        } else {
            for (int i = 0; i < arr.length; i ++){
                getInfor(arr[i].toString(), linearlayout, progressbar);
            }
        }
    }

    private void getInfor(String IDMOVIES, LinearLayout linearlayout, ProgressBar progressbar){
        mDatabase.child("Movies").child(IDMOVIES).get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DataSnapshot> task) {
                if (getActivity() == null || !isAdded()) return;
                if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()){
                    DataSnapshot dataSnapshot = task.getResult();
                    String nameMovies = String.valueOf(dataSnapshot.child("name").getValue());
                    String poster3x4 = PosterUtils.getPosterFromSnapshot(dataSnapshot, "poster3x4", "poster", "image", "poster_url", "image_url", "thumbnail");

                    ImageView imageView = setLayoutSearch(nameMovies, poster3x4, linearlayout, progressbar);

                    if (!PosterUtils.isValidPoster(poster3x4) && imageView != null) {
                        PosterUtils.fetchAndSyncPoster(mDatabase, IDMOVIES, nameMovies, (p34, p43) -> {
                            if (getActivity() != null && isAdded()) {
                                PosterUtils.loadPoster(getActivity(), imageView, p34, R.drawable.null_image34);
                            }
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
                                            if (getActivity() == null || !isAdded()) return;
                                            StorageReference storageReference = storage.getReferenceFromUrl(String.valueOf(uri));
                                            String link = storageReference.getName();
                                            if (link.equals(nameMovies + "_3x4")){
                                                PosterUtils.loadPoster(getActivity(), imageView, uri.toString(), R.drawable.null_image34);
                                            }
                                        }
                                    });
                                }
                            }
                        });
                    }
                } else {
                    if (progressbar != null) progressbar.setVisibility(View.GONE);
                }
            }
        });
    }
    private ImageView setLayoutSearch(String text, String poster_link, LinearLayout linearlayout, ProgressBar progressbar){
        if (getActivity() == null || !isAdded()) return null;
        LinearLayout parent = new LinearLayout(getActivity());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dpToPx(10), dpToPx(20), 0);
        parent.setLayoutParams(params);
        parent.setOrientation(LinearLayout.VERTICAL);
        parent.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getActivity() ,MoviesInformationActivity.class);
                intent.putExtra("id",  text);
                startActivity(intent);
            }
        });

        CardView cardView1 = new CardView(getActivity());
        cardView1.setLayoutParams(new CardView.LayoutParams(dpToPx(165), dpToPx(220)));
        cardView1.setRadius(dpToPx(15));
        cardView1.setCardBackgroundColor(getResources().getColor(R.color.white));

        CardView.LayoutParams params3 = new CardView.LayoutParams(dpToPx(160), dpToPx(215), Gravity.CENTER);
        CardView cardView2 = new CardView(getActivity());
        cardView2.setLayoutParams(params3);
        cardView2.setRadius(dpToPx(15));

        ImageView imageView = new ImageView(getActivity());
        imageView.setId((int)1);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
        imageView.setBackgroundResource(R.drawable.null_image34);
        PosterUtils.loadPoster(getActivity(), imageView, poster_link, R.drawable.null_image34);

        LinearLayout.LayoutParams params2 = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(45));
        params2.setMargins(0, dpToPx(10), 0, 0);
        TextView textView = new TextView(getActivity());
        textView.setLayoutParams(params2);
        textView.setText(text);
        textView.setTextSize(18);
        textView.setMaxLines(2);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        textView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        textView.setTextColor(getResources().getColor(R.color.white));

        linearlayout.addView(parent);
        parent.addView(cardView1);
        cardView1.addView(cardView2);
        cardView2.addView(imageView);
        parent.addView(textView);

        if (progressbar != null) progressbar.setVisibility(View.GONE);
        return imageView;
    }
    public static int dpToPx(int dp) {
        return (int) (dp * Resources.getSystem().getDisplayMetrics().density);
    }


}