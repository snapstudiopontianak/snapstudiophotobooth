package id.snapstudio.photobooth;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.PrintManager;
import android.print.pdf.PrintedPdfDocument;
import android.graphics.pdf.PdfDocument;
import android.util.Base64;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.FileOutputStream;
import java.io.IOException;

/** Print foto lewat Print Framework Android (WiFi/Mopria/plugin vendor, termasuk plugin Bluetooth vendor). */
@CapacitorPlugin(name = "PhotoPrint")
public class PhotoPrintPlugin extends Plugin {

    @PluginMethod
    public void printImage(final PluginCall call) {
        String b64 = call.getString("base64");
        final int copies = Math.max(1, Math.min(call.getInt("copies", 1), 20));
        final String name = call.getString("name", "Photobooth");
        if (b64 == null) { call.reject("Tidak ada gambar"); return; }
        byte[] raw = Base64.decode(b64, Base64.DEFAULT);
        final Bitmap bmp = BitmapFactory.decodeByteArray(raw, 0, raw.length);
        if (bmp == null) { call.reject("Gambar tidak valid"); return; }
        getActivity().runOnUiThread(new Runnable() {
            @Override public void run() {
                Context ctx = getActivity();
                PrintManager pm = (PrintManager) ctx.getSystemService(Context.PRINT_SERVICE);
                PrintAttributes.MediaSize ms = PrintAttributes.MediaSize.NA_INDEX_4X6;
                if (bmp.getWidth() > bmp.getHeight()) ms = ms.asLandscape();
                PrintAttributes attrs = new PrintAttributes.Builder()
                        .setMediaSize(ms)
                        .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                        .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                        .build();
                pm.print(name, new Adapter(ctx, bmp, copies, name), attrs);
                call.resolve();
            }
        });
    }

    static class Adapter extends PrintDocumentAdapter {
        final Context ctx; final Bitmap bmp; final int copies; final String name;
        PrintedPdfDocument doc;

        Adapter(Context c, Bitmap b, int n, String nm) { ctx = c; bmp = b; copies = n; name = nm; }

        @Override
        public void onLayout(PrintAttributes oldA, PrintAttributes newA, CancellationSignal cs,
                             LayoutResultCallback cb, Bundle extras) {
            doc = new PrintedPdfDocument(ctx, newA);
            if (cs.isCanceled()) { cb.onLayoutCancelled(); return; }
            cb.onLayoutFinished(new PrintDocumentInfo.Builder(name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_PHOTO)
                    .setPageCount(copies).build(), true);
        }

        @Override
        public void onWrite(PageRange[] pages, ParcelFileDescriptor dest, CancellationSignal cs,
                            WriteResultCallback cb) {
            Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
            for (int i = 0; i < copies; i++) {
                PdfDocument.Page p = doc.startPage(i);
                Canvas c = p.getCanvas();
                float pw = c.getWidth(), ph = c.getHeight();
                float s = Math.min(pw / bmp.getWidth(), ph / bmp.getHeight());
                float w = bmp.getWidth() * s, h = bmp.getHeight() * s;
                c.drawBitmap(bmp, null, new RectF((pw - w) / 2, (ph - h) / 2, (pw + w) / 2, (ph + h) / 2), paint);
                doc.finishPage(p);
            }
            try {
                FileOutputStream fo = new FileOutputStream(dest.getFileDescriptor());
                doc.writeTo(fo);
                fo.close();
            } catch (IOException e) {
                cb.onWriteFailed(e.toString());
                return;
            } finally {
                doc.close();
            }
            cb.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
        }
    }
}
