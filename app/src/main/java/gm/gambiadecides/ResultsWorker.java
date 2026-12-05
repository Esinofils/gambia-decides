package gm.gambiadecides;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/** Checks The Standard's feed in the background and notifies when a constituency is declared by the IEC. */
public class ResultsWorker extends Worker {
    private static final String UNIQUE = "declared-results";
    private static final String CHANNEL = "declared";

    public ResultsWorker(Context context, WorkerParameters params) {
        super(context, params);
    }

    static void schedule(Context ctx) {
        Constraints net = new Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build();
        PeriodicWorkRequest req = new PeriodicWorkRequest.Builder(ResultsWorker.class, 15, TimeUnit.MINUTES)
                .setConstraints(net).build();
        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(UNIQUE, ExistingPeriodicWorkPolicy.KEEP, req);
    }

    static void cancel(Context ctx) {
        WorkManager.getInstance(ctx).cancelUniqueWork(UNIQUE);
    }

    @Override
    public Result doWork() {
        Context ctx = getApplicationContext();
        SharedPreferences sp = ctx.getSharedPreferences("gd", Context.MODE_PRIVATE);
        if (!sp.getBoolean("notify", false)) return Result.success();
        try {
            JSONObject j = new JSONObject(MainActivity.download(MainActivity.FEED + "?v=" + System.currentTimeMillis()));
            Map<String, String> names = new HashMap<>();
            JSONArray cands = j.getJSONArray("candidates");
            for (int i = 0; i < cands.length(); i++) {
                JSONObject c = cands.getJSONObject(i);
                names.put(c.optString("id"), c.optString("name"));
            }
            boolean firstRun = !sp.contains("declared");
            Set<String> seen = new HashSet<>(sp.getStringSet("declared", new HashSet<>()));
            List<String[]> fresh = new ArrayList<>();
            JSONArray cons = j.getJSONArray("constituencies");
            for (int i = 0; i < cons.length(); i++) {
                JSONObject c = cons.getJSONObject(i);
                if (!"declared".equals(c.optString("status"))) continue;
                if (seen.add(c.optString("id")) && !firstRun) {
                    String leader = names.get(c.optString("leader"));
                    fresh.add(new String[]{c.optString("name"), leader == null ? "" : leader});
                }
            }
            sp.edit().putStringSet("declared", seen).apply();
            if (!fresh.isEmpty()) show(ctx, fresh);
            return Result.success();
        } catch (Exception e) {
            return Result.retry();
        }
    }

    private static void show(Context ctx, List<String[]> fresh) {
        if (Build.VERSION.SDK_INT >= 33
                && ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        String title, text;
        if (fresh.size() == 1) {
            String[] f = fresh.get(0);
            title = "Declared: " + f[0];
            text = (f[1].isEmpty() ? "" : f[1] + " won the most votes in " + f[0] + ". ") + "Declared by the IEC.";
        } else {
            title = fresh.size() + " constituencies declared";
            StringBuilder sb = new StringBuilder();
            for (String[] f : fresh) {
                if (sb.length() > 0) sb.append("\n");
                sb.append(f[0]).append(f[1].isEmpty() ? "" : ": " + f[1]);
            }
            text = sb.toString();
        }
        Intent open = new Intent(ctx, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(ctx, 0, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(CHANNEL, "Declared results", NotificationManager.IMPORTANCE_DEFAULT));
            b = new Notification.Builder(ctx, CHANNEL);
        } else {
            b = new Notification.Builder(ctx);
        }
        b.setSmallIcon(R.drawable.ic_stat_ballot)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setContentIntent(pi)
                .setAutoCancel(true);
        nm.notify((int) (System.currentTimeMillis() % 100000), b.build());
    }
}
