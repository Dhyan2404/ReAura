package com.dhyan.regain.v4;

import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import java.io.*;

/** Minimal ContentProvider for sharing internal stamps/pending_capture.jpg with the system camera app. */
public final class PhotoProvider extends ContentProvider {
 static Uri uriForFile(Context c, String fileName) {
  return new Uri.Builder().scheme("content").authority(c.getPackageName() + ".photoprovider").appendPath(fileName).build();
 }

 @Override public boolean onCreate() { return true; }

 @Override public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
  Context c = getContext();
  if (c == null) throw new FileNotFoundException("No context");
  String name = uri.getLastPathSegment();
  if (name == null || name.contains("..") || name.contains("/")) throw new FileNotFoundException("Invalid photo path");
  File dir = new File(c.getFilesDir(), "stamps");
  if (!dir.exists()) dir.mkdirs();
  File f = new File(dir, name);
  int m = ParcelFileDescriptor.MODE_READ_ONLY;
  if (mode != null && mode.contains("w")) {
   m = ParcelFileDescriptor.MODE_READ_WRITE | ParcelFileDescriptor.MODE_CREATE;
   if (mode.contains("t")) m |= ParcelFileDescriptor.MODE_TRUNCATE;
  }
  return ParcelFileDescriptor.open(f, m);
 }

 @Override public String getType(Uri uri) { return "image/jpeg"; }
 @Override public Cursor query(Uri uri, String[] p, String s, String[] sa, String so) { return null; }
 @Override public Uri insert(Uri uri, ContentValues cv) { return null; }
 @Override public int delete(Uri uri, String s, String[] sa) { return 0; }
 @Override public int update(Uri uri, ContentValues cv, String s, String[] sa) { return 0; }
}
