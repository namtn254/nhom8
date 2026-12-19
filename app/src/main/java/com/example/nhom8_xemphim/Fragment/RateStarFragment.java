
package com.example.nhom8_xemphim.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.nhom8_xemphim.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;

public class RateStarFragment extends Fragment {

    private ImageView star_1, star_2, star_3, star_4, star_5;
    private Button btn_send_rate;

    private String moviesID;
    private int STAR_COUNT = 0;

    private DatabaseReference mDatabase;
    private FirebaseUser user;

    private boolean hasRated = false;
    private boolean isSubmitting = false;
    private boolean isLoading = true;

    public RateStarFragment() {
        // Constructor mặc định
    }

    public static RateStarFragment newInstance(String param1, String param2) {
        RateStarFragment fragment = new RateStarFragment();

        Bundle args = new Bundle();
        args.putString("param1", param1);
        args.putString("param2", param2);

        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        View view = inflater.inflate(
                R.layout.fragment_rate_star,
                container,
                false
        );

        initUi(view);

        rateStar();
        sendRateOnclick();
        showStars();

        return view;
    }

    private void initUi(View view) {
        star_1 = view.findViewById(R.id.star_1);
        star_2 = view.findViewById(R.id.star_2);
        star_3 = view.findViewById(R.id.star_3);
        star_4 = view.findViewById(R.id.star_4);
        star_5 = view.findViewById(R.id.star_5);

        btn_send_rate = view.findViewById(R.id.btn_send_rate);

        mDatabase = FirebaseDatabase
                .getInstance("https://phimnew-default-rtdb.firebaseio.com")
                .getReference();

        user = FirebaseAuth.getInstance().getCurrentUser();

        if (getArguments() != null) {
            moviesID = getArguments().getString("id", "");
        }

        setStar0();
        setRatingControlsEnabled(false);
    }

    // Kiểm tra người dùng đã đánh giá phim chưa
    private void showStars() {
        if (user == null) {
            isLoading = false;
            setStar0();
            setRatingControlsEnabled(false);

            return;
        }

        if (moviesID == null || moviesID.trim().isEmpty()) {
            isLoading = false;
            setRatingControlsEnabled(false);
            showToast("Không tìm thấy thông tin phim.");

            return;
        }

        mDatabase.child("Users")
                .child(user.getUid())
                .child("stars")
                .child(moviesID)
                .get()
                .addOnCompleteListener(task -> {
                    if (!isAdded()) return;

                    isLoading = false;

                    if (!task.isSuccessful()) {
                        setRatingControlsEnabled(false);
                        showToast("Không thể kiểm tra đánh giá.");
                        return;
                    }

                    Object savedRating = task.getResult().getValue();

                    if (savedRating instanceof Number) {
                        int rating = ((Number) savedRating).intValue();

                        if (rating >= 1 && rating <= 5) {
                            STAR_COUNT = rating;
                            hasRated = true;
                            showSelectedStars(rating);
                        } else {
                            STAR_COUNT = 0;
                            hasRated = false;
                            setStar0();
                        }
                    } else {
                        STAR_COUNT = 0;
                        hasRated = false;
                        setStar0();
                    }

                    setRatingControlsEnabled(true);
                });
    }

    // Hiển thị số sao đã chọn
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

    // Bật/tắt các nút đánh giá
    private void setRatingControlsEnabled(boolean enabled) {
        boolean canRate = enabled
                && !isLoading
                && !hasRated
                && !isSubmitting
                && user != null;

        if (star_1 == null) return;

        star_1.setEnabled(canRate);
        star_2.setEnabled(canRate);
        star_3.setEnabled(canRate);
        star_4.setEnabled(canRate);
        star_5.setEnabled(canRate);

        btn_send_rate.setEnabled(canRate);
    }

    // Chọn số sao
    private void rateStar() {
        star_1.setOnClickListener(view -> selectStar(1));
        star_2.setOnClickListener(view -> selectStar(2));
        star_3.setOnClickListener(view -> selectStar(3));
        star_4.setOnClickListener(view -> selectStar(4));
        star_5.setOnClickListener(view -> selectStar(5));
    }

