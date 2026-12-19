
package com.example.nhom8_xemphim.Fragment;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.nhom8_xemphim.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CommentsFragment extends Fragment {

    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    private EditText editText_comment;
    private LinearLayout layout_set_comments;
    private TextView textView_comments_count;
    private Button btn_send_comment;

    private String moviesID;
    private FirebaseUser user;
    private DatabaseReference mDatabase;

    private boolean isSending = false;

    public CommentsFragment() {
        // Constructor mặc định
    }

    public static CommentsFragment newInstance(String param1, String param2) {

        CommentsFragment fragment = new CommentsFragment();

        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);

        fragment.setArguments(args);

        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {

        View view = inflater.inflate(
                R.layout.fragment_comments,
                container,
                false
        );

        initUi(view);
        showComments();
        btnSendCommentOnClick();

        return view;
    }

    // Khởi tạo giao diện và Firebase
    private void initUi(View view) {

        editText_comment =
                view.findViewById(R.id.editText_comment);

        layout_set_comments =
                view.findViewById(R.id.layout_set_comments);

        btn_send_comment =
                view.findViewById(R.id.btn_send_comment);

        textView_comments_count =
                view.findViewById(R.id.textView_comments_count);

        mDatabase = FirebaseDatabase
                .getInstance("https://phimnew-default-rtdb.firebaseio.com")
                .getReference();

        user = FirebaseAuth.getInstance().getCurrentUser();

        if (getArguments() != null) {
            moviesID = getArguments().getString("id", "");
        }
    }

    // Hiển thị danh sách bình luận
    private void showComments() {

        if (!isAdded()
                || moviesID == null
                || moviesID.trim().isEmpty()) {
            return;
        }

        layout_set_comments.removeAllViews();
        textView_comments_count.setText("Đang tải bình luận...");

        mDatabase.child("Movies")
                .child(moviesID)
                .child("comments")
                .addListenerForSingleValueEvent(new ValueEventListener() {

                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        if (!isAdded()) return;

                        layout_set_comments.removeAllViews();

                        int count = (int) snapshot.getChildrenCount();

                        textView_comments_count.setText(
                                count + " bình luận"
                        );

                        if (!snapshot.exists()) {

                            TextView emptyView =
                                    new TextView(requireContext());

                            emptyView.setText("Chưa có bình luận nào.");
                            emptyView.setTextColor(Color.LTGRAY);
                            emptyView.setTextSize(14);
                            emptyView.setGravity(Gravity.CENTER);

                            emptyView.setPadding(
                                    0,
                                    dpToPx(20),
                                    0,
                                    dpToPx(20)
                            );

                            layout_set_comments.addView(emptyView);

                            return;
                        }

                        for (DataSnapshot commentSnapshot :
                                snapshot.getChildren()) {

                            String comment = commentSnapshot
                                    .child("comment")
                                    .getValue(String.class);

                            String userID = commentSnapshot
                                    .child("userID")
                                    .getValue(String.class);

                            String time = commentSnapshot
                                    .child("time")
                                    .getValue(String.class);

                            if (comment == null || userID == null) {
                                continue;
                            }

                            loadCommentUser(userID, comment, time);
                        }
                    }

                    @Override
                    public void onCancelled(
                            @NonNull DatabaseError error
                    ) {

                        if (!isAdded()) return;

                        textView_comments_count.setText(
                                "Không thể tải bình luận."
                        );

                        Toast.makeText(
                                requireContext(),
                                "Lỗi tải bình luận: " + error.getMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }

    // Lấy thông tin người bình luận
    private void loadCommentUser(
            String userID,
            String comment,
            String time
    ) {

        mDatabase.child("Users")
                .child(userID)
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (!isAdded()) return;

                    String name = snapshot.child("name")
                            .getValue(String.class);

                    String avatar = snapshot.child("avatar")
                            .getValue(String.class);

                    if (name == null || name.trim().isEmpty()) {
                        name = "Người dùng";
                    }

                    setLayoutComment(name, time, comment, avatar);
                })
                .addOnFailureListener(error -> {

                    if (!isAdded()) return;

                    setLayoutComment(
                            "Người dùng",
                            time,
                            comment,
                            null
                    );
                });
    }

    // Tạo giao diện từng bình luận
    private void setLayoutComment(
            String userName,
            String time,
            String comment,
            String avatarLink
    ) {

        if (!isAdded()) return;

        Context context = requireContext();

        LinearLayout parent3 = new LinearLayout(context);
        parent3.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams parent3Params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        parent3Params.setMargins(
                dpToPx(10),
                0,
                dpToPx(10),
                dpToPx(16)
        );

        parent3.setLayoutParams(parent3Params);

        LinearLayout parent = new LinearLayout(context);
        parent.setOrientation(LinearLayout.HORIZONTAL);
        parent.setGravity(Gravity.CENTER_VERTICAL);

        parent.setLayoutParams(
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                )
        );

        // Ảnh đại diện
        ImageView imageView = new ImageView(context);

        LinearLayout.LayoutParams imageParams =
                new LinearLayout.LayoutParams(
                        dpToPx(50),
                        dpToPx(50)
                );

        imageParams.setMargins(0, 0, dpToPx(10), 0);

        imageView.setLayoutParams(imageParams);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

        // Hiển thị avatar mặc định
        imageView.setImageResource(R.drawable.pngtree);

        // Nếu có URL avatar thì tải ảnh bằng Glide
        // Không sử dụng placeholder() hoặc error()
        if (avatarLink != null && !avatarLink.trim().isEmpty()) {

            Glide.with(this)
                    .load(avatarLink)
                    .into(imageView);
        }

        // Khu vực nội dung
        LinearLayout contentLayout = new LinearLayout(context);

        contentLayout.setOrientation(LinearLayout.VERTICAL);

        contentLayout.setLayoutParams(
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                )
        );

        // Tên người dùng và thời gian
        LinearLayout titleLayout = new LinearLayout(context);

        titleLayout.setOrientation(LinearLayout.HORIZONTAL);
        titleLayout.setGravity(Gravity.CENTER_VERTICAL);

        TextView nameView = new TextView(context);

        nameView.setText(userName);
        nameView.setTextSize(16);
        nameView.setTextColor(Color.WHITE);

        nameView.setTypeface(
                ResourcesCompat.getFont(context, R.font.baloo)
        );

        nameView.setLayoutParams(
                new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                )
        );

        TextView timeView = new TextView(context);

        timeView.setText(time == null ? "" : time);
        timeView.setTextSize(11);
        timeView.setTextColor(Color.LTGRAY);

        titleLayout.addView(nameView);
        titleLayout.addView(timeView);

        // Nội dung bình luận
        TextView commentView = new TextView(context);

        commentView.setText(comment);
        commentView.setTextSize(15);
        commentView.setTextColor(Color.WHITE);

        commentView.setPadding(
                0,
                dpToPx(5),
                0,
                0
        );

        contentLayout.addView(titleLayout);
        contentLayout.addView(commentView);

        parent.addView(imageView);
        parent.addView(contentLayout);

        // Đường phân cách
        View divider = new View(context);

        LinearLayout.LayoutParams dividerParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dpToPx(1)
                );

        dividerParams.setMargins(
                0,
                dpToPx(12),
                0,
                0
        );

        divider.setLayoutParams(dividerParams);
        divider.setBackgroundResource(R.color.red);

        parent3.addView(parent);
        parent3.addView(divider);

        layout_set_comments.addView(parent3);
    }

    // Xử lý nút gửi bình luận
    private void btnSendCommentOnClick() {

        btn_send_comment.setOnClickListener(view -> {

            user = FirebaseAuth.getInstance().getCurrentUser();

            if (user == null) {

                Toast.makeText(
                        requireContext(),
                        "Bạn cần đăng nhập để bình luận.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (moviesID == null || moviesID.trim().isEmpty()) {

                Toast.makeText(
                        requireContext(),
                        "Không tìm thấy thông tin phim.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            String comment = editText_comment.getText()
                    .toString()
                    .trim();

            if (comment.isEmpty()) {

                editText_comment.setError(
                        "Vui lòng nhập bình luận."
                );

                editText_comment.requestFocus();

                return;
            }

            if (isSending) return;

            isSending = true;
            btn_send_comment.setEnabled(false);

            String userID = user.getUid();

            DateFormat dateFormat = new SimpleDateFormat(
                    "HH:mm:ss dd/MM/yyyy",
                    Locale.getDefault()
            );

            String time = dateFormat.format(new Date());

            addComment(userID, comment, time);
        });
    }

    // Lưu bình luận vào Firebase
    private void addComment(
            String userID,
            String comment,
            String time
    ) {

        String timeKey = new SimpleDateFormat(
                "HH_mm_ss_SSS_dd_MM_yyyy",
                Locale.getDefault()
        ).format(new Date());

        String commentID = userID + "_" + timeKey;

        Comments newComment = new Comments(
                userID,
                comment,
                time
        );

        DatabaseReference commentRef = mDatabase
                .child("Movies")
                .child(moviesID)
                .child("comments")
                .child(commentID);

        commentRef.setValue(newComment)
                .addOnSuccessListener(unused -> {

                    if (!isAdded()) return;

                    updateUserCommentList(userID);

                    editText_comment.setText("");

                    Toast.makeText(
                            requireContext(),
                            "Đã gửi bình luận.",
                            Toast.LENGTH_SHORT
                    ).show();

                    reload();
                })
                .addOnFailureListener(error -> {

                    if (!isAdded()) return;

                    Toast.makeText(
                            requireContext(),
                            "Không thể gửi bình luận: "
                                    + error.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                })
                .addOnCompleteListener(task -> {

                    isSending = false;

                    if (isAdded() && btn_send_comment != null) {
                        btn_send_comment.setEnabled(true);
                    }
                });
    }

    // Cập nhật danh sách phim đã bình luận của người dùng
    private void updateUserCommentList(String userID) {

        DatabaseReference userCommentsRef = mDatabase
                .child("Users")
                .child(userID)
                .child("comments");

        userCommentsRef.get()
                .addOnSuccessListener(snapshot -> {

                    if (!isAdded()) return;

                    String currentComments =
                            snapshot.getValue(String.class);

                    StringBuilder result = new StringBuilder();

                    boolean alreadyExists = false;

                    if (currentComments != null
                            && !currentComments.trim().isEmpty()) {

                        String[] movieIDs = currentComments.split(",");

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

                        userCommentsRef.setValue(result.toString());
                    }
                });
    }

    // Tải lại danh sách bình luận
    private void reload() {

        if (!isAdded()) return;

        layout_set_comments.removeAllViews();

        showComments();
    }

    // Model bình luận
    public static class Comments {

        public String userID;
        public String comment;
        public String time;

        public Comments() {
        }

        public Comments(
                String userID,
                String comment,
                String time
        ) {

            this.userID = userID;
            this.comment = comment;
            this.time = time;
        }
    }

    // Chuyển dp sang px
    public static int dpToPx(int dp) {

        return (int) (
                dp * Resources.getSystem()
                        .getDisplayMetrics().density
        );
    }
}
