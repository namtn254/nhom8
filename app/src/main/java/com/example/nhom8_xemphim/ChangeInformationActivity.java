
package com.example.nhom8_xemphim;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ChangeInformationActivity extends AppCompatActivity {

    private ProgressDialog progressDialog;

    private ImageView Btn_change_information_back;
    private ImageView Btn_save_information;

    private EditText Edittext_change_infor_birthday;
    private EditText Edittext_change_infor_name;
    private EditText Edittext_change_infor_email;

    private FirebaseUser user;
    private DatabaseReference mDatabase;

    private CardView cardView_avatar;
    private ImageView imageView_avatar;

    private String userId;

    private Uri ImageUri;

    private StorageReference storageRef;

    private final Calendar myCalendar = Calendar.getInstance();

    private static final String DATABASE_URL =
            "https://phimnew-default-rtdb.firebaseio.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_information);

        initUi();

        if (user == null) {
            Toast.makeText(
                    this,
                    "Vui lòng đăng nhập lại!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        userId = user.getUid();

        getUserInfor();

        btnBackOnclick();
        btnSaveOnClick();
        btnCardViewAvatarOnClick();
        pickDate();
    }

    // Ánh xạ giao diện và khởi tạo Firebase
    private void initUi() {

        Btn_change_information_back =
                findViewById(R.id.btn_change_information_back);

        Btn_save_information =
                findViewById(R.id.btn_save_information);

        Edittext_change_infor_birthday =
                findViewById(R.id.edittext_change_infor_birthday);

        Edittext_change_infor_name =
                findViewById(R.id.edittext_change_infor_name);

        Edittext_change_infor_email =
                findViewById(R.id.edittext_change_infor_email);

        cardView_avatar =
                findViewById(R.id.cardView_avatar);

        imageView_avatar =
                findViewById(R.id.imageView_avatar);

        user = FirebaseAuth.getInstance().getCurrentUser();

        mDatabase = FirebaseDatabase
                .getInstance(DATABASE_URL)
                .getReference("Users");

        storageRef = FirebaseStorage
                .getInstance()
                .getReference()
                .child("UsersAvatar");

        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
    }

    // Nút quay lại
    private void btnBackOnclick() {

        Btn_change_information_back.setOnClickListener(view -> {
            finish();
        });
    }

    // Chọn ảnh đại diện
    private void btnCardViewAvatarOnClick() {

        cardView_avatar.setOnClickListener(view -> {
            imageChooser();
        });
    }

    private void imageChooser() {

        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);

        startActivityForResult(
                Intent.createChooser(intent, "Chọn ảnh đại diện"),
                200
        );
    }

    // Nhận ảnh được chọn từ thư viện
    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 200
                && resultCode == RESULT_OK
                && data != null
                && data.getData() != null) {

            ImageUri = data.getData();

            imageView_avatar.setImageURI(ImageUri);
        }
    }

    // Nút lưu thông tin
    private void btnSaveOnClick() {

        Btn_save_information.setOnClickListener(view -> {
            updateUserProfile();
        });
    }

    // Kiểm tra dữ liệu và bắt đầu cập nhật
    private void updateUserProfile() {

        if (user == null) {
            Toast.makeText(
                    this,
                    "Phiên đăng nhập đã hết hạn!",
                    Toast.LENGTH_SHORT
            ).show();
            finish();
            return;
        }

        String emailUpdate =
                Edittext_change_infor_email.getText().toString().trim();

        String nameUpdate =
                Edittext_change_infor_name.getText().toString().trim();

        String birthdayUpdate =
                Edittext_change_infor_birthday.getText().toString().trim();

        // Kiểm tra họ tên
        if (nameUpdate.isEmpty()) {
            Edittext_change_infor_name.setError(
                    "Vui lòng nhập họ tên!"
            );
            Edittext_change_infor_name.requestFocus();
            return;
        }

        // Kiểm tra email
        if (emailUpdate.isEmpty()) {
            Edittext_change_infor_email.setError(
                    "Vui lòng nhập email!"
            );
            Edittext_change_infor_email.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(emailUpdate).matches()) {
            Edittext_change_infor_email.setError(
                    "Email không hợp lệ!"
            );
            Edittext_change_infor_email.requestFocus();
            return;
        }

        // Kiểm tra ngày sinh
        if (birthdayUpdate.isEmpty()) {
            Edittext_change_infor_birthday.setError(
                    "Vui lòng chọn ngày sinh!"
            );
            return;
        }

        progressDialog.setMessage("Đang cập nhật thông tin...");
        progressDialog.show();

        // Nếu email thay đổi thì cập nhật Firebase Authentication trước
        String currentEmail = user.getEmail();

        if (currentEmail != null
                && !currentEmail.equalsIgnoreCase(emailUpdate)) {

            user.updateEmail(emailUpdate)
                    .addOnCompleteListener(task -> {

                        if (task.isSuccessful()) {
                            saveProfileToDatabase(
                                    nameUpdate,
                                    emailUpdate,
                                    birthdayUpdate
                            );
                        } else {
                            dismissProgress();

                            Toast.makeText(
                                    this,
                                    "Không thể đổi email. "
                                            + "Có thể bạn cần đăng nhập lại "
                                            + "để xác thực tài khoản.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    });

        } else {

            saveProfileToDatabase(
                    nameUpdate,
                    emailUpdate,
                    birthdayUpdate
            );
        }
    }

    // Lưu thông tin lên Firebase Realtime Database
    private void saveProfileToDatabase(
            String name,
            String email,
            String birthday
    ) {

        // Nếu người dùng không chọn ảnh mới
        if (ImageUri == null) {
            updateDatabase(name, email, birthday, null);
            return;
        }

        // Nếu có chọn ảnh mới thì tải lên Firebase Storage
        StorageReference avatarRef = storageRef
                .child(userId)
                .child("avatar");

        avatarRef.putFile(ImageUri)
                .addOnSuccessListener(taskSnapshot -> {

                    // Lấy đường dẫn ảnh sau khi upload thành công
                    avatarRef.getDownloadUrl()
                            .addOnSuccessListener(uri -> {

                                String avatarUrl = uri.toString();

                                updateDatabase(
                                        name,
                                        email,
                                        birthday,
                                        avatarUrl
                                );
                            })
                            .addOnFailureListener(e -> {

                                dismissProgress();

                                Toast.makeText(
                                        this,
                                        "Không lấy được đường dẫn ảnh!",
                                        Toast.LENGTH_SHORT
                                ).show();
                            });
                })
                .addOnFailureListener(e -> {

                    dismissProgress();

                    Toast.makeText(
                            this,
                            "Tải ảnh lên thất bại: " + e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // Cập nhật dữ liệu người dùng trong Realtime Database
    private void updateDatabase(
            String name,
            String email,
            String birthday,
            String avatarUrl
    ) {

        Map<String, Object> updates = new HashMap<>();

        updates.put("name", name);
        updates.put("email", email);
        updates.put("birthday", birthday);

        // Chỉ cập nhật avatar nếu người dùng chọn ảnh mới
        if (avatarUrl != null) {
            updates.put("avatar", avatarUrl);
        }

        mDatabase.child(userId)
                .updateChildren(updates)
                .addOnCompleteListener(task -> {

                    dismissProgress();

                    if (task.isSuccessful()) {

                        Toast.makeText(
                                this,
                                "Cập nhật thông tin thành công!",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();

                    } else {

                        Toast.makeText(
                                this,
                                "Cập nhật thông tin thất bại!",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }

    // Lấy thông tin người dùng từ Firebase
    private void getUserInfor() {

        progressDialog.setMessage("Đang tải thông tin...");
        progressDialog.show();

        mDatabase.child(userId)
                .get()
                .addOnCompleteListener(task -> {

                    dismissProgress();

                    if (task.isSuccessful()
                            && task.getResult() != null
                            && task.getResult().exists()) {

                        String name = task.getResult()
                                .child("name")
                                .getValue(String.class);

                        String email = task.getResult()
                                .child("email")
                                .getValue(String.class);

                        String birthday = task.getResult()
                                .child("birthday")
                                .getValue(String.class);

                        String avatar = task.getResult()
                                .child("avatar")
                                .getValue(String.class);

                        Edittext_change_infor_name.setText(
                                name != null ? name : ""
                        );

                        Edittext_change_infor_email.setText(
                                email != null ? email : ""
                        );

                        Edittext_change_infor_birthday.setText(
                                birthday != null ? birthday : ""
                        );

                        // Hiển thị ảnh đại diện
                        imageView_avatar.setImageResource(
                                R.drawable.pngtree
                        );

                        if (avatar != null && !avatar.trim().isEmpty()) {

                            Glide.with(this)
                                    .load(avatar)
                                    .into(imageView_avatar);
                        }

                        // Cập nhật Calendar theo ngày sinh hiện tại
                        if (birthday != null && !birthday.isEmpty()) {
                            try {
                                java.text.SimpleDateFormat format =
                                        new java.text.SimpleDateFormat(
                                                "dd/MM/yyyy",
                                                Locale.getDefault()
                                        );

                                java.util.Date date = format.parse(birthday);

                                if (date != null) {
                                    myCalendar.setTime(date);
                                }

                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }

                    } else {

                        Toast.makeText(
                                this,
                                "Không thể tìm thấy thông tin tài khoản!",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }

    // Chọn ngày sinh
    public void pickDate() {

        Edittext_change_infor_birthday.setOnClickListener(view -> {

            DatePickerDialog datePickerDialog =
                    new DatePickerDialog(
                            ChangeInformationActivity.this,
                            (DatePicker datePicker, int year, int month, int day) -> {

                                myCalendar.set(Calendar.YEAR, year);
                                myCalendar.set(Calendar.MONTH, month);
                                myCalendar.set(Calendar.DAY_OF_MONTH, day);

                                updateLabel();
                            },
                            myCalendar.get(Calendar.YEAR),
                            myCalendar.get(Calendar.MONTH),
                            myCalendar.get(Calendar.DAY_OF_MONTH)
                    );

            // Không cho chọn ngày trong tương lai
            datePickerDialog.getDatePicker().setMaxDate(
                    System.currentTimeMillis()
            );

            datePickerDialog.show();
        });
    }

    // Hiển thị ngày sinh theo định dạng dd/MM/yyyy
    private void updateLabel() {

        String myFormat = "dd/MM/yyyy";

        SimpleDateFormat dateFormat =
                new SimpleDateFormat(myFormat, Locale.getDefault());

        Edittext_change_infor_birthday.setText(
                dateFormat.format(myCalendar.getTime())
        );
    }

    // Đóng ProgressDialog
    private void dismissProgress() {

        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    @Override
    protected void onDestroy() {

        dismissProgress();

        super.onDestroy();
    }
}
