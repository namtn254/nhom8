
package com.example.nhom8_xemphim.Fragment;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.nhom8_xemphim.ChangeInformationActivity;
import com.example.nhom8_xemphim.LoginActivity;
import com.example.nhom8_xemphim.MoviesActivity;
import com.example.nhom8_xemphim.R;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class UserProfileFragment extends Fragment {

    private Button btnLogout;

    private CardView listFavourite;
    private CardView listComments;
    private CardView listStars;

    private TextView tvUserName;
    private TextView tvUserId;
    private TextView tvUserEmail;
    private TextView tvUserBirthday;
    private TextView tvUserJoinDate;

    private ImageView btnChangeInformation;
    private ImageView imageView;

    private DatabaseReference mDatabase;
    private FirebaseAuth mAuth;

    private ProgressDialog progressDialog;

    private String userId;

    private static final String DATABASE_URL =
            "https://phimnew-default-rtdb.firebaseio.com";

    public UserProfileFragment() {
        // Constructor mặc định
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {

        View view = inflater.inflate(
                R.layout.fragment_user_profile,
                container,
                false
        );

        initUi(view);
        initFirebase();
        initProgressDialog();
        setClickEvents();

        return view;
    }

    // Ánh xạ giao diện
    private void initUi(View view) {

        btnLogout = view.findViewById(R.id.btn_logout);

        btnChangeInformation =
                view.findViewById(R.id.btn_change_information);

        tvUserName =
                view.findViewById(R.id.texview_user_name);

        tvUserEmail =
                view.findViewById(R.id.texview_user_email);

        tvUserId =
                view.findViewById(R.id.texview_user_id);

        tvUserBirthday =
                view.findViewById(R.id.texview_user_birthday);

        tvUserJoinDate =
                view.findViewById(R.id.texview_user_joindate);

        listFavourite =
                view.findViewById(R.id.list_favourite);

        listComments =
                view.findViewById(R.id.list_comments);

        listStars =
                view.findViewById(R.id.list_stars);

        imageView =
                view.findViewById(R.id.imageView);
    }

    // Khởi tạo Firebase
    private void initFirebase() {

        mAuth = FirebaseAuth.getInstance();

        mDatabase = FirebaseDatabase
                .getInstance(DATABASE_URL)
                .getReference("Users");
    }

    // Khởi tạo ProgressDialog
    private void initProgressDialog() {

        progressDialog = new ProgressDialog(requireContext());

        progressDialog.setMessage("Đang tải thông tin...");
        progressDialog.setCancelable(false);
    }

    // Gắn sự kiện cho các nút
    private void setClickEvents() {

        btnChangeInformation.setOnClickListener(view -> {

            if (!isAdded()) return;

            Intent intent = new Intent(
                    requireActivity(),
                    ChangeInformationActivity.class
            );

            startActivity(intent);
        });

        listFavourite.setOnClickListener(view ->
                openMoviesActivity("Danh sách phim yêu thích")
        );

        listComments.setOnClickListener(view ->
                openMoviesActivity("Danh sách phim đã bình luận")
        );

        listStars.setOnClickListener(view ->
                openMoviesActivity("Danh sách phim đã đánh giá")
        );

        btnLogout.setOnClickListener(view -> logout());
    }

    // Tải lại thông tin khi quay lại Fragment
    @Override
    public void onResume() {
        super.onResume();

        if (!isAdded()) return;

        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            goToLogin();
            return;
        }

        userId = user.getUid();

        getUserInfor();
    }

    // Đọc thông tin người dùng từ Firebase
    private void getUserInfor() {

        if (!isAdded() || getView() == null || userId == null) {
            return;
        }

        if (progressDialog != null && !progressDialog.isShowing()) {
            progressDialog.show();
        }

        mDatabase.child(userId)
                .get()
                .addOnCompleteListener(task -> {

                    if (!isAdded() || getView() == null) {
                        dismissProgress();
                        return;
                    }

                    dismissProgress();

                    if (!task.isSuccessful()) {
                        showToast("Không thể tải thông tin tài khoản!");
                        return;
                    }

                    DataSnapshot snapshot = task.getResult();

                    if (snapshot == null || !snapshot.exists()) {
                        showToast("Không tìm thấy thông tin tài khoản!");
                        return;
                    }

                    displayUserInformation(snapshot);
                });
    }

    // Hiển thị thông tin người dùng
    private void displayUserInformation(DataSnapshot snapshot) {

        String name = snapshot.child("name").getValue(String.class);
        String email = snapshot.child("email").getValue(String.class);
        String birthday = snapshot.child("birthday").getValue(String.class);
        String joinDate = snapshot.child("joindate").getValue(String.class);
        String avatar = snapshot.child("avatar").getValue(String.class);

        tvUserName.setText(getDisplayValue(name));
        tvUserId.setText(userId);
        tvUserEmail.setText(getDisplayValue(email));
        tvUserBirthday.setText(getDisplayValue(birthday));
        tvUserJoinDate.setText(getDisplayValue(joinDate));

        loadAvatar(avatar);
    }

    // Tránh hiển thị null trên giao diện
    private String getDisplayValue(String value) {

        if (value == null
                || value.trim().isEmpty()
                || "null".equalsIgnoreCase(value.trim())) {

            return "Chưa cập nhật";
        }

        return value.trim();
    }

    // Tải ảnh đại diện
    private void loadAvatar(String avatar) {

        if (!isAdded() || imageView == null) {
            return;
        }

        // Hiển thị ảnh mặc định trước
        imageView.setImageResource(R.drawable.pngtree);

        // Không tải nếu Firebase chưa có đường dẫn ảnh
        if (avatar == null || avatar.trim().isEmpty()
                || "null".equalsIgnoreCase(avatar.trim())) {
            return;
        }

        // Tải ảnh từ đường dẫn Firebase
        Glide.with(this)
                .load(avatar.trim())
                .into(imageView);
    }

    // Mở MoviesActivity
    private void openMoviesActivity(String title) {

        if (!isAdded() || userId == null) {
            showToast("Không tìm thấy tài khoản người dùng!");
            return;
        }

        Intent intent = new Intent(
                requireActivity(),
                MoviesActivity.class
        );

        intent.putExtra("id", title);
        intent.putExtra("userID", userId);

        startActivity(intent);
    }

    // Đăng xuất
    private void logout() {

        if (mAuth.getCurrentUser() == null) {
            goToLogin();
            return;
        }

        dismissProgress();

        mAuth.signOut();

        showToast("Đăng xuất thành công!");

        goToLogin();
    }

    // Chuyển về màn hình đăng nhập
    private void goToLogin() {

        if (!isAdded()) return;

        Intent intent = new Intent(
                requireActivity(),
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
    }

    // Hiển thị Toast
    private void showToast(String message) {

        if (isAdded() && getContext() != null) {

            Toast.makeText(
                    requireContext(),
                    message,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Đóng ProgressDialog
    private void dismissProgress() {

        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    @Override
    public void onDestroyView() {

        dismissProgress();

        super.onDestroyView();
    }

    @Override
    public void onDestroy() {

        dismissProgress();

        super.onDestroy();
    }
}
