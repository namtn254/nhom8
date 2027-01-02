
package com.example.nhom8_xemphim;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {

    private TextView Tv_login;
    private Button Btn_register;

    private EditText Edt_email;
    private EditText Edt_password;
    private EditText Edt_confirm_password;
    private EditText Edt_register_user_birthday;
    private EditText Edt_register_user_name;

    private TextInputLayout tiplayout_email;
    private TextInputLayout tiplayout_pass;
    private TextInputLayout tiplayout_confirm_pass;
    private TextInputLayout tiplayout_register_user_name;
    private TextInputLayout tiplayout_register_user_birthday;

    private CheckBox Cb_register_confirm;

    private FirebaseAuth mAuth;
    private DatabaseReference mDatabase;

    private ProgressDialog progressDialog;

    private final Calendar myCalendar = Calendar.getInstance();

    // UID của tài khoản vừa tạo nhưng chưa lưu được hồ sơ
    private String pendingUserId = null;

    private boolean isRegistering = false;

    private static final String KEY_PENDING_USER_ID =
            "pending_user_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        if (savedInstanceState != null) {
            pendingUserId = savedInstanceState.getString(
                    KEY_PENDING_USER_ID
            );
        }

        initUi();
        pickDate();
        initListener();
    }

    // Ánh xạ giao diện và khởi tạo Firebase
    private void initUi() {

        Tv_login = findViewById(R.id.tv_login);
        Btn_register = findViewById(R.id.btn_register);

        Edt_email = findViewById(R.id.edittext_register_email);
        Edt_password = findViewById(R.id.edittext_register_password);
        Edt_confirm_password = findViewById(
                R.id.edittext_register_confirm_password
        );

        Edt_register_user_birthday = findViewById(
                R.id.edittext_register_user_birthday
        );

        Edt_register_user_name = findViewById(
                R.id.edittext_register_user_name
        );

        Cb_register_confirm = findViewById(
                R.id.cb_register_confirm
        );

        tiplayout_email = findViewById(
                R.id.tiplayout_register_email
        );

        tiplayout_pass = findViewById(
                R.id.tiplayout_register_password
        );

        tiplayout_confirm_pass = findViewById(
                R.id.tiplayout_register_confirm_password
        );

        tiplayout_register_user_name = findViewById(
                R.id.tiplayout_register_user_name
        );

        tiplayout_register_user_birthday = findViewById(
                R.id.tiplayout_register_user_birthday
        );

        mAuth = FirebaseAuth.getInstance();

        mDatabase = FirebaseDatabase
                .getInstance(
                        "https://phimnew-default-rtdb.firebaseio.com"
                )
                .getReference();

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Đang tạo tài khoản...");
        progressDialog.setCancelable(false);
    }

    // Khởi tạo sự kiện
    private void initListener() {

        Tv_login.setOnClickListener(view -> {
            startActivity(
                    new Intent(
                            RegisterActivity.this,
                            LoginActivity.class
                    )
            );

            finish();
        });

        Btn_register.setOnClickListener(view -> {
            validateAndRegister();
        });
    }

    // Kiểm tra dữ liệu đăng ký
    private void validateAndRegister() {

        if (isRegistering) {
            return;
        }

        String name = Edt_register_user_name
                .getText().toString().trim();

        String birthday = Edt_register_user_birthday
                .getText().toString().trim();

        String email = Edt_email
                .getText().toString().trim();

        // Không trim mật khẩu
        String password = Edt_password
                .getText().toString();

        String confirmPassword = Edt_confirm_password
                .getText().toString();

        boolean isValid = true;

        // Kiểm tra họ tên
        if (name.isEmpty()) {

            tiplayout_register_user_name.setError(
                    getString(R.string.error_not_be_empty)
            );

            isValid = false;

        } else {

            tiplayout_register_user_name.setError(null);
        }

        // Kiểm tra ngày sinh
        if (birthday.isEmpty()) {

            tiplayout_register_user_birthday.setError(
                    getString(R.string.error_not_be_empty)
            );

            isValid = false;

        } else {

            tiplayout_register_user_birthday.setError(null);
        }

        // Kiểm tra email
        if (email.isEmpty()) {

            tiplayout_email.setError(
                    getString(R.string.error_not_be_empty)
            );

            isValid = false;

        } else if (!Patterns.EMAIL_ADDRESS
                .matcher(email).matches()) {

            tiplayout_email.setError(
                    getString(R.string.error_email_1)
            );

            isValid = false;

        } else {

            tiplayout_email.setError(null);
        }

        // Kiểm tra mật khẩu
        if (password.isEmpty()) {

            tiplayout_pass.setError(
                    getString(R.string.error_not_be_empty)
            );

            isValid = false;

        } else if (password.length() < 6) {

            tiplayout_pass.setError(
                    getString(R.string.error_password_more_chr)
            );

            isValid = false;

        } else if (password.length() > 20) {

            tiplayout_pass.setError(
                    "Mật khẩu không được vượt quá 20 ký tự."
            );

            isValid = false;

        } else {

            tiplayout_pass.setError(null);
        }

        // Kiểm tra xác nhận mật khẩu
        if (confirmPassword.isEmpty()) {

            tiplayout_confirm_pass.setError(
                    getString(R.string.error_not_be_empty)
            );

            isValid = false;

        } else if (!password.equals(confirmPassword)) {

            tiplayout_confirm_pass.setError(
                    getString(R.string.error_password_1)
            );

            isValid = false;

        } else {

            tiplayout_confirm_pass.setError(null);
        }

        // Kiểm tra điều khoản
        if (!Cb_register_confirm.isChecked()) {

            Toast.makeText(
                    this,
                    R.string.error_agree,
                    Toast.LENGTH_LONG
            ).show();

            isValid = false;
        }

        // Dừng nếu dữ liệu không hợp lệ
        if (!isValid) {
            return;
        }

        // Nếu tài khoản đã được tạo nhưng chưa lưu hồ sơ
        // thì thử lưu lại bằng UID đã ghi nhớ
        if (pendingUserId != null) {

            FirebaseUser currentUser = mAuth.getCurrentUser();

            if (currentUser != null
                    && pendingUserId.equals(currentUser.getUid())) {

                isRegistering = true;
                Btn_register.setEnabled(false);

                progressDialog.setMessage(
                        "Đang lưu lại thông tin..."
                );

                progressDialog.show();

                writeNewUser(
                        pendingUserId,
                        name,
                        email,
                        birthday
                );

            } else {

                pendingUserId = null;

                Toast.makeText(
                        this,
                        "Phiên đăng ký trước không còn hợp lệ. "
                                + "Vui lòng đăng nhập để kiểm tra tài khoản.",
                        Toast.LENGTH_LONG
                ).show();
            }

        } else {

            createAccount(email, password, name, birthday);
        }
    }

    // Tạo tài khoản Firebase Authentication
    private void createAccount(
            String email,
            String password,
            String name,
            String birthday
    ) {

        isRegistering = true;
        Btn_register.setEnabled(false);

        progressDialog.setMessage("Đang tạo tài khoản...");
        progressDialog.show();

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser firebaseUser =
                                mAuth.getCurrentUser();

                        if (firebaseUser == null) {

                            finishLoading();

                            Toast.makeText(
                                    this,
                                    "Không lấy được thông tin tài khoản.",
                                    Toast.LENGTH_LONG
                            ).show();

                            return;
                        }

                        // Ghi nhớ UID để có thể thử lưu hồ sơ lại
                        pendingUserId = firebaseUser.getUid();

                        writeNewUser(
                                pendingUserId,
                                name,
                                email,
                                birthday
                        );

                    } else {

                        finishLoading();

                        String errorMessage =
                                task.getException() != null
                                        ? task.getException().getMessage()
                                        : "Đăng ký thất bại.";

                        Toast.makeText(
                                this,
                                errorMessage,
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    // Lưu thông tin người dùng vào Realtime Database
    private void writeNewUser(
            String userId,
            String name,
            String email,
            String birthday
    ) {

        SimpleDateFormat dateFormat =
                new SimpleDateFormat(
                        "dd/MM/yyyy",
                        Locale.getDefault()
                );

        String joinDate = dateFormat.format(
                Calendar.getInstance().getTime()
        );

        int admin = 0;

        String avatar =
                "https://firebasestorage.googleapis.com/v0/b/realphim-9e426.appspot.com/o/UsersAvatar%2FDefaulstAvatar%2Fpngtree.jpg?alt=media&token=bda859a2-a185-4e5e-b9cb-cd7a7c2589f3";

        User user = new User(
                name,
                email,
                birthday,
                joinDate,
                admin,
                avatar
        );

        mDatabase.child("Users")
                .child(userId)
                .setValue(user)
                .addOnCompleteListener(task -> {

                    finishLoading();

                    if (task.isSuccessful()) {

                        // Đã lưu hồ sơ thành công
                        pendingUserId = null;

                        Toast.makeText(
                                this,
                                R.string.toast_register_succes,
                                Toast.LENGTH_LONG
                        ).show();

                        // Đăng xuất tài khoản vừa tạo
                        mAuth.signOut();

                        // Chuyển về màn hình đăng nhập
                        Intent intent = new Intent(
                                RegisterActivity.this,
                                LoginActivity.class
                        );

                        intent.addFlags(
                                Intent.FLAG_ACTIVITY_CLEAR_TOP
                                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
                        );

                        startActivity(intent);
                        finish();

                    } else {

                        String errorMessage =
                                task.getException() != null
                                        ? task.getException().getMessage()
                                        : "Không thể lưu thông tin người dùng.";

                        Toast.makeText(
                                this,
                                "Tài khoản đã được tạo nhưng lưu hồ sơ thất bại: "
                                        + errorMessage
                                        + ". Hãy kiểm tra kết nối và nhấn "
                                        + "Đăng ký lại để thử lưu hồ sơ.",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    // Mở DatePicker chọn ngày sinh
    private void pickDate() {

        Edt_register_user_birthday.setOnClickListener(view -> {

            DatePickerDialog datePickerDialog =
                    new DatePickerDialog(
                            RegisterActivity.this,

                            new DatePickerDialog.OnDateSetListener() {

                                @Override
                                public void onDateSet(
                                        DatePicker view,
                                        int year,
                                        int month,
                                        int day
                                ) {

                                    myCalendar.set(
                                            Calendar.YEAR,
                                            year
                                    );

                                    myCalendar.set(
                                            Calendar.MONTH,
                                            month
                                    );

                                    myCalendar.set(
                                            Calendar.DAY_OF_MONTH,
                                            day
                                    );

                                    updateLabel();
                                }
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

        SimpleDateFormat dateFormat =
                new SimpleDateFormat(
                        "dd/MM/yyyy",
                        Locale.getDefault()
                );

        Edt_register_user_birthday.setText(
                dateFormat.format(myCalendar.getTime())
        );

        tiplayout_register_user_birthday.setError(null);
    }

    // Kết thúc trạng thái đăng ký
    private void finishLoading() {

        isRegistering = false;

        Btn_register.setEnabled(true);

        if (progressDialog != null
                && progressDialog.isShowing()) {

            progressDialog.dismiss();
        }
    }

    // Lưu trạng thái khi Activity được tạo lại
    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putString(
                KEY_PENDING_USER_ID,
                pendingUserId
        );

        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {

        if (progressDialog != null
                && progressDialog.isShowing()) {

            progressDialog.dismiss();
        }

        super.onDestroy();
    }
}
