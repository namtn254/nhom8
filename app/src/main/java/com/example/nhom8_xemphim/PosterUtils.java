package com.example.nhom8_xemphim;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PosterUtils {

    public interface PosterCallback {
        void onPosterReady(String poster3x4, String poster4x3);
    }

    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(4);
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Map<String, List<PosterCallback>> IN_FLIGHT = new HashMap<>();
    private static final Map<String, String[]> MEMORY_CACHE = new HashMap<>();

    public static String encodeImageToBase64(Context context, Uri imageUri, int maxDimension, int quality) {
        if (context == null || imageUri == null) {
            return "";
        }
        try (InputStream inputStream = context.getContentResolver().openInputStream(imageUri)) {
            if (inputStream == null) {
                return "";
            }
            Bitmap original = BitmapFactory.decodeStream(inputStream);
            if (original == null) {
                return "";
            }

            int width = original.getWidth();
            int height = original.getHeight();
            Bitmap scaled = original;

            if (width > maxDimension || height > maxDimension) {
                float ratio = Math.min((float) maxDimension / width, (float) maxDimension / height);
                int newWidth = Math.max(1, Math.round(width * ratio));
                int newHeight = Math.max(1, Math.round(height * ratio));
                scaled = Bitmap.createScaledBitmap(original, newWidth, newHeight, true);
                if (scaled != original) {
                    original.recycle();
                }
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos);
            byte[] bytes = baos.toByteArray();
            scaled.recycle();
            return Base64.encodeToString(bytes, Base64.NO_WRAP);
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    public static String getPosterFromSnapshot(DataSnapshot snapshot, String... keys) {
        if (snapshot == null) return "";
        for (String key : keys) {
            Object val = snapshot.child(key).getValue();
            if (val != null) {
                String str = String.valueOf(val).trim();
                if (isValidPoster(str)) {
                    return str;
                }
            }
        }
        return "";
    }

    public static boolean isValidPoster(String posterValue) {
        return posterValue != null && !posterValue.trim().isEmpty() && !posterValue.equals("null");
    }

    public static void loadPoster(Context context, ImageView imageView, String posterValue, int placeholderRes) {
        if (context == null || imageView == null) {
            return;
        }
        if (context instanceof Activity) {
            Activity activity = (Activity) context;
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
        }

        if (!isValidPoster(posterValue)) {
            imageView.setImageResource(placeholderRes);
            return;
        }

        String trimmed = posterValue.trim();

        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            RequestOptions options = new RequestOptions()
                    .placeholder(placeholderRes)
                    .error(placeholderRes);
            try {
                Glide.with(context).load(trimmed).apply(options).into(imageView);
            } catch (Exception e) {
                e.printStackTrace();
                imageView.setImageResource(placeholderRes);
            }
            return;
        }

        try {
            String base64Data = trimmed;
            int commaIdx = base64Data.indexOf(",");
            if (base64Data.startsWith("data:") && commaIdx != -1) {
                base64Data = base64Data.substring(commaIdx + 1);
            }
            byte[] decodedBytes = Base64.decode(base64Data, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
            if (bitmap != null) {
                imageView.setBackground(null);
                imageView.setImageBitmap(bitmap);
            } else {
                imageView.setImageResource(placeholderRes);
            }
        } catch (Exception e) {
            e.printStackTrace();
            imageView.setImageResource(placeholderRes);
        }
    }

    public static void fetchAndSyncPoster(DatabaseReference mDatabase, String movieKey, String movieName, PosterCallback callback) {
        if (movieName == null || movieName.trim().isEmpty()) {
            return;
        }
        String cacheKey = movieName.trim();

        synchronized (IN_FLIGHT) {
            if (MEMORY_CACHE.containsKey(cacheKey)) {
                String[] cached = MEMORY_CACHE.get(cacheKey);
                if (cached != null && callback != null) {
                    MAIN_HANDLER.post(() -> callback.onPosterReady(cached[0], cached[1]));
                }
                return;
            }
            if (IN_FLIGHT.containsKey(cacheKey)) {
                if (callback != null) {
                    IN_FLIGHT.get(cacheKey).add(callback);
                }
                return;
            }
            List<PosterCallback> callbacks = new ArrayList<>();
            if (callback != null) {
                callbacks.add(callback);
            }
            IN_FLIGHT.put(cacheKey, callbacks);
        }

        EXECUTOR.execute(() -> {
            String[] result = lookupMoviePosters(cacheKey);
            String poster3x4 = result != null ? result[0] : "";
            String poster4x3 = result != null ? result[1] : "";

            if (isValidPoster(poster3x4) && mDatabase != null && movieKey != null && !movieKey.trim().isEmpty()) {
                Map<String, Object> updates = new HashMap<>();
                updates.put("poster3x4", poster3x4);
                updates.put("poster4x3", isValidPoster(poster4x3) ? poster4x3 : poster3x4);
                mDatabase.child("Movies").child(movieKey).updateChildren(updates);
            }

            List<PosterCallback> waiting;
            synchronized (IN_FLIGHT) {
                if (isValidPoster(poster3x4)) {
                    MEMORY_CACHE.put(cacheKey, new String[]{poster3x4, isValidPoster(poster4x3) ? poster4x3 : poster3x4});
                }
                waiting = IN_FLIGHT.remove(cacheKey);
            }

            if (waiting != null && isValidPoster(poster3x4)) {
                String finalP34 = poster3x4;
                String finalP43 = isValidPoster(poster4x3) ? poster4x3 : poster3x4;
                MAIN_HANDLER.post(() -> {
                    for (PosterCallback cb : waiting) {
                        cb.onPosterReady(finalP34, finalP43);
                    }
                });
            }
        });
    }

    private static String[] lookupMoviePosters(String movieName) {
        String[] res = searchPhimApi("https://phimapi.com/v1/api/tim-kiem?keyword=", "https://phimimg.com", movieName);
        if (res != null && isValidPoster(res[0])) {
            return res;
        }
        res = searchPhimApi("https://ophim1.com/v1/api/tim-kiem?keyword=", "https://img.ophim.live/uploads/movies", movieName);
        if (res != null && isValidPoster(res[0])) {
            return res;
        }
        return null;
    }

    private static String[] searchPhimApi(String baseUrl, String defaultCdn, String movieName) {
        HttpURLConnection conn = null;
        try {
            String encoded = URLEncoder.encode(movieName, "UTF-8");
            URL url = new URL(baseUrl + encoded + "&limit=1");
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(8000);
            conn.setReadTimeout(8000);
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            if (conn.getResponseCode() != 200) {
                return null;
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();

            JSONObject root = new JSONObject(sb.toString());
            JSONObject data = root.optJSONObject("data");
            if (data == null) return null;

            String cdn = data.optString("APP_DOMAIN_CDN_IMAGE", defaultCdn);
            if (cdn == null || cdn.isEmpty()) {
                cdn = defaultCdn;
            }
            if (cdn.endsWith("/")) {
                cdn = cdn.substring(0, cdn.length() - 1);
            }

            JSONArray items = data.optJSONArray("items");
            if (items == null || items.length() == 0) return null;

            JSONObject first = items.getJSONObject(0);
            String posterUrl = normalizeUrl(first.optString("poster_url", ""), cdn);
            String thumbUrl = normalizeUrl(first.optString("thumb_url", ""), cdn);

            if (!isValidPoster(posterUrl) && isValidPoster(thumbUrl)) {
                posterUrl = thumbUrl;
            }
            if (!isValidPoster(thumbUrl) && isValidPoster(posterUrl)) {
                thumbUrl = posterUrl;
            }

            if (isValidPoster(posterUrl)) {
                return new String[]{posterUrl, thumbUrl};
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
        return null;
    }

    private static String normalizeUrl(String rawUrl, String cdn) {
        if (rawUrl == null) return "";
        String trimmed = rawUrl.trim();
        if (trimmed.isEmpty() || trimmed.equals("null")) return "";
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed;
        }
        if (trimmed.startsWith("/")) {
            return cdn + trimmed;
        }
        return cdn + "/" + trimmed;
    }
}
