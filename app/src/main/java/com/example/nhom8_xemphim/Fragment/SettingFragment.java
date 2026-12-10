package com.example.nhom8_xemphim.Fragment;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;

import com.example.nhom8_xemphim.AddMoviesActivity;
import com.example.nhom8_xemphim.EditMoviesActivity;
import com.example.nhom8_xemphim.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class SettingFragment extends Fragment {

    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";
    private LinearLayout linearLayout_add_movies;
    private Button btn_support;
    private Button btn_add_movies;
    private Button btn_edit_movies;
    private DatabaseReference mDatabase;
    private FirebaseUser user;
    private String mParam1;
    private String mParam2;


    public SettingFragment() {
        // Required empty public constructor
    }

    public static SettingFragment newInstance(String param1, String param2) {
        SettingFragment fragment = new SettingFragment();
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
        View view = inflater.inflate(R.layout.fragment_setting, container, false);

        mDatabase = FirebaseDatabase.getInstance("https://phimnew-default-rtdb.firebaseio.com").getReference("Users");
        user = FirebaseAuth.getInstance().getCurrentUser();
        linearLayout_add_movies = view.findViewById(R.id.linearLayout_add_movies);
        btn_support = view.findViewById(R.id.btn_support);
        btn_add_movies = view.findViewById(R.id.btn_add_movies);
        btn_edit_movies = view.findViewById(R.id.btn_edit_movies);
        linearLayout_add_movies.setVisibility(View.GONE);

        checkAdmin();
        supportOnClick();
        addMoviesOnClick();
        editMoviesOnClick();
        return view;
    }

    private void supportOnClick() {
        btn_support.setOnClickListener(view -> {
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.facebook.com/namtn254"));
            startActivity(intent);
        });
    }

    public void addMoviesOnClick() {
        btn_add_movies.setOnClickListener(view -> {
            startActivity(new Intent(getActivity(), AddMoviesActivity.class));
        });
    }

    private void editMoviesOnClick() {
        btn_edit_movies.setOnClickListener(view -> {
            startActivity(new Intent(getActivity(), EditMoviesActivity.class));
        });
    }

    private void checkAdmin() {
        if (user == null) {
            return;
        }

        mDatabase.child(user.getUid()).get().addOnCompleteListener(task -> {
            if (!isAdded() || linearLayout_add_movies == null) {
                return;
            }
            Object adminValue = task.isSuccessful() && task.getResult().exists()
                    ? task.getResult().child("Admin").getValue() : null;
            boolean isAdmin = adminValue instanceof Number
                    && ((Number) adminValue).intValue() == 1;
            linearLayout_add_movies.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
        });
    }

}