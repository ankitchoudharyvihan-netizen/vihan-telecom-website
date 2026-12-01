package com.vihan.telecom;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final String SB_URL = "https://bemjmqaubvykkhfmleei.supabase.co";
    private static final String SB_KEY = "sb_publishable_5vIEWlf16ymzIIgkscp9ww_Px3Az2qv";
    private static final String PREF = "vihan_plus_session";
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private SharedPreferences prefs;
    private String accessToken = "", userName = "VIHAN User", userRole = "employee";
    private JSONArray sites = new JSONArray();\n    private boolean sitesLoaded = false;
    private LinearLayout root, body;
    private int navy = Color.rgb(5,22,52), blue = Color.rgb(0,105,220), cyan = Color.rgb(0,190,240);

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences(PREF, MODE_PRIVATE);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(Color.rgb(3,13,33));
        accessToken = prefs.getString("access_token", "");
        userName = prefs.getString("full_name", "VIHAN User");
        userRole = prefs.getString("role", "employee");
        if (!accessToken.isEmpty()) showDashboard(); else showLogin();
    }

    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius); return d;
    }
    private GradientDrawable gradient(int a, int b, int radius) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{a,b});
        d.setCornerRadius(radius); return d;
    }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private LinearLayout column() { LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout row() { LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    private void pad(View v,int n){v.setPadding(n,n,n,n);}
    private void base(String title) {
        root=column(); root.setBackgroundColor(Color.rgb(241,246,253));
        setContentView(root);
        LinearLayout top=row(); top.setPadding(18,14,18,14); top.setBackground(gradient(navy,Color.rgb(9,56,112),0));
        ImageView logo=logo(42); top.addView(logo,new LinearLayout.LayoutParams(42,42));
        LinearLayout brand=column(); TextView name=text("VIHAN+",21,Color.WHITE,true); brand.addView(name); brand.addView(text(title,11,0xffb9e6ff,false));
        LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,-2,1); bp.leftMargin=12; top.addView(brand,bp);
        TextView profile=text("●",20,0xff57e3b5,true); top.addView(profile);
        root.addView(top);
        body=column(); body.setPadding(16,16,16,22);
        ScrollView sc=new ScrollView(this); sc.setFillViewport(true); sc.addView(body);
        root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
    }
    private ImageView logo(int size) {
        ImageView iv=new ImageView(this);
        try { InputStream in=getAssets().open("vihan_launcher_icon.b64"); ByteArrayOutputStream out=new ByteArrayOutputStream(); byte[] b=new byte[4096]; int n; while((n=in.read(b))>0)out.write(b,0,n); in.close(); byte[] raw=Base64.decode(out.toString("UTF-8").trim(),Base64.DEFAULT); iv.setImageBitmap(android.graphics.BitmapFactory.decodeByteArray(raw,0,raw.length)); }
        catch(Exception ignored) { iv.setImageResource(android.R.mipmap.sym_def_app_icon); }
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER); iv.setBackground(bg(Color.WHITE,100)); iv.setPadding(3,3,3,3); return iv;
    }
    private void showLogin() {
        root=column(); root.setGravity(Gravity.CENTER); root.setPadding(22,24,22,24);
        root.setBackground(gradient(Color.rgb(2,18,48),Color.rgb(0,87,172),0)); setContentView(root);
        LinearLayout hero=column(); hero.setGravity(Gravity.CENTER); hero.setPadding(0,12,0,22);
        hero.addView(logo(132),new LinearLayout.LayoutParams(132,132));
        TextView title=text("VIHAN+",34,Color.WHITE,true); title.setGravity(Gravity.CENTER); title.setPadding(0,14,0,2); hero.addView(title);
        TextView sub=text("TELECOM OPERATIONS PLATFORM",11,0xffd4edff,true); sub.setGravity(Gravity.CENTER); hero.addView(sub);
        root.addView(hero);
        LinearLayout card=column(); card.setPadding(22,22,22,22); card.setBackground(bg(Color.WHITE,28));
        TextView sign=text("Welcome Back",24,navy,true); card.addView(sign);
        TextView hint=text("Sign in to your workspace",13,0xff6b7890,false); hint.setPadding(0,4,0,12); card.addView(hint);
        EditText email=new EditText(this); email.setSingleLine(true); email.setHint("Email address"); email.setInputType( android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS); styleField(email); card.addView(email);
        EditText pass=new EditText(this); pass.setSingleLine(true); pass.setHint("Password"); pass.setInputType(129); styleField(pass); LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(-1,-2); mp.topMargin=10; card.addView(pass,mp);
        TextView error=text("",12,Color.RED,false); error.setPadding(0,8,0,0); card.addView(error);
        Button login=button("SIGN IN"); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,52); lp.topMargin=16; card.addView(login,lp);
        login.setOnClickListener(v->{String e=email.getText().toString().trim(),p=pass.getText().toString(); if(e.isEmpty()||p.isEmpty()){error.setText("Email aur password enter karein.");return;} login.setEnabled(false);login.setText("Signing in…");error.setText(""); io.execute(()->{try{JSONObject auth=new JSONObject();auth.put("email",e);auth.put("password",p);JSONObject result=request("POST","/auth/v1/token?grant_type=password",auth.toString(),null);String token=result.getString("access_token");String uid=result.getJSONObject("user").getString("id");JSONArray prof=requestArray("GET","/rest/v1/profiles?id=eq."+uid+"&select=full_name,role,is_active",null,token);if(prof.length()==0)throw new Exception("Profile not found. Admin se account access check karwayein.");JSONObject pr=prof.getJSONObject(0);if(!pr.optBoolean("is_active",true))throw new Exception("Account inactive hai.");accessToken=token;userName=pr.optString("full_name",e);userRole=pr.optString("role","employee");prefs.edit().putString("access_token",token).putString("full_name",userName).putString("role",userRole).apply();runOnUiThread(()->showDashboard());}catch(Exception ex){runOnUiThread(()->{login.setEnabled(true);login.setText("SIGN IN");error.setText(message(ex));});}});});
        root.addView(card,new LinearLayout.LayoutParams(-1,-2));
        TextView foot=text("Connect  •  Manage  •  Grow\nVIHAN TELECOM SERVICES",12,0xffd4edff,false);foot.setGravity(Gravity.CENTER);foot.setPadding(0,22,0,0);root.addView(foot);
    }
    private void styleField(EditText e){e.setTextSize(15);e.setPadding(14,8,14,8);e.setBackground(bg(0xfff2f6fc,14));}
    private Button button(String label){Button b=new Button(this);b.setText(label);b.setTextColor(Color.WHITE);b.setTextSize(14);b.setTypeface(null,Typeface.BOLD);b.setAllCaps(false);b.setBackground(gradient(blue,navy,14));return b;}
    private void showDashboard(){
        base("Telecom Management");
        TextView hello=text("Hello, "+userName,22,Color.WHITE,true); hello.setPadding(18,18,18,4);
        LinearLayout welcome=column();welcome.setPadding(18,16,18,18);welcome.setBackground(gradient(Color.rgb(4,40,88),Color.rgb(0,105,190),18));
        welcome.addView(hello);welcome.addView(text("Your Connectivity. Our Responsibility.",12,0xffc8eaff,false));
        TextView tower=text("📡     NETWORK OPERATIONS     •     VIHAN+",13,0xff83e7ff,true);tower.setPadding(18,18,0,0);welcome.addView(tower);
        body.addView(welcome);
        TextView section=text("OVERVIEW",12,0xff65758c,true);section.setPadding(2,20,0,10);body.addView(section);
        LinearLayout metrics=row();metrics.addView(metric("Sites",String.valueOf(sites.length()),0xff0879dc),new LinearLayout.LayoutParams(0,92,1));metrics.addView(metric("Role",userRole.toUpperCase(),0xff078c78),new LinearLayout.LayoutParams(0,92,1));body.addView(metrics);
        TextView modules=text("BUSINESS MODULES",13,navy,true);modules.setPadding(2,22,0,10);body.addView(modules);
        String[][] items={{"📡","Sites & Projects"},{"🧾","PO & Invoices"},{"👥","Employees"},{"📍","GPS Attendance"},{"🚗","Vehicle KM"},{"📦","Warehouse Inventory"},{"📊","Expenses & Profit"},{"⚡","EB / Meter Tracking"},{"📈","Reports & Backup"},{"⚙","Settings"}};
        for(int i=0;i<items.length;i+=2){LinearLayout r=row();r.addView(tile(items[i][0],items[i][1]),new LinearLayout.LayoutParams(0,105,1));if(i+1<items.length)r.addView(tile(items[i+1][0],items[i+1][1]),new LinearLayout.LayoutParams(0,105,1));body.addView(r);}
        TextView logout=text("Sign out",14,0xffc34242,true);logout.setGravity(Gravity.CENTER);logout.setPadding(0,22,0,14);logout.setOnClickListener(v->{prefs.edit().clear().apply();accessToken="";showLogin();});body.addView(logout);
        if (!sitesLoaded) io.execute(()->{try{JSONArray data=requestArray("GET","/rest/v1/sites?select=id&limit=1000",null,accessToken);sites=data;sitesLoaded=true;runOnUiThread(()->showDashboard());}catch(Exception ignored){sitesLoaded=true;}});
    }
    private View metric(String label,String value,int color){LinearLayout c=column();c.setPadding(14,12,10,10);c.setBackground(bg(Color.WHITE,16));TextView a=text(label,12,0xff6e7d92,false),b=text(value,22,color,true);c.addView(a);c.addView(b);return c;}
    private View tile(String icon,String label){LinearLayout c=column();c.setGravity(Gravity.CENTER);c.setPadding(8,10,8,10);c.setBackground(bg(Color.WHITE,17));TextView i=text(icon,27,blue,true);i.setGravity(Gravity.CENTER);c.addView(i);TextView t=text(label,13,navy,true);t.setGravity(Gravity.CENTER);t.setPadding(0,7,0,0);c.addView(t);c.setOnClickListener(v->openModule(label));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,1);p.setMargins(0,0,10,10);c.setElevation(3);return c;}
    private void openModule(String module){
        base(module);
        TextView heading=text(module,23,navy,true);body.addView(heading);
        TextView caption=text("VIHAN+  /  "+module.toUpperCase(),10,0xff6c829b,true);caption.setPadding(0,4,0,14);body.addView(caption);
        if(module.equals("Sites & Projects")){loadSitesScreen();return;}
        LinearLayout info=column();info.setPadding(18,18,18,18);info.setBackground(bg(Color.WHITE,16));
        info.addView(text("Native "+module+" screen",18,navy,true));
        info.addView(text("This screen is part of the VIHAN+ Android app. Its live records and actions are being connected to the existing Supabase data model.",13,0xff687991,false));
        body.addView(info);
        Button back=button("BACK TO DASHBOARD");LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,50);p.topMargin=18;body.addView(back,p);back.setOnClickListener(v->showDashboard());
    }
    private void loadSitesScreen(){
        TextView loading=text("Loading sites from cloud…",14,0xff62758d,false);body.addView(loading);
        io.execute(()->{try{JSONArray data=requestArray("GET","/rest/v1/sites?select=code,name,client,status,allocation_date,completion_date&order=created_at.desc&limit=200",null,accessToken);runOnUiThread(()->{body.removeView(loading);if(data.length()==0){body.addView(text("No sites found.",14,0xff65758c,false));return;}for(int i=0;i<data.length();i++){JSONObject s=data.optJSONObject(i);LinearLayout c=column();c.setPadding(14,12,14,12);c.setBackground(bg(Color.WHITE,14));String title=s.optString("code")+"  •  "+s.optString("name");c.addView(text(title,15,navy,true));c.addView(text(s.optString("client")+"  |  "+s.optString("status","Pending"),12,0xff6a7b91,false));body.addView(c);LinearLayout.LayoutParams p=(LinearLayout.LayoutParams)c.getLayoutParams();p.bottomMargin=9;c.setLayoutParams(p);}});}catch(Exception ex){runOnUiThread(()->loading.setText("Cloud data load failed: "+message(ex)));}});
        Button back=button("BACK TO DASHBOARD");LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,50);p.topMargin=15;body.addView(back,p);back.setOnClickListener(v->showDashboard());
    }
    private JSONObject request(String method,String path,String payload,String token)throws Exception{
        HttpURLConnection c=(HttpURLConnection)new URL(SB_URL+path).openConnection();c.setRequestMethod(method);c.setConnectTimeout(15000);c.setReadTimeout(20000);c.setRequestProperty("apikey",SB_KEY);c.setRequestProperty("Authorization","Bearer "+(token==null?SB_KEY:token));c.setRequestProperty("Content-Type","application/json");c.setRequestProperty("Accept","application/json");
        if(payload!=null){c.setDoOutput(true);try(OutputStream o=c.getOutputStream()){o.write(payload.getBytes(StandardCharsets.UTF_8));}}
        int code=c.getResponseCode();InputStream in=code>=200&&code<300?c.getInputStream():c.getErrorStream();String response=read(in);c.disconnect();if(code<200||code>=300)throw new Exception(parseError(response));return new JSONObject(response);
    }
    private JSONArray requestArray(String method,String path,String payload,String token)throws Exception{
        HttpURLConnection c=(HttpURLConnection)new URL(SB_URL+path).openConnection();c.setRequestMethod(method);c.setConnectTimeout(15000);c.setReadTimeout(20000);c.setRequestProperty("apikey",SB_KEY);c.setRequestProperty("Authorization","Bearer "+(token==null?SB_KEY:token));c.setRequestProperty("Accept","application/json");if(payload!=null){c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");try(OutputStream o=c.getOutputStream()){o.write(payload.getBytes(StandardCharsets.UTF_8));}}
        int code=c.getResponseCode();InputStream in=code>=200&&code<300?c.getInputStream():c.getErrorStream();String response=read(in);c.disconnect();if(code<200||code>=300)throw new Exception(parseError(response));return new JSONArray(response);
    }
    private String read(InputStream in)throws Exception{if(in==null)return "";ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[4096];int n;while((n=in.read(b))>0)out.write(b,0,n);return out.toString("UTF-8");}
    private String parseError(String s){try{JSONObject j=new JSONObject(s);return j.optString("msg",j.optString("message",j.optString("error_description",s)));}catch(Exception e){return s;}}
    private String message(Exception e){return e.getMessage()==null?"Unexpected error":e.getMessage();}
    @Override public void onBackPressed(){showDashboard();}
    @Override protected void onDestroy(){super.onDestroy();io.shutdown();}
}