    private void selectStar(int rating) {
        if (hasRated || isSubmitting || isLoading || user == null) {
            return;
        }

        STAR_COUNT = rating;
        showSelectedStars(rating);
    }

    // Xử lý nút gửi đánh giá
    private void sendRateOnclick() {
        btn_send_rate.setOnClickListener(view -> {
            if (user == null) {
                showToast("Vui lòng đăng nhập để đánh giá.");
                return;
            }

            if (isLoading || isSubmitting) {
                return;
            }

            if (hasRated) {
                showToast("Bạn chỉ được đánh giá phim này một lần.");
                return;
            }

            if (STAR_COUNT < 1 || STAR_COUNT > 5) {
                showToast("Vui lòng chọn số sao trước khi gửi.");
                return;
            }

            send();
        });
    }

    // Lưu đánh giá của người dùng
    private void send() {
        if (user == null || moviesID == null || moviesID.trim().isEmpty()) {
            showToast("Không tìm thấy thông tin người dùng hoặc phim.");
            return;
        }

        isSubmitting = true;
        setRatingControlsEnabled(false);

        DatabaseReference userRatingRef = mDatabase
                .child("Users")
                .child(user.getUid())
                .child("stars")
                .child(moviesID);

        userRatingRef.runTransaction(new Transaction.Handler() {

            @NonNull
            @Override
            public Transaction.Result doTransaction(
                    @NonNull MutableData currentData
            ) {
                // Nếu đã có đánh giá thì không ghi đè
                if (currentData.getValue() != null) {
                    return Transaction.abort();
                }

                currentData.setValue(STAR_COUNT);

                return Transaction.success(currentData);
            }

            @Override
            public void onComplete(
                    DatabaseError error,
                    boolean committed,
                    DataSnapshot currentData
            ) {
                if (!isAdded()) return;

                if (error != null) {
                    isSubmitting = false;
                    setRatingControlsEnabled(true);

                    showToast("Không thể gửi đánh giá. Vui lòng thử lại.");
                    return;
                }

                if (!committed) {
                    isSubmitting = false;
                    hasRated = true;

                    Object savedRating = currentData.getValue();

                    if (savedRating instanceof Number) {
                        STAR_COUNT = ((Number) savedRating).intValue();
                        showSelectedStars(STAR_COUNT);
                    }

                    setRatingControlsEnabled(false);
                    showToast("Bạn đã đánh giá phim này rồi.");

                    return;
                }

                // Đánh dấu đã đánh giá thành công
                hasRated = true;

                setRatingControlsEnabled(false);

                // Cập nhật danh sách phim đã đánh giá
                updateRatedMovieNames();

                // Cập nhật tổng số sao và lượt đánh giá
                updateMovieRating();
            }
        });
    }

    // Cập nhật danh sách mã phim người dùng đã đánh giá
    private void updateRatedMovieNames() {
        if (user == null) return;

        DatabaseReference nameMoviesRef = mDatabase
                .child("Users")
                .child(user.getUid())
                .child("stars")
                .child("nameMovies");

        nameMoviesRef.runTransaction(new Transaction.Handler() {

            @NonNull
            @Override
            public Transaction.Result doTransaction(
                    @NonNull MutableData currentData
            ) {
                String currentNames = currentData.getValue(String.class);

                StringBuilder result = new StringBuilder();
                boolean alreadyExists = false;

                if (currentNames != null && !currentNames.trim().isEmpty()) {
                    String[] movieIDs = currentNames.split(",");

                    for (String item : movieIDs) {
                        String id = item.trim();

                        if (id.isEmpty()) continue;

                        if (id.equals(moviesID)) {
                            alreadyExists = true;
                        }

                        result.append(id).append(",");
                    }
                }

                if (!alreadyExists) {
                    result.append(moviesID).append(",");
                }

                currentData.setValue(result.toString());

                return Transaction.success(currentData);
            }

            @Override
            public void onComplete(
                    DatabaseError error,
                    boolean committed,
                    DataSnapshot currentData
            ) {
                if (error != null && isAdded()) {
                    showToast("Không thể cập nhật danh sách phim đã đánh giá.");
                }
            }
        });
    }

