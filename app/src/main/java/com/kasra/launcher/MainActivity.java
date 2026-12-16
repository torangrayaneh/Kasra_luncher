package com.kasra.launcher;

import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import android.text.*;
import java.util.*;

public class MainActivity extends Activity {
    private LinearLayout grid;
    private EditText search;
    private boolean dark;
    private int bg, fg, tile;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        dark = getSharedPreferences("kasra", MODE_PRIVATE).getBoolean("dark", true);
        applyPalette();
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        getWindow().getDecorView().setSystemUiVisibility(dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        build();
        loadApps("");
    }
    private void applyPalette() {
        bg = dark ? Color.rgb(15,18,27) : Color.rgb(241,244,250);
        fg = dark ? Color.WHITE : Color.rgb(26,31,43);
        tile = dark ? Color.rgb(37,43,57) : Color.WHITE;
    }
    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private TextView text(String value, int size, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextColor(fg); t.setTextSize(size);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t;
    }
    private void build() {
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18,22,18,12); root.setBackgroundColor(bg);
        TextView brand=text("K A S R A",15,true); brand.setTextColor(Color.rgb(205,185,135)); brand.setGravity(Gravity.CENTER);
        root.addView(brand,new LinearLayout.LayoutParams(-1,36));
        TextView clock=text(new java.text.SimpleDateFormat("HH:mm",Locale.getDefault()).format(new Date()),52,false);
        clock.setGravity(Gravity.CENTER); root.addView(clock,new LinearLayout.LayoutParams(-1,82));
        TextView date=text(android.text.format.DateFormat.format("EEEE, d MMMM",new Date()).toString(),14,false);
        date.setGravity(Gravity.CENTER); date.setAlpha(.65f); root.addView(date,new LinearLayout.LayoutParams(-1,30));
        search=new EditText(this); search.setSingleLine(true); search.setTextColor(fg); search.setHintTextColor(fg & 0x66ffffff);
        search.setHint("جستجوی برنامه‌ها"); search.setPadding(16,4,16,4); search.setBackground(rounded(tile,28));
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,48); sp.setMargins(0,18,0,12); root.addView(search,sp);
        TextView section=text("برنامه‌های من",20,true); section.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        root.addView(section,new LinearLayout.LayoutParams(-1,42));
        ScrollView scroll=new ScrollView(this); grid=new LinearLayout(this); grid.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(grid); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout dock=new LinearLayout(this); dock.setGravity(Gravity.CENTER); dock.setPadding(6,8,6,8); dock.setBackground(rounded(tile,28));
        TextView cc=text("◉   کنترل سنتر",15,true); cc.setGravity(Gravity.CENTER);
        cc.setOnClickListener(v->startActivity(new Intent(this,ControlCenterActivity.class)));
        dock.addView(cc,new LinearLayout.LayoutParams(-1,48));
        LinearLayout.LayoutParams dp=new LinearLayout.LayoutParams(-1,56); dp.setMargins(0,10,0,0); root.addView(dock,dp);
        setContentView(root);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int st,int c,int a) {}
            public void onTextChanged(CharSequence s,int st,int before,int count) { loadApps(s.toString()); }
            public void afterTextChanged(Editable e) {}
        });
    }
    private void loadApps(String query) {
        grid.removeAllViews();
        Intent intent=new Intent(Intent.ACTION_MAIN,null); intent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> found=getPackageManager().queryIntentActivities(intent,0);
        Collections.sort(found,(a,b)->a.loadLabel(getPackageManager()).toString().compareToIgnoreCase(b.loadLabel(getPackageManager()).toString()));
        int count=0;
        for (ResolveInfo app:found) {
            String label=app.loadLabel(getPackageManager()).toString();
            if (!label.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT))) continue;
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(10,6,12,6); row.setBackground(rounded(tile,20));
            LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,58); rp.setMargins(0,3,0,3);
            ImageView icon=new ImageView(this); icon.setImageDrawable(app.loadIcon(getPackageManager())); row.addView(icon,new LinearLayout.LayoutParams(38,38));
            TextView name=text(label,17,false); name.setPadding(12,0,0,0); row.addView(name,new LinearLayout.LayoutParams(0,-2,1));
            row.setOnClickListener(v->{ Intent launch=getPackageManager().getLaunchIntentForPackage(app.activityInfo.packageName); if(launch!=null) startActivity(launch); });
            row.setOnLongClickListener(v->{ Intent details=new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS); details.setData(android.net.Uri.parse("package:"+app.activityInfo.packageName)); startActivity(details); return true; });
            grid.addView(row,rp); count++;
        }
        if(count==0){ TextView empty=text("برنامه‌ای پیدا نشد",15,false); empty.setGravity(Gravity.CENTER); grid.addView(empty,new LinearLayout.LayoutParams(-1,90)); }
    }
}
