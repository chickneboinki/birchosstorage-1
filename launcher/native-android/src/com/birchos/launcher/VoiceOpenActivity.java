package com.birchos.launcher;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;

/** Invisible trampoline behind the "Movies" / "Anikoto" / "FMovies" launcher entries, so voice ("open Movies") can start a web app inside Birch OS. */
public class VoiceOpenActivity extends Activity {
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    String url = null;
    try {
      ComponentName cn = getIntent().getComponent();
      if (cn == null) cn = getComponentName();
      ActivityInfo ai = getPackageManager().getActivityInfo(cn, PackageManager.GET_META_DATA);
      if (ai.metaData != null) url = ai.metaData.getString("birch.url");
    } catch (Throwable ignored) {}
    try {
      Intent home = new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
      if (url == null) { startActivity(home); }
      else {
        Intent web = new Intent(this, WebAppActivity.class).putExtra("url", url);
        startActivities(new Intent[] { home, web });
      }
    } catch (Throwable t) {
      try { startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Throwable ignored) {}
    }
    finish();
    overridePendingTransition(0, 0);
  }
}