    // Cập nhật tổng số sao và tổng lượt đánh giá của phim
    private void updateMovieRating() {
        DatabaseReference movieStarsRef = mDatabase
                .child("Movies")
                .child(moviesID)
                .child("stars");

        movieStarsRef.runTransaction(new Transaction.Handler() {

            @NonNull
            @Override
            public Transaction.Result doTransaction(
                    @NonNull MutableData currentData
            ) {
                Object savedStarTotal = currentData.child("star").getValue();
                Object savedRatingCount = currentData.child("total_rating").getValue();

                int starTotal = savedStarTotal instanceof Number
                        ? ((Number) savedStarTotal).intValue()
                        : 0;

                int ratingCount = savedRatingCount instanceof Number
                        ? ((Number) savedRatingCount).intValue()
                        : 0;

                currentData.child("star").setValue(starTotal + STAR_COUNT);
                currentData.child("total_rating").setValue(ratingCount + 1);

                return Transaction.success(currentData);
            }

            @Override
            public void onComplete(
                    DatabaseError error,
                    boolean committed,
                    DataSnapshot currentData
            ) {
                if (!isAdded()) return;

                isSubmitting = false;
                setRatingControlsEnabled(false);

                if (error == null && committed) {
                    showToast("Đã gửi đánh giá thành công!");
                } else {
                    showToast(
                            "Đánh giá đã được lưu nhưng chưa cập nhật được tổng điểm."
                    );
                }
            }
        });
    }

    private void showToast(String message) {
        if (isAdded()) {
            Toast.makeText(
                    requireContext(),
                    message,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Hiển thị 5 sao
    private void setStar5() {
        star_1.setBackgroundResource(R.drawable.ic_round_star_24);
        star_2.setBackgroundResource(R.drawable.ic_round_star_24);
        star_3.setBackgroundResource(R.drawable.ic_round_star_24);
        star_4.setBackgroundResource(R.drawable.ic_round_star_24);
        star_5.setBackgroundResource(R.drawable.ic_round_star_24);
    }

    // Hiển thị 4 sao
    private void setStar4() {
        star_1.setBackgroundResource(R.drawable.ic_round_star_24);
        star_2.setBackgroundResource(R.drawable.ic_round_star_24);
        star_3.setBackgroundResource(R.drawable.ic_round_star_24);
        star_4.setBackgroundResource(R.drawable.ic_round_star_24);
        star_5.setBackgroundResource(R.drawable.ic_round_star_border_24);
    }

    // Hiển thị 3 sao
    private void setStar3() {
        star_1.setBackgroundResource(R.drawable.ic_round_star_24);
        star_2.setBackgroundResource(R.drawable.ic_round_star_24);
        star_3.setBackgroundResource(R.drawable.ic_round_star_24);
        star_4.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_5.setBackgroundResource(R.drawable.ic_round_star_border_24);
    }

    // Hiển thị 2 sao
    private void setStar2() {
        star_1.setBackgroundResource(R.drawable.ic_round_star_24);
        star_2.setBackgroundResource(R.drawable.ic_round_star_24);
        star_3.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_4.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_5.setBackgroundResource(R.drawable.ic_round_star_border_24);
    }

    // Hiển thị 1 sao
    private void setStar1() {
        star_1.setBackgroundResource(R.drawable.ic_round_star_24);
        star_2.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_3.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_4.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_5.setBackgroundResource(R.drawable.ic_round_star_border_24);
    }

    // Bỏ chọn sao
    private void setStar0() {
        star_1.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_2.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_3.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_4.setBackgroundResource(R.drawable.ic_round_star_border_24);
        star_5.setBackgroundResource(R.drawable.ic_round_star_border_24);
    }
}
