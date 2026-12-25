package app.morphe.extension.balatro;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Moves a single backup between the game's private staging directory and a user-selected document. */
public final class SaveDocuments {
    private static final String PREFIX = "morphe-save:";
    private static final int EXPORT = 0x4B01;
    private static final int IMPORT = 0x4B02;
    private static final int LIMIT = 8 * 1024 * 1024;
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private static File pending;
    private static int request;

    private SaveDocuments() {}

    public static boolean open(Activity activity, String url) {
        if (url == null || !url.startsWith(PREFIX)) return false;
        if (activity != null) activity.runOnUiThread(() -> pick(activity, url.substring(PREFIX.length())));
        return true;
    }

    private static boolean inside(File dir, File parent) throws IOException {
        return parent != null && (dir.equals(parent.getCanonicalFile())
                || dir.getPath().startsWith(parent.getCanonicalPath() + File.separator));
    }

    private static void pick(Activity activity, String command) {
        if (pending != null) {
            message(activity, "A save transfer is already in progress.");
            return;
        }
        if ("reload-mods".equals(command)) {
            // LÖVE on Android cannot initialize its filesystem twice in one process.
            try {
                activity.startActivity(Intent.makeRestartActivityTask(activity.getComponentName()));
                android.os.Process.killProcess(android.os.Process.myPid());
            } catch (RuntimeException error) {
                message(activity, "Reopen the game to apply your mods.");
            }
            return;
        }
        try {
            String[] parts = command.split(":", 3);
            if (parts.length != 3 || !parts[1].matches("[123]")) throw new IOException();
            boolean exporting = "export".equals(parts[0]);
            if (!exporting && !"import".equals(parts[0])) throw new IOException();
            File dir = new File(parts[2]).getCanonicalFile();
            if (!inside(dir, activity.getFilesDir()) && !inside(dir, activity.getExternalFilesDir(null))) {
                throw new IOException();
            }
            File file = new File(dir, exporting ? "morphe-export.bin" : "morphe-import.bin");
            if (!file.equals(file.getCanonicalFile())) throw new IOException();
            Intent intent = new Intent(exporting ? Intent.ACTION_CREATE_DOCUMENT : Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType(exporting ? "application/octet-stream" : "*/*");
            if (exporting) intent.putExtra(Intent.EXTRA_TITLE, "Balatro-Profile-" + parts[1] + ".balatro");
            pending = file;
            request = exporting ? EXPORT : IMPORT;
            activity.startActivityForResult(intent, request);
        } catch (IOException | RuntimeException error) {
            pending = null;
            message(activity, "Could not open the file picker.");
        }
    }

    public static boolean result(Activity activity, int code, int status, Intent data) {
        if (pending == null || code != request) return false;
        File file = pending;
        Uri uri = data == null ? null : data.getData();
        if (status != Activity.RESULT_OK || uri == null || !"content".equals(uri.getScheme())) {
            pending = null;
            return true;
        }
        IO.execute(() -> {
            String notice;
            try {
                if (code == EXPORT) {
                    try (InputStream in = new FileInputStream(file);
                         OutputStream out = activity.getContentResolver().openOutputStream(uri, "wt")) {
                        copy(in, out);
                    }
                    notice = "Save exported.";
                } else {
                    File temp = File.createTempFile("import", ".tmp", file.getParentFile());
                    try {
                        try (InputStream in = activity.getContentResolver().openInputStream(uri);
                             OutputStream out = new FileOutputStream(temp)) {
                            copy(in, out);
                        }
                        if (!temp.renameTo(file)) throw new IOException();
                    } finally {
                        temp.delete();
                    }
                    notice = null;
                }
            } catch (IOException | RuntimeException error) {
                notice = "Save transfer failed. Check the file and available storage.";
            }
            String result = notice;
            activity.runOnUiThread(() -> {
                pending = null;
                if (result != null) message(activity, result);
            });
        });
        return true;
    }

    private static void copy(InputStream in, OutputStream out) throws IOException {
        if (in == null || out == null) throw new IOException();
        byte[] buffer = new byte[16384];
        int total = 0;
        for (int count; (count = in.read(buffer)) != -1; ) {
            total += count;
            if (total > LIMIT) throw new IOException();
            out.write(buffer, 0, count);
        }
        if (total == 0) throw new IOException();
    }

    private static void message(Activity activity, String text) {
        Toast.makeText(activity, text, Toast.LENGTH_LONG).show();
    }
}
