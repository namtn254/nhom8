package addon;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhom8_xemphim.PosterUtils;
import com.example.nhom8_xemphim.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MovieExplorerActivity extends AppCompatActivity {

    private static final String DB_URL =
            "https://phimnew-default-rtdb.firebaseio.com";

    private final List<AddonMovie> allMovies = new ArrayList<>();
    private final List<AddonMovie> resultMovies = new ArrayList<>();

    private EditText searchInput;

    private Spinner categorySpinner;
    private Spinner nationSpinner;
    private Spinner yearSpinner;
    private Spinner sortSpinner;

    private ImageView bannerPoster;

    private TextView bannerName;
    private TextView bannerInfo;
    private TextView resultInfo;

    private LinearLayout banner;

    private RecyclerView recyclerView;

    private AddonMovieAdapter adapter;

    private boolean dataReady = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(buildScreen());

        loadMovies();
    }

    private View buildScreen() {

        LinearLayout root = new LinearLayout(this);

        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(8), dp(12), dp(4));
        root.setBackgroundColor(Color.rgb(16, 16, 20));

        LinearLayout toolbar = new LinearLayout(this);

        toolbar.setGravity(Gravity.CENTER_VERTICAL);

        TextView back = label("‹", 32, Color.WHITE, true);

        back.setGravity(Gravity.CENTER);

        toolbar.addView(
                back,
                new LinearLayout.LayoutParams(dp(42), dp(44))
        );

        back.setOnClickListener(v -> finish());

        TextView title = label(
                "KHÁM PHÁ PHIM",
                19,
                Color.WHITE,
                true
        );

        toolbar.addView(title);

        root.addView(toolbar);

        // Ô tìm kiếm
        searchInput = new EditText(this);

        searchInput.setSingleLine(true);
        searchInput.setTextSize(14);
        searchInput.setTextColor(Color.WHITE);
        searchInput.setHintTextColor(Color.LTGRAY);

        searchInput.setHint(
                "Tìm tên phim, diễn viên hoặc đạo diễn..."
        );

        searchInput.setPadding(dp(12), 0, dp(12), 0);
        searchInput.setBackgroundColor(Color.rgb(44, 44, 52));

        root.addView(
                searchInput,
                params(dp(48), 0)
        );

        // Các bộ lọc
        categorySpinner = newSpinner();
        nationSpinner = newSpinner();
        yearSpinner = newSpinner();
        sortSpinner = newSpinner();

        addSpinnerRow(root, categorySpinner, nationSpinner);
        addSpinnerRow(root, yearSpinner, sortSpinner);

        // Banner phim
        banner = new LinearLayout(this);

        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setPadding(dp(9), dp(9), dp(9), dp(9));
        banner.setBackgroundColor(Color.rgb(35, 35, 43));

        LinearLayout.LayoutParams bp = params(
                dp(142),
                8
        );

        root.addView(banner, bp);

        bannerPoster = new ImageView(this);

        bannerPoster.setScaleType(ImageView.ScaleType.CENTER_CROP);

        banner.addView(
                bannerPoster,
                new LinearLayout.LayoutParams(
                        dp(92),
                        ViewGroup.LayoutParams.MATCH_PARENT
                )
        );

        LinearLayout bannerText = new LinearLayout(this);

        bannerText.setOrientation(LinearLayout.VERTICAL);
        bannerText.setGravity(Gravity.CENTER_VERTICAL);
        bannerText.setPadding(dp(12), 0, 0, 0);

        banner.addView(
                bannerText,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        1
                )
        );

        bannerText.addView(
                label("GỢI Ý HÔM NAY", 11,
                        Color.rgb(255, 190, 60), true)
        );

        bannerName = label(
                "Đang tải phim...",
                17,
                Color.WHITE,
                true
        );

        bannerName.setMaxLines(2);

        LinearLayout.LayoutParams np = params(
                ViewGroup.LayoutParams.MATCH_PARENT,
                5
        );

        bannerText.addView(bannerName, np);

        bannerInfo = label("", 12, Color.LTGRAY, false);

        bannerText.addView(bannerInfo);

        banner.setOnClickListener(v -> openBannerMovie());

        // Thông tin kết quả
        resultInfo = label(
                "Đang tải dữ liệu phim...",
                13,
                Color.LTGRAY,
                false
        );

        resultInfo.setGravity(Gravity.CENTER_VERTICAL);

        root.addView(
                resultInfo,
                params(dp(34), 0)
        );

        // RecyclerView
        recyclerView = new RecyclerView(this);

        recyclerView.setLayoutManager(
                new GridLayoutManager(this, 2)
        );

        recyclerView.setClipToPadding(false);
        recyclerView.setPadding(0, 0, 0, dp(8));

        adapter = new AddonMovieAdapter(this);

        recyclerView.setAdapter(adapter);

        root.addView(
                recyclerView,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        0,
                        1
                )
        );

        // Tìm kiếm theo thời gian thực
        searchInput.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after
            ) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count
            ) {
                filterMovies();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        android.widget.AdapterView.OnItemSelectedListener listener =
                new android.widget.AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> p,
                            View v,
                            int position,
                            long id
                    ) {
                        filterMovies();
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> p
                    ) {
                    }
                };

        categorySpinner.setOnItemSelectedListener(listener);
        nationSpinner.setOnItemSelectedListener(listener);
        yearSpinner.setOnItemSelectedListener(listener);
        sortSpinner.setOnItemSelectedListener(listener);

        return root;
    }

    // Đọc dữ liệu phim từ Firebase
    private void loadMovies() {

        DatabaseReference ref = FirebaseDatabase
                .getInstance(DB_URL)
                .getReference("Movies");

        ref.addListenerForSingleValueEvent(
                new ValueEventListener() {

                    @Override
                    public void onDataChange(
                            @NonNull DataSnapshot snapshot
                    ) {

                        allMovies.clear();

                        for (DataSnapshot item : snapshot.getChildren()) {

                            String key = item.getKey();
                            String name = value(item, "name");

                            if (key == null
                                    || name.isEmpty()
                                    || "null".equalsIgnoreCase(name)) {
                                continue;
                            }

                            AddonMovie movie = new AddonMovie(
                                    key,
                                    name,
                                    value(item, "category"),
                                    value(item, "nation"),
                                    value(item, "year"),

                                    PosterUtils.getPosterFromSnapshot(
                                            item,
                                            "poster3x4",
                                            "poster",
                                            "image",
                                            "poster_url",
                                            "image_url",
                                            "thumbnail"
                                    ),

                                    PosterUtils.getPosterFromSnapshot(
                                            item,
                                            "poster4x3",
                                            "poster_landscape"
                                    ),

                                    value(item, "director"),
                                    value(item, "cast")
                            );

                            allMovies.add(movie);
                        }

                        dataReady = true;

                        prepareSpinners();

                        if (!allMovies.isEmpty()) {
                            showBanner(allMovies.get(0));
                        }

                        filterMovies();
                    }

                    @Override
                    public void onCancelled(
                            @NonNull DatabaseError error
                    ) {

                        resultInfo.setText(
                                "Không thể tải phim: " + error.getMessage()
                        );

                        Toast.makeText(
                                MovieExplorerActivity.this,
                                "Lỗi kết nối Firebase",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    private String value(
            DataSnapshot snapshot,
            String key
    ) {

        Object value = snapshot.child(key).getValue();

        return value == null
                ? ""
                : String.valueOf(value).trim();
    }

    // Tạo các lựa chọn bộ lọc dựa trên dữ liệu thực tế
    private void prepareSpinners() {

        Set<String> categories = new LinkedHashSet<>();
        Set<String> nations = new LinkedHashSet<>();
        Set<String> years = new LinkedHashSet<>();

        for (AddonMovie movie : allMovies) {

            if (!movie.category.isEmpty()) {
                categories.add(movie.category);
            }

            if (!movie.nation.isEmpty()) {
                nations.add(movie.nation);
            }

            if (!movie.year.isEmpty()) {
                years.add(movie.year);
            }
        }

        List<String> c = options("Tất cả thể loại", categories);
        List<String> n = options("Tất cả quốc gia", nations);
        List<String> y = options("Tất cả năm", years);

        Collections.sort(
                c.subList(1, c.size()),
                String.CASE_INSENSITIVE_ORDER
        );

        Collections.sort(
                n.subList(1, n.size()),
                String.CASE_INSENSITIVE_ORDER
        );

        Collections.sort(
                y.subList(1, y.size()),
                (a, b) -> b.compareTo(a)
        );

        setSpinner(categorySpinner, c);
        setSpinner(nationSpinner, n);
        setSpinner(yearSpinner, y);

        List<String> sort = new ArrayList<>();

        sort.add("Mặc định");
        sort.add("Tên phim A - Z");
        sort.add("Năm mới nhất");

        setSpinner(sortSpinner, sort);
    }

    private List<String> options(
            String first,
            Set<String> values
    ) {

        List<String> list = new ArrayList<>();

        list.add(first);
        list.addAll(values);

        return list;
    }

    private void setSpinner(
            Spinner spinner,
            List<String> values
    ) {

        ArrayAdapter<String> a =
                new ArrayAdapter<String>(
                        this,
                        android.R.layout.simple_spinner_item,
                        values
                ) {

                    @Override
                    public View getView(
                            int position,
                            View convertView,
                            ViewGroup parent
                    ) {

                        TextView v = (TextView) super.getView(
                                position,
                                convertView,
                                parent
                        );

                        v.setTextColor(Color.WHITE);
                        v.setTextSize(12);

                        return v;
                    }

                    @Override
                    public View getDropDownView(
                            int position,
                            View convertView,
                            ViewGroup parent
                    ) {

                        TextView v = (TextView) super.getDropDownView(
                                position,
                                convertView,
                                parent
                        );

                        v.setTextColor(Color.BLACK);

                        return v;
                    }
                };

        a.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(a);
    }

    // Lọc phim
    private void filterMovies() {

        if (!dataReady || adapter == null) {
            return;
        }

        String query = normalize(
                searchInput.getText().toString()
        );

        String category = selected(categorySpinner);
        String nation = selected(nationSpinner);
        String year = selected(yearSpinner);

        resultMovies.clear();

        for (AddonMovie movie : allMovies) {

            boolean textMatch =
                    query.isEmpty()
                            || normalize(movie.name).contains(query)
                            || normalize(movie.director).contains(query)
                            || normalize(movie.cast).contains(query);

            boolean categoryMatch =
                    category.equals("Tất cả thể loại")
                            || normalize(movie.category).equals(
                            normalize(category)
                    );

            boolean nationMatch =
                    nation.equals("Tất cả quốc gia")
                            || normalize(movie.nation).equals(
                            normalize(nation)
                    );

            boolean yearMatch =
                    year.equals("Tất cả năm")
                            || movie.year.equals(year);

            if (textMatch
                    && categoryMatch
                    && nationMatch
                    && yearMatch) {

                resultMovies.add(movie);
            }
        }

        String sort = selected(sortSpinner);

        if (sort.equals("Tên phim A - Z")) {

            Collections.sort(
                    resultMovies,
                    Comparator.comparing(
                            (AddonMovie m) -> normalize(m.name)
                    )
            );

        } else if (sort.equals("Năm mới nhất")) {

            Collections.sort(
                    resultMovies,
                    (a, b) -> getYear(b.year) - getYear(a.year)
            );
        }

        adapter.submitList(resultMovies);

        if (resultMovies.isEmpty()) {

            resultInfo.setText(
                    allMovies.isEmpty()
                            ? "Chưa có dữ liệu phim."
                            : "Không tìm thấy phim phù hợp."
            );

        } else {

            resultInfo.setText(
                    "Tìm thấy " + resultMovies.size() + " phim"
            );
        }
    }

    private String selected(Spinner spinner) {

        Object value = spinner.getSelectedItem();

        return value == null
                ? ""
                : value.toString();
    }

    private int getYear(String value) {

        Matcher matcher = Pattern
                .compile("(19|20)\\d{2}")
                .matcher(value == null ? "" : value);

        return matcher.find()
                ? Integer.parseInt(matcher.group())
                : 0;
    }

    // Chuẩn hóa tiếng Việt để tìm kiếm không phân biệt dấu
    private String normalize(String value) {

        if (value == null) {
            return "";
        }

        return Normalizer
                .normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT)
                .trim();
    }

    // Hiển thị banner
    private void showBanner(AddonMovie movie) {

        bannerName.setText(movie.name);

        String info = movie.category;

        if (!movie.nation.isEmpty()) {
            info += (info.isEmpty() ? "" : " • ") + movie.nation;
        }

        if (!movie.year.isEmpty()) {
            info += (info.isEmpty() ? "" : " • ") + movie.year;
        }

        bannerInfo.setText(info);

        String poster =
                movie.poster4x3 == null || movie.poster4x3.isEmpty()
                        ? movie.poster3x4
                        : movie.poster4x3;

        PosterUtils.loadPoster(
                this,
                bannerPoster,
                poster,
                R.drawable.null_image43
        );

        banner.setTag(movie);
    }

    private void openBannerMovie() {

        Object tag = banner.getTag();

        if (tag instanceof AddonMovie) {
            openMovie((AddonMovie) tag);
        }
    }

    // Mở màn hình chi tiết cũ của dự án
    private void openMovie(AddonMovie movie) {

        android.content.Intent intent =
                new android.content.Intent(
                        this,
                        com.example.nhom8_xemphim.MoviesInformationActivity.class
                );

        // Truyền Firebase key để truy vấn đúng Movies/<key>.
        intent.putExtra("id", movie.id);

        startActivity(intent);
    }

    private void addSpinnerRow(
            LinearLayout root,
            Spinner left,
            Spinner right
    ) {

        LinearLayout row = new LinearLayout(this);

        LinearLayout.LayoutParams rp = params(
                dp(44),
                6
        );

        root.addView(row, rp);

        LinearLayout.LayoutParams sp =
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        1
                );

        sp.rightMargin = dp(5);

        row.addView(left, sp);

        LinearLayout.LayoutParams sp2 =
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        1
                );

        sp2.leftMargin = dp(5);

        row.addView(right, sp2);
    }

    private Spinner newSpinner() {

        Spinner spinner = new Spinner(this);

        spinner.setBackgroundColor(Color.rgb(48, 48, 56));

        return spinner;
    }

    private TextView label(
            String text,
            int size,
            int color,
            boolean bold
    ) {

        TextView view = new TextView(this);

        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);

        if (bold) {
            view.setTypeface(null, Typeface.BOLD);
        }

        return view;
    }

    private LinearLayout.LayoutParams params(
            int height,
            int top
    ) {

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        height
                );

        p.topMargin = dp(top);

        return p;
    }

    private int dp(int value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics().density + 0.5f
        );
    }
}