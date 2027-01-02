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
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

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

import java.util.Map;

public class RecommendFragment extends Fragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private String mParam1;
    private String mParam2;

    private String category;
    private GridLayout show_layout;
    private ProgressBar progressBar;
    private DatabaseReference mDatabase;

    public RecommendFragment() {
        // Required empty public constructor
    }


    public static RecommendFragment newInstance(String param1, String param2) {
        RecommendFragment fragment = new RecommendFragment();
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
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_recommend, container, false);

        show_layout = view.findViewById(R.id.show_layout);
        progressBar = view.findViewById(R.id.progressBar);
        mDatabase = FirebaseDatabase.getInstance("https://phimnew-default-rtdb.firebaseio.com").getReference();


        browserData();
        return view;
    }

    private void browserData(){

        mDatabase.child("Movies").addListenerForSingleValueEvent( new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot != null && dataSnapshot.hasChildren()){
                    category = getArguments() != null ? getArguments().getString("category", "").trim() : "";
                    String[] words = category.split(",");
                    int random_int = (int)(Math.random() * (words.length));
                    collectData((Map<String,Object>) dataSnapshot.getValue(), words[random_int].trim());
                } else {
                    progressBar.setVisibility(View.INVISIBLE);
                }
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {
                progressBar.setVisibility(View.INVISIBLE);
            }
        });

    }
    private void collectData(Map<String,Object> listresult, String text) {
        boolean found = false;
        for (Map.Entry<String, Object> entry : listresult.entrySet()){
            if (entry.getValue() instanceof Map) {
                Map singleUser = (Map) entry.getValue();
                Object catObj = singleUser.get("category");
                Object nameObj = singleUser.get("name");
                if (catObj != null && nameObj != null && catObj.toString().contains(text)) {
                    found = true;
                    getInfor(nameObj.toString());
                }
            }
        }
        if (!found) {
            progressBar.setVisibility(View.INVISIBLE);
        }
    }
    private void getInfor(String IDMOVIES){
        mDatabase.child("Movies").child(IDMOVIES).get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DataSnapshot> task) {
                if (getActivity() == null || !isAdded()) return;
                if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()){
                    DataSnapshot dataSnapshot = task.getResult();
                    String nameMovies = String.valueOf(dataSnapshot.child("name").getValue());
                    String poster3x4 = PosterUtils.getPosterFromSnapshot(dataSnapshot, "poster3x4", "poster", "image", "poster_url", "image_url", "thumbnail");

                    ImageView imageView = setLayoutSearch(nameMovies, poster3x4);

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
                    progressBar.setVisibility(View.INVISIBLE);
                }
            }
        });
    }
    private ImageView setLayoutSearch(String text, String poster_link){
        if (getActivity() == null || !isAdded()) return null;
        LinearLayout parent = new LinearLayout(getActivity());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(dpToPx(10), dpToPx(10), dpToPx(10), 0);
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
        cardView1.setLayoutParams(new CardView.LayoutParams(dpToPx(162), dpToPx(217)));
        cardView1.setRadius(dpToPx(15));
        cardView1.setCardBackgroundColor(getResources().getColor(R.color.white));

        CardView.LayoutParams params3 = new CardView.LayoutParams(dpToPx(157), dpToPx(212), Gravity.CENTER);
        CardView cardView2 = new CardView(getActivity());
        cardView2.setLayoutParams(params3);
        cardView2.setRadius(dpToPx(15));

        ImageView imageView = new ImageView(getActivity());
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