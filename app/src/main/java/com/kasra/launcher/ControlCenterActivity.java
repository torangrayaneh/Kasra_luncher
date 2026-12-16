package com.kasra.launcher;

import android.app.*;
import android.os.*;
import android.content.*;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;

public class ControlCenterActivity extends Activity {
    private int fg,tile,bg; private LinearLayout root; private boolean dark;
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        dark=getSharedPreferences("kasra",MODE_PRIVATE).getBoolean("dark",true);
        bg=dark?Color.rgb(15,18,27):Color.rgb(241,244,250); fg=dark?Color.WHITE:Color.rgb(26,31,43);
        tile=dark?Color.rgb(37,43,57):Color.WHITE;
        getWindow().setStatusBarColor(bg); getWindow().setNavigationBarColor(bg);
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(22,28,22,20); root.setBackgroundColor(bg);
        TextView title=new TextView(this); title.setText("کنترل سنتر"); title.setTextSize(27); title.setTextColor(fg); title.setTypeface(null,Typeface.BOLD);
        root.addView(title,new LinearLayout.LayoutParams(-1,64));
        addButton("اینترنت و وای‌فای",Settings.Panel.ACTION_INTERNET_CONNECTIVITY);
        addButton("بلوتوث",Settings.ACTION_BLUETOOTH_SETTINGS);
        addButton("صدا",Settings.ACTION_SOUND_SETTINGS);
        addButton("نمایشگر و روشنایی",Settings.ACTION_DISPLAY_SETTINGS);
        addButton("تنظیمات گوشی",Settings.ACTION_SETTINGS);
        Button theme=new Button(this); theme.setText(dark?"فعال‌کردن حالت روشن":"فعال‌کردن حالت تیره");
        theme.setOnClickListener(v->{getSharedPreferences("kasra",MODE_PRIVATE).edit().putBoolean("dark",!dark).apply();recreate();});
        root.addView(theme,new LinearLayout.LayoutParams(-1,58));
        Button done=new Button(this); done.setText("بازگشت به صفحه اصلی"); done.setOnClickListener(v->finish());
        root.addView(done,new LinearLayout.LayoutParams(-1,58)); setContentView(root);
    }
    private void addButton(String label,String action) {
        Button b=new Button(this); b.setText(label); b.setTextColor(fg); b.setAllCaps(false);
        GradientDrawable d=new GradientDrawable(); d.setColor(tile); d.setCornerRadius(28); b.setBackground(d);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,62); p.setMargins(0,7,0,7); root.addView(b,p);
        b.setOnClickListener(v->{try{startActivity(new Intent(action));}catch(Exception e){startActivity(new Intent(Settings.ACTION_SETTINGS));}});
    }
}
