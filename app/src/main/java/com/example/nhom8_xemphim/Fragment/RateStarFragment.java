package com.example.nhom8_xemphim.Fragment;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.nhom8_xemphim.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.FirebaseDatabase;

public class RateStarFragment extends Fragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private String mParam1;
    private String mParam2;

    private ImageView star_1, star_2, star_3, star_4, star_5;
    private Button btn_send_rate;
    private String moviesID;
    private int STAR_COUNT = 0;
    private DatabaseReference mDatabase;
    private FirebaseUser user;
    private boolean hasRated = false;
    private boolean isSubmitting = false;

    public RateStarFragment() {
        // Required empty public constructor
    }


    public static RateStarFragment newInstance(String param1, String param2) {
        RateStarFragment fragment = new RateStarFragment();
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
        View view = inflater.inflate(R.layout.fragment_rate_star, container, false);

        star_1 = view.findViewById(R.id.star_1);
        star_2 = view.findViewById(R.id.star_2);
        star_3 = view.findViewById(R.id.star_3);
        star_4 = view.findViewById(R.id.star_4);
        star_5 = view.findViewById(R.id.star_5);
        btn_send_rate = view.findViewById(R.id.btn_send_rate);

        moviesID = getArguments().getString("id", "");
        mDatabase = FirebaseDatabase.getInstance("https://phimnew-default-rtdb.firebaseio.com").getReference();
        user = FirebaseAuth.getInstance().getCurrentUser();
        rateStar();
        sendRateOnclick();
        showStars();


        return view;
    }

    private void sendRateOnclick(){
        btn_send_rate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (hasRated) {
                    Toast.makeText(getActivity(), "Bạn chỉ được đánh giá phim này một lần.", Toast.LENGTH_SHORT).show();
                } else if (STAR_COUNT == 0) {
                    Toast.makeText(getActivity(), "Vui lòng đánh giá trước khi gửi!", Toast.LENGTH_SHORT).show();
                } else {
                    send();
                }
            }
        });
    }

    private void showStars(){
        if (user == null) {
            setStar0();
            setRatingControlsEnabled(false);
            return;
        }

        mDatabase.child("Users").child(user.getUid()).child("stars").get()
                .addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DataSnapshot> task) {
                        if (!task.isSuccessful()) {
                            return;
                        }

                        Object savedRating = task.getResult().child(moviesID).getValue();
                        if (savedRating instanceof Number) {
                            STAR_COUNT = ((Number) savedRating).intValue();
                            hasRated = true;
                            showSelectedStars(STAR_COUNT);
                        } else {
                            STAR_COUNT = 0;
                            hasRated = false;
                            setStar0();
                        }
                        setRatingControlsEnabled(!hasRated);
                    }
                });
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

    private void setRatingControlsEnabled(boolean enabled) {
        boolean canRate = enabled && !hasRated && !isSubmitting && user != null;
        star_1.setEnabled(canRate);
        star_2.setEnabled(canRate);
        star_3.setEnabled(canRate);
        star_4.setEnabled(canRate);
        star_5.setEnabled(canRate);
        btn_send_rate.setEnabled(canRate);
    }

    private void send(){
        if (user == null) {
            Toast.makeText(getActivity(), "Vui lòng đăng nhập để đánh giá.", Toast.LENGTH_SHORT).show();
            return;
        }

        isSubmitting = true;
        setRatingControlsEnabled(false);

        DatabaseReference userRatingRef = mDatabase.child("Users").child(user.getUid())
                .child("stars").child(moviesID);
        userRatingRef.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                if (currentData.getValue() != null) {
                    return Transaction.abort();
                }
                currentData.setValue(STAR_COUNT);
                return Transaction.success(currentData);
            }

            @Override
            public void onComplete(DatabaseError error, boolean committed, DataSnapshot currentData) {
                if (error != null) {
                    isSubmitting = false;
                    setRatingControlsEnabled(true);
                    Toast.makeText(getActivity(), "Không thể gửi đánh giá. Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!committed) {
                    hasRated = true;
                    isSubmitting = false;
                    setRatingControlsEnabled(false);
                    showStars();
                    Toast.makeText(getActivity(), "Bạn đã đánh giá phim này rồi.", Toast.LENGTH_SHORT).show();
                    return;
                }

                hasRated = true;
                updateRatedMovieNames();
                updateMovieRating();
            }
        });
    }

    private void updateMovieRating() {
        DatabaseReference movieStarsRef = mDatabase.child("Movies").child(moviesID).child("stars");
        movieStarsRef.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                Object savedStarTotal = currentData.child("star").getValue();
                Object savedRatingCount = currentData.child("total_rating").getValue();
                int starTotal = savedStarTotal instanceof Number
                        ? ((Number) savedStarTotal).intValue() : 0;
                int ratingCount = savedRatingCount instanceof Number
                        ? ((Number) savedRatingCount).intValue() : 0;

                currentData.child("star").setValue(starTotal + STAR_COUNT);
                currentData.child("total_rating").setValue(ratingCount + 1);
                return Transaction.success(currentData);
            }

            @Override
            public void onComplete(DatabaseError error, boolean committed, DataSnapshot currentData) {
                isSubmitting = false;
                setRatingControlsEnabled(false);
                if (error == null && committed) {
                    Toast.makeText(getActivity(), "Đã gửi đánh giá!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(getActivity(), "Đánh giá đã được lưu nhưng chưa cập nhật được tổng điểm.", Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void updateRatedMovieNames() {
        DatabaseReference userStarsRef = mDatabase.child("Users").child(user.getUid()).child("stars");
        userStarsRef.child("nameMovies").get().addOnCompleteListener(new OnCompleteListener<DataSnapshot>() {
            @Override
            public void onComplete(@NonNull Task<DataSnapshot> task) {
                if (!task.isSuccessful()) {
                    return;
                }

                String nameMovies = task.getResult().getValue(String.class);
                if (nameMovies == null || nameMovies.isEmpty() || "null".equals(nameMovies)) {
                    userStarsRef.child("nameMovies").setValue(moviesID + ",");
                } else if (!("," + nameMovies).contains("," + moviesID + ",")) {
                    userStarsRef.child("nameMovies").setValue(nameMovies + moviesID + ",");
                }
            }
        });
    }

    private void rateStar(){
        star_1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                STAR_COUNT = 1;
                setStar1();
            }
        });
        star_2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                STAR_COUNT = 2;
                setStar2();
            }
        });
        star_3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                STAR_COUNT = 3;
                setStar3();
            }
        });
        star_4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                STAR_COUNT = 4;
                setStar4();
            }
        });
        star_5.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                STAR_COUNT = 5;
                setStar5();
            }
        });
    }

    private void setStar5(){
        star_1.setBackgroundResource(R.drawable.ic_round_star_24);
        star_2.setBackgroundResource(R.drawable.ic_round_star_24);
        star_3.setBackgroundResource(R.drawable.ic_round_star_24);
        star_4.setBackgroundResource(R.drawable.ic_round_star_24);
        star_5.setBackgroundResource(R.drawable.ic_round_star_24);
    }
    private void setStar4(){
        star_1.setBackgroundResource(R.drawable.ic_round_star_24);
        star_2.setBackgroundResource(R.drawable.ic_round_star_24);
        star_3.setBackgroundResource(R.drawable.ic_round_star_24);
        star_4.setBackgroundResource(R.drawable.ic_round_star_24);
        star_5.setBackgroundResource(R.drawable.ic_round_star_border_24);
    }
    private void setStar3(){
        star_1.setBackgroundResource(R.drawable.ic_round_star_24);
        star_2.setBackgroundResource(R.drawable.ic_round_star_24);
        star_3.setBackgroundResource(R.drawable.ic_round_star_24);
        star_4.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_5.setBackgroundResource(R.drawable.ic_round_star_border_24);
    }
    private void setStar2(){
        star_1.setBackgroundResource(R.drawable.ic_round_star_24);
        star_2.setBackgroundResource(R.drawable.ic_round_star_24);
        star_3.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_4.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_5.setBackgroundResource(R.drawable.ic_round_star_border_24);
    }
    private void setStar1(){
        star_1.setBackgroundResource(R.drawable.ic_round_star_24);
        star_2.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_3.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_4.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_5.setBackgroundResource(R.drawable.ic_round_star_border_24);
    }
    private void setStar0(){
        star_1.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_2.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_3.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_4.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_5.setBackgroundResource(R.drawable.ic_round_star_border_24);
    }

}