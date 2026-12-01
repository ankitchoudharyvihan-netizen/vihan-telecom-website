package com.vihan.telecom;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.widget.FrameLayout;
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
    private JSONArray sites = new JSONArray();
    private boolean sitesLoaded = false;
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
        showSplash();
    }

    private void showSplash(){
        FrameLayout frame=new FrameLayout(this);
        frame.addView(new SplashArtwork(this),new FrameLayout.LayoutParams(-1,-1));
        LinearLayout content=column();content.setGravity(Gravity.CENTER);content.setPadding(28,24,28,28);
        ImageView mark=logo(142);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(142,142);lp.bottomMargin=16;content.addView(mark,lp);
        TextView brand=text("VIHAN+",38,Color.WHITE,true);brand.setGravity(Gravity.CENTER);content.addView(brand);
        TextView sub=text("TELECOM SERVICES",13,0xffbfe9ff,true);sub.setGravity(Gravity.CENTER);sub.setPadding(0,5,0,0);content.addView(sub);
        TextView slogan=text("Your Connectivity.\\nOur Responsibility.",16,0xffe5f4ff,true);slogan.setGravity(Gravity.CENTER);slogan.setPadding(0,20,0,24);content.addView(slogan);
        ProgressBar progress=new ProgressBar(this);content.addView(progress,new LinearLayout.LayoutParams(34,34));
        TextView loading=text("Loading…",12,0xffd5eaff,true);loading.setPadding(0,8,0,0);content.addView(loading);
        frame.addView(content,new FrameLayout.LayoutParams(-1,-1));setContentView(frame);
        new android.os.Handler().postDelayed(()->{if(!isFinishing()){if(!accessToken.isEmpty())showDashboard();else showLogin();}},1400);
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
        FrameLayout screen=new FrameLayout(this);screen.addView(new LoginArtwork(this),new FrameLayout.LayoutParams(-1,-1));
        root=column();root.setGravity(Gravity.CENTER_HORIZONTAL);root.setPadding(22,18,22,18);root.setBackgroundColor(Color.TRANSPARENT);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.addView(root);screen.addView(scroll,new FrameLayout.LayoutParams(-1,-1));setContentView(screen);
        LinearLayout brand=column();brand.setGravity(Gravity.CENTER);brand.setPadding(0,8,0,18);
        ImageView mark=logo(104);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(104,104);lp.bottomMargin=4;brand.addView(mark,lp);
        TextView name=text("VIHAN+",34,0xff071d58,true);name.setGravity(Gravity.CENTER);brand.addView(name);
        TextView sub=text("Telecom Services",17,0xff071d58,true);sub.setGravity(Gravity.CENTER);brand.addView(sub);
        TextView tagline=text("Your Connectivity. Our Responsibility.",12,0xff071d58,true);tagline.setGravity(Gravity.CENTER);tagline.setPadding(0,5,0,0);brand.addView(tagline);root.addView(brand);
        LinearLayout card=column();card.setPadding(18,17,18,18);card.setBackground(bg(0xfffbfdff,22));card.setElevation(8);
        TextView loginTitle=text("♟  Login",22,0xff071d58,true);loginTitle.setGravity(Gravity.CENTER);loginTitle.setPadding(0,0,0,12);card.addView(loginTitle);
        EditText email=new EditText(this);email.setSingleLine(true);email.setHint("Email / Username");email.setTextSize(15);email.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);styleField(email);email.setGravity(Gravity.CENTER_VERTICAL);email.setIncludeFontPadding(true);email.setTextColor(0xff10254a);email.setHintTextColor(0xff77849a);email.setMinHeight(dp(52));
        LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,dp(54));fp.bottomMargin=dp(8);card.addView(email,fp);
        EditText pass=new EditText(this);pass.setSingleLine(true);pass.setHint("Password");pass.setTextSize(15);pass.setInputType(129);styleField(pass);pass.setGravity(Gravity.CENTER_VERTICAL);pass.setIncludeFontPadding(true);pass.setTextColor(0xff10254a);pass.setHintTextColor(0xff77849a);pass.setMinHeight(dp(52));card.addView(pass,new LinearLayout.LayoutParams(-1,dp(54)));
        LinearLayout options=row();CheckBox remember=new CheckBox(this);remember.setText("Remember Me");remember.setTextSize(11);remember.setTextColor(0xff263d69);remember.setChecked(true);options.addView(remember,new LinearLayout.LayoutParams(0,-2,1));
        TextView forgot=text("Forgot Password?",11,0xff0759c9,true);options.addView(forgot);card.addView(options);
        TextView error=text("",12,0xffc62828,false);error.setPadding(2,4,0,0);card.addView(error);
        TextView sign=text("Sign In",16,Color.WHITE,true);sign.setGravity(Gravity.CENTER);sign.setIncludeFontPadding(true);sign.setBackground(gradient(0xff0878ed,0xff06204f,14));sign.setClickable(true);sign.setFocusable(true);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(52));bp.topMargin=dp(8);card.addView(sign,bp);
        sign.setOnClickListener(v->{String e=email.getText().toString().trim(),p=pass.getText().toString();if(e.isEmpty()||p.isEmpty()){error.setText("Please enter email and password.");return;}sign.setEnabled(false);sign.setText("Signing in…");io.execute(()->{try{JSONObject auth=new JSONObject();auth.put("email",e);auth.put("password",p);JSONObject result=request("POST","/auth/v1/token?grant_type=password",auth.toString(),null);String token=result.getString("access_token");String uid=result.getJSONObject("user").getString("id");JSONArray prof=requestArray("GET","/rest/v1/profiles?id=eq."+uid+"&select=full_name,role,is_active",null,token);if(prof.length()==0)throw new Exception("Profile not found. Contact administrator.");JSONObject pr=prof.getJSONObject(0);if(!pr.optBoolean("is_active",true))throw new Exception("Your account is inactive.");accessToken=token;userName=pr.optString("full_name",e);userRole=pr.optString("role","employee");prefs.edit().putString("access_token",token).putString("full_name",userName).putString("role",userRole).apply();runOnUiThread(()->showDashboard());}catch(Exception ex){runOnUiThread(()->{sign.setEnabled(true);sign.setText("Sign In");error.setText(message(ex));});}});});
        root.addView(card,new LinearLayout.LayoutParams(-1,-2));
        TextView copyright=text("© 2026 VIHAN Telecom Services",10,0xff123a78,true);copyright.setGravity(Gravity.CENTER);copyright.setPadding(0,14,0,0);root.addView(copyright);
    }
    private int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    private void styleField(EditText e){e.setTextSize(15);e.setPadding(dp(14),dp(6),dp(14),dp(6));e.setBackground(bg(0xfff2f6fc,14));e.setMinimumHeight(dp(52));e.setBackgroundTintList(null);}
    private Button button(String label){Button b=new Button(this);b.setText(label);b.setTextColor(Color.WHITE);b.setTextSize(14);b.setTypeface(null,Typeface.BOLD);b.setAllCaps(false);b.setBackground(gradient(blue,navy,14));return b;}
    private void showDashboard(){
        root=column();root.setBackgroundColor(0xffeef4fc);setContentView(root);
        LinearLayout top=row();top.setPadding(16,12,16,12);top.setBackground(gradient(0xff061b4b,0xff073b83,0));
        TextView menu=text("☰",27,Color.WHITE,true);top.addView(menu,new LinearLayout.LayoutParams(42,48));menu.setGravity(Gravity.CENTER);
        menu.setOnClickListener(v->showDrawer());
        top.addView(logo(46),new LinearLayout.LayoutParams(46,46));
        LinearLayout brand=column();brand.setPadding(10,0,0,0);brand.addView(text("VIHAN+",20,Color.WHITE,true));brand.addView(text("Telecom Services",11,0xffd9eaff,false));
        top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView bell=text("♟",22,Color.WHITE,true);bell.setPadding(8,0,8,0);top.addView(bell);
        root.addView(top);

        body=column();body.setPadding(14,14,14,8);
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.addView(body);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));

        LinearLayout welcome=row();welcome.setPadding(15,14,14,14);welcome.setBackground(bg(0xfff9fbff,20));welcome.setElevation(3);
        TextView avatar=text("●",32,0xff164c9b,true);avatar.setGravity(Gravity.CENTER);welcome.addView(avatar,new LinearLayout.LayoutParams(52,52));
        LinearLayout who=column();who.setPadding(10,0,0,0);who.addView(text("Welcome Back,",13,navy,true));who.addView(text(userName,19,navy,true));
        welcome.addView(who,new LinearLayout.LayoutParams(0,-2,1));
        TextView online=text("● Online",12,0xff087c44,true);online.setBackground(bg(0xffc7f8d9,24));online.setPadding(12,9,12,9);welcome.addView(online);
        body.addView(welcome);

        LinearLayout row1=row();row1.setPadding(0,14,0,0);
        row1.addView(statCard("♙","Total Sites",String.valueOf(sites.length()),0xffd7efff,0xff1264bd),new LinearLayout.LayoutParams(0,90,1));
        row1.addView(statCard("✓","Completed",String.valueOf(countSites("complete")),0xffd0f7e9,0xff07975f),new LinearLayout.LayoutParams(0,90,1));
        body.addView(row1);
        LinearLayout row2=row();row2.setPadding(0,9,0,0);
        row2.addView(statCard("◷","Pending",String.valueOf(countSites("pending")),0xffffedcf,0xffd47a00),new LinearLayout.LayoutParams(0,90,1));
        row2.addView(statCard("▤","Invoices","—",0xffe9dcff,0xff7544c5),new LinearLayout.LayoutParams(0,90,1));
        body.addView(row2);

        LinearLayout chart=column();chart.setPadding(14,13,14,14);chart.setBackground(bg(Color.WHITE,16));chart.setElevation(2);
        TextView chartTitle=text("Project Overview",16,navy,true);chart.addView(chartTitle);
        LinearLayout bars=row();bars.setGravity(Gravity.BOTTOM);bars.setPadding(2,14,2,0);
        int[] heights={36,52,70,56,64,82};String[] months={"Jul","Aug","Sep","Oct","Nov","Dec"};
        for(int i=0;i<heights.length;i++){LinearLayout item=column();item.setGravity(Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);View bar=new View(this);bar.setBackground(gradient(0xff1685ff,0xff0751c8,8));item.addView(bar,new LinearLayout.LayoutParams(22,heights[i]));TextView m=text(months[i],10,0xff63758f,false);m.setPadding(0,5,0,0);item.addView(m);bars.addView(item,new LinearLayout.LayoutParams(0,-2,1));}
        chart.addView(bars);body.addView(chart,new LinearLayout.LayoutParams(-1,-2));
        TextView label=text("QUICK ACCESS",12,0xff687c97,true);label.setPadding(3,18,0,8);body.addView(label);
        String[][] items={{"Sites","⌖"},{"Work","⚒"},{"PO & Invoices","▤"},{"Employees","♟"}};
        LinearLayout quick=row();for(String[] item:items){TextView q=text(item[1]+"\n"+item[0],12,navy,true);q.setGravity(Gravity.CENTER);q.setBackground(bg(Color.WHITE,14));q.setPadding(4,12,4,12);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,72,1);p.setMargins(3,0,3,0);quick.addView(q,p);q.setOnClickListener(v->{if(item[0].equals("Sites"))openModule("Sites & Projects");else openModule(item[0]);});}body.addView(quick);

        LinearLayout bottom=row();bottom.setBackground(gradient(0xff061b4b,0xff062d6b,0));String[] tabs={"⌂\nHome","⌖\nSites","⚒\nWork","▥\nReports","●\nProfile"};
        for(int i=0;i<tabs.length;i++){final int n=i;TextView t=text(tabs[i],11,Color.WHITE,true);t.setGravity(Gravity.CENTER);t.setPadding(2,9,2,9);bottom.addView(t,new LinearLayout.LayoutParams(0,58,1));t.setOnClickListener(v->{if(n==1)openModule("Sites & Projects");else if(n==0)showDashboard();else openModule(new String[]{"Home","Sites","Work","Reports","Profile"}[n]);});}
        root.addView(bottom);
        if(!sitesLoaded)io.execute(()->{try{JSONArray data=requestArray("GET","/rest/v1/sites?select=id&limit=1000",null,accessToken);sites=data;sitesLoaded=true;runOnUiThread(()->{if(!isFinishing())showDashboard();});}catch(Exception ignored){sitesLoaded=true;}});
    }
    private int countSites(String statusPart){int count=0;for(int i=0;i<sites.length();i++){JSONObject site=sites.optJSONObject(i);if(site!=null&&site.optString("status","").toLowerCase().contains(statusPart))count++;}return count;}
    private View statCard(String symbol,String label,String value,int bgColor,int accent){
        LinearLayout c=column();c.setGravity(Gravity.CENTER_VERTICAL);c.setPadding(12,9,8,9);c.setBackground(bg(bgColor,16));
        TextView icon=text(symbol,23,accent,true);c.addView(icon);c.addView(text(label,11,navy,true));c.addView(text(value,19,navy,true));return c;
    }
    private void showDrawer(){
        final android.app.Dialog dialog=new android.app.Dialog(this);
        LinearLayout panel=column();panel.setPadding(18,24,18,18);panel.setBackground(gradient(0xff061b4b,0xff073d88,0));
        LinearLayout head=row();head.addView(logo(52),new LinearLayout.LayoutParams(52,52));LinearLayout b=column();b.setPadding(10,0,0,0);b.addView(text("VIHAN+",21,Color.WHITE,true));b.addView(text("Telecom Services",11,0xffd5eaff,false));head.addView(b);panel.addView(head);
        TextView role=text("♛  "+userRole.toUpperCase(),13,0xffffd45c,true);role.setGravity(Gravity.CENTER);role.setPadding(0,20,0,16);panel.addView(role);
        String[] names={"Dashboard","Sites & Projects","PO & Invoices","Employees","GPS Attendance","Vehicle KM","Warehouse Inventory","Expenses & Profit","Reports","Settings","Logout"};
        String[] icons={"⌂","♧","▤","♟","⌖","▣","▦","₹","▥","⚙","⇥"};
        for(int i=0;i<names.length;i++){final String name=names[i];TextView item=text(icons[i]+"    "+name,15,Color.WHITE,true);item.setPadding(14,12,8,12);if(i==0)item.setBackground(bg(0xff0877ed,12));panel.addView(item);item.setOnClickListener(v->{dialog.dismiss();if(name.equals("Logout")){prefs.edit().clear().apply();accessToken="";showLogin();}else if(name.equals("Dashboard"))showDashboard();else openModule(name);});}
        dialog.setContentView(panel);android.view.Window w=dialog.getWindow();if(w!=null){w.setBackgroundDrawableResource(android.R.color.transparent);w.setLayout((int)(getResources().getDisplayMetrics().widthPixels*.78),-1);w.setGravity(Gravity.LEFT|Gravity.CENTER_VERTICAL);}dialog.show();if(dialog.getWindow()!=null)dialog.getWindow().setLayout((int)(getResources().getDisplayMetrics().widthPixels*.78),-1);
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
        LinearLayout filter=row();filter.setPadding(0,6,0,12);
        String[] filters={"All","Completed","Pending","In Progress"};
        final String[] activeFilter={"All"};
        final Runnable[] rerender={null};
        for(String f:filters){TextView t=text(f,11,navy,true);t.setGravity(Gravity.CENTER);t.setBackground(bg(0xffdce9fb,20));t.setPadding(10,10,10,10);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(2,0,2,0);filter.addView(t,p);t.setOnClickListener(v->{activeFilter[0]=f;for(int i=0;i<filter.getChildCount();i++){TextView x=(TextView)filter.getChildAt(i);x.setBackground(bg(0xffdce9fb,20));x.setTextColor(navy);}t.setBackground(bg(0xff1675ed,20));t.setTextColor(Color.WHITE);if(rerender[0]!=null)rerender[0].run();});}filter.getChildAt(0).setBackground(bg(0xff1675ed,20));((TextView)filter.getChildAt(0)).setTextColor(Color.WHITE);body.addView(filter);
        EditText search=new EditText(this);search.setSingleLine(true);search.setHint("Search site ID, name or location");search.setTextSize(13);search.setPadding(12,6,12,6);search.setBackground(bg(Color.WHITE,12));body.addView(search,new LinearLayout.LayoutParams(-1,46));
        TextView loading=text("Loading sites from cloud…",14,0xff62758d,false);loading.setPadding(2,14,0,0);body.addView(loading);
        io.execute(()->{try{
            JSONArray data=requestArray("GET","/rest/v1/sites?select=code,name,client,status,allocation_date,completion_date&order=created_at.desc&limit=200",null,accessToken);
            runOnUiThread(()->{body.removeView(loading);if(data.length()==0){body.addView(text("No sites found.",14,0xff65758c,false));return;}
                LinearLayout list=column();body.addView(list);
                Runnable render=()->{list.removeAllViews();String q=search.getText().toString().toLowerCase();for(int i=0;i<data.length();i++){JSONObject site=data.optJSONObject(i);String code=site.optString("code"),name=site.optString("name"),status=site.optString("status","Pending");String hay=(code+" "+name+" "+site.optString("client")+" "+status).toLowerCase();if(!hay.contains(q))continue;String normalized=status.toLowerCase();if(!activeFilter[0].equals("All")&&!normalized.contains(activeFilter[0].toLowerCase()))continue;
                    LinearLayout card=row();card.setPadding(10,10,10,10);card.setBackground(bg(Color.WHITE,14));card.setElevation(2);
                    TextView tower=text("♜",26,0xff176fd0,true);tower.setGravity(Gravity.CENTER);tower.setBackground(bg(0xffdceeff,10));card.addView(tower,new LinearLayout.LayoutParams(54,58));
                    LinearLayout info=column();info.setPadding(10,0,0,0);info.addView(text("Site ID : "+code,13,navy,true));info.addView(text(name,12,0xff263c5d,true));info.addView(text(site.optString("client"),10,0xff718096,false));card.addView(info,new LinearLayout.LayoutParams(0,-2,1));
                    TextView badge=text(status,10,Color.WHITE,true);badge.setGravity(Gravity.CENTER);badge.setPadding(8,7,8,7);badge.setBackground(bg(status.toLowerCase().contains("complete")?0xff16a765:status.toLowerCase().contains("progress")?0xff1683ed:0xffe78b16,18));card.addView(badge);
                    LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.bottomMargin=9;list.addView(card,cp);
                }};
                rerender[0]=render;render.run();search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int count,int after){}public void onTextChanged(CharSequence s,int st,int before,int count){render.run();}public void afterTextChanged(android.text.Editable e){}});
            });
        }catch(Exception ex){runOnUiThread(()->loading.setText("Cloud data load failed: "+message(ex)));}});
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
    private class SplashArtwork extends View{
        private final Paint p=new Paint(3);
        SplashArtwork(Context c){super(c);}
        @Override protected void onDraw(Canvas canvas){
            super.onDraw(canvas);float w=getWidth(),h=getHeight();
            p.setShader(new android.graphics.LinearGradient(0,0,w,h,0xff020d29,0xff07529a,android.graphics.Shader.TileMode.CLAMP));canvas.drawRect(0,0,w,h,p);p.setShader(null);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);p.setColor(0x553bd6ff);
            for(int i=0;i<4;i++)canvas.drawCircle(w*.78f,h*.34f,48+i*38,p);
            p.setStyle(Paint.Style.FILL);p.setColor(0xff061a3d);
            float ground=h*.91f;
            for(int i=0;i<18;i++){float bw=w/18f,bx=i*bw,bh=(i%6+2)*h*.022f;canvas.drawRect(bx,ground-bh,bx+bw-2,ground,p);}
            p.setColor(0xff0a2e61);canvas.drawRect(0,ground,w,h,p);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);p.setColor(0xff45caff);
            float tx=w*.17f,top=h*.59f;
            Path tower=new Path();tower.moveTo(tx,top);tower.lineTo(tx-48,ground);tower.moveTo(tx,top);tower.lineTo(tx+48,ground);
            tower.moveTo(tx-31,ground*.88f);tower.lineTo(tx+31,ground*.88f);tower.moveTo(tx-22,ground*.94f);tower.lineTo(tx+22,ground*.94f);
            tower.moveTo(tx-14,top+h*.08f);tower.lineTo(tx+14,top+h*.08f);canvas.drawPath(tower,p);
            p.setStrokeWidth(1.5f);canvas.drawLine(tx,top-28,tx,top+10,p);
            p.setStyle(Paint.Style.FILL);p.setColor(0x8845caff);canvas.drawCircle(tx,top-28,4,p);
        }
    }
    private class LoginArtwork extends View{
        private final Paint p=new Paint(3);LoginArtwork(Context c){super(c);}
        @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);float w=getWidth(),h=getHeight();
            p.setShader(new android.graphics.LinearGradient(0,0,w,h,0xfff9fcff,0xff8fc9ff,android.graphics.Shader.TileMode.CLAMP));canvas.drawRect(0,0,w,h,p);p.setShader(null);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);p.setColor(0xff1689ed);Path wave=new Path();wave.moveTo(-20,h*.12f);wave.cubicTo(w*.28f,h*.04f,w*.58f,h*.18f,w+20,h*.02f);canvas.drawPath(wave,p);
            p.setStrokeWidth(2);p.setColor(0x55368eea);for(int i=0;i<3;i++)canvas.drawCircle(w*.78f,h*.68f,50+i*34,p);
            p.setStyle(Paint.Style.FILL);float base=h*.93f;p.setColor(0xff397fc5);for(int i=0;i<15;i++){float bw=w/15f,bx=i*bw,bh=(i%5+2)*h*.012f;canvas.drawRect(bx,base-bh,bx+bw-2,base,p);}
            p.setColor(0xff1256a3);float tx=w*.14f,top=h*.79f;p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.4f);Path tower=new Path();tower.moveTo(tx,top);tower.lineTo(tx-25,base);tower.moveTo(tx,top);tower.lineTo(tx+25,base);tower.moveTo(tx-16,base*.9f);tower.lineTo(tx+16,base*.9f);tower.moveTo(tx-11,base*.95f);tower.lineTo(tx+11,base*.95f);canvas.drawPath(tower,p);p.setStyle(Paint.Style.FILL);
        }
    }
    @Override public void onBackPressed(){showDashboard();}
    @Override protected void onDestroy(){super.onDestroy();io.shutdown();}
}
