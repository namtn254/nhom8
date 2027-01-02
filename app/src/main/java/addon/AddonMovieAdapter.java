package addon;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.nhom8_xemphim.MoviesInformationActivity;
import com.example.nhom8_xemphim.PosterUtils;
import com.example.nhom8_xemphim.R;

import java.util.ArrayList;
import java.util.List;

public class AddonMovieAdapter extends RecyclerView.Adapter<AddonMovieAdapter.MovieHolder> {

    private final Context context;
    private final List<AddonMovie> movies = new ArrayList<>();

    public AddonMovieAdapter(Context context) {
        this.context = context;
    }

    public void submitList(List<AddonMovie> data) {
        movies.clear();

        if (data != null) {
            movies.addAll(data);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MovieHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(6), dp(6), dp(6), dp(10));
        card.setBackgroundColor(Color.rgb(30, 30, 36));

        ImageView poster = new ImageView(context);
        poster.setScaleType(ImageView.ScaleType.CENTER_CROP);

        card.addView(
                poster,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(205)
                )
        );

        TextView name = new TextView(context);
        name.setTextColor(Color.WHITE);
        name.setTextSize(14);
        name.setMaxLines(2);
        name.setGravity(Gravity.CENTER_VERTICAL);
        name.setPadding(dp(3), dp(7), dp(3), 0);
        name.setTypeface(null, android.graphics.Typeface.BOLD);

        card.addView(
                name,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(46)
                )
        );

        TextView meta = new TextView(context);
        meta.setTextColor(Color.LTGRAY);
        meta.setTextSize(12);
        meta.setMaxLines(1);
        meta.setPadding(dp(3), dp(2), dp(3), 0);

        card.addView(
                meta,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(24)
                )
        );

        return new MovieHolder(card, poster, name, meta);
    }

    @Override
    public void onBindViewHolder(
            @NonNull MovieHolder holder,
            int position
    ) {
        AddonMovie movie = movies.get(position);

        holder.name.setText(movie.name);

        String metadata = movie.category;

        if (movie.year != null && !movie.year.trim().isEmpty()) {
            metadata = metadata.isEmpty()
                    ? movie.year
                    : metadata + " • " + movie.year;
        }

        holder.meta.setText(metadata);

        String poster = isValid(movie.poster3x4)
                ? movie.poster3x4
                : movie.poster4x3;

        PosterUtils.loadPoster(
                context,
                holder.poster,
                poster,
                R.drawable.null_image34
        );

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(
                    context,
                    MoviesInformationActivity.class
            );

            // Truyền khóa Firebase của phim.
            intent.putExtra("id", movie.id);

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return movies.size();
    }

    private boolean isValid(String value) {
        return value != null
                && !value.trim().isEmpty()
                && !"null".equalsIgnoreCase(value.trim());
    }

    private int dp(int value) {
        return (int) (
                value * context.getResources()
                        .getDisplayMetrics().density + 0.5f
        );
    }

    static class MovieHolder extends RecyclerView.ViewHolder {

        final ImageView poster;
        final TextView name;
        final TextView meta;

        MovieHolder(
                @NonNull View itemView,
                ImageView poster,
                TextView name,
                TextView meta
        ) {
            super(itemView);

            this.poster = poster;
            this.name = name;
            this.meta = meta;
        }
    }
}