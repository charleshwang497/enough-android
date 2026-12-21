package io.github.charleshwang497.enough;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.net.*;
import java.io.*;
import java.util.*;
import java.time.LocalDate;
import org.json.*;
import static io.github.charleshwang497.enough.Digest.*;

public class Main extends Activity {
    SharedPreferences p;
    LinearLayout page;
    ScrollView scroll;
    boolean busy;
    String today(){return LocalDate.now().toString();}
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    String get(String k){return p.getString(k,"");}
    public void onCreate(Bundle state){
        super.onCreate(state);
        p=getSharedPreferences("enough",0);
        scroll=new ScrollView(this);
        scroll.setBackgroundColor(0xfff4f5ed);
        getWindow().setStatusBarColor(0xff184d41);
        page=new LinearLayout(this);
        page.setOrientation(1);
        page.setPadding(dp(22),dp(30),dp(22),dp(40));
        scroll.addView(page); setContentView(scroll); home();
    }
    void reset(){
        page.removeAllViews(); scroll.scrollTo(0,0);
        label("E N O U G H    /    "+today(),13);
    }
    TextView label(String s,int size){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size);
        t.setTextColor(0xff184d41); t.setLineSpacing(dp(3),1);
        t.setPadding(0,dp(8),0,dp(8)); page.addView(t); return t;
    }
    void action(String s, View.OnClickListener f){
        Button b=new Button(this); b.setText(s); b.setAllCaps(false);
        GradientDrawable bg=new GradientDrawable(); bg.setColor(0xff184d41); bg.setCornerRadius(dp(14));
        b.setBackground(bg); b.setTextColor(0xffffffff); b.setOnClickListener(f);
        LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,dp(50)); l.topMargin=dp(8); page.addView(b,l);
    }
    EditText edit(String title,String key,String initial){
        label(title,16); EditText e=new EditText(this); e.setText(p.getString(key,initial)); e.setTextSize(15); page.addView(e); return e;
    }
    void settings(){
        reset(); label("我的关注",30);
        EditText sources=edit("HTTPS 订阅地址 · 每行一个，最多 8 个","sources","https://github.com/RSSNext/Folo/releases.atom\nhttps://github.com/ReadYouApp/ReadYou/releases.atom");
        EditText terms=edit("关注词 · 逗号分隔，留空看全部","terms","");
        EditText blocked=edit("屏蔽词 · 任意命中即隐藏","blocked","");
        EditText mins=edit("每日简报预算 · 1 至 15 分钟","mins","3");
        mins.setInputType(2);
        label("仅手动获取。生成后当天不再补充，新设置次日生效。只添加可信公开源。",14);
        action("保存关注",v->{
            String urls=sources.getText().toString().trim();
            String[] lines=urls.split("\n");
            if(lines.length>8){toast("最多 8 个源");return;}
            for(String line:lines)if(!secure(line.trim())){toast("请检查 HTTPS 地址及空行");return;}
            String m=mins.getText().toString();
            if(!m.matches("[1-9]|1[0-5]")){toast("请输入 1 到 15");return;}
            p.edit().putString("sources",urls).putString("terms",terms.getText().toString())
             .putString("blocked",blocked.getText().toString()).putString("mins",m).apply();home();
        });
        action("取消",v->home());
    }
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    Set<String> seen(){return new HashSet<>(p.getStringSet("seen",Collections.emptySet()));}
    void home(){
        reset();label("今日简报",32);
        if(get("sources").isEmpty()){
            label("只读你关心的事。\n先选择订阅源，再为今天留几分钟。",18);
            action("设置关注",v->settings());return;
        }
        if(!today().equals(get("date"))){
            label("每天一份，最多 10 条 · "+get("mins")+" 分钟",16);
            action("生成今日简报",v->fetch());
        }else try{
            JSONArray rows=new JSONArray(get("rows"));
            label(get("report"),14);
            Set<String> history=seen();
            int left=0;
            for(int i=0;i<rows.length();i++){
                JSONArray r=rows.getJSONArray(i);
                String url=r.getString(1), key=r.getString(2);
                if(history.contains(url)||history.contains(key))continue;
                left++;
                label("\n"+Uri.parse(url).getHost()+"  ·  "+r.getString(3),13);
                label(r.getString(0),22);
                if(!r.getString(4).isEmpty())label("摘录  "+r.getString(4),16);
                action("查看原文 ↗",v->{
                    try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}
                    catch(ActivityNotFoundException e){toast("未找到浏览器");}
                });
                action("读完这条",v->{
                    Set<String> h=seen();h.add(url);h.add(key);
                    p.edit().putStringSet("seen",h).apply();home();
                });
            }
            if(left==0)label("今天的简报已读完。\n明天见。",22);
        }catch(JSONException e){label("简报读取失败",16);}
        label(" ",12);action("管理关注与预算",v->settings());
    }
    List<Item> read(String source)throws Exception{
        HttpURLConnection c=(HttpURLConnection)new URL(source).openConnection();
        c.setConnectTimeout(5000); c.setReadTimeout(6000); c.setInstanceFollowRedirects(false);
        try{
            if(c.getResponseCode()!=200)throw new IOException();
            try(InputStream in=c.getInputStream()){
                ByteArrayOutputStream buf=new ByteArrayOutputStream();
                byte[] bytes=new byte[8192]; int n;
                while((n=in.read(bytes))!=-1){
                    if(buf.size()+n>2000000)throw new IOException();
                    buf.write(bytes,0,n);
                }
                String xml=buf.toString("UTF-8");
                if(xml.contains("<!DOCTYPE")||xml.indexOf(0)>=0)throw new IOException();
                return parse(new ByteArrayInputStream(xml.getBytes("UTF-8")));
            }
        }finally{c.disconnect();}
    }
    void fetch(){
        if(busy)return;
        busy=true;reset();label("正在整理订阅…",24);
        new Thread(()->{
            List<Item> all=new ArrayList<>();
            String failures="";
            for(String line:get("sources").split("\n")){
                try{all.addAll(read(line.trim()));}
                catch(Exception e){failures+="\n获取失败 · "+Uri.parse(line.trim()).getHost();}
            }
            int minutes=Integer.parseInt(get("mins"));
            JSONArray rows=new JSONArray();int time=0;
            for(Item x:select(all,get("terms"),get("blocked"),seen(),minutes*60)){
                rows.put(new JSONArray().put(x.title).put(x.url).put(x.key()).put(x.reason)
                  .put(x.body.length()>180?x.body.substring(0,180)+"…":x.body));
                time+=x.seconds;
            }
            String report="获取 "+all.size()+" 条 · 入选 "+rows.length()+" 条 · 约 "+time+" 秒"+failures;
            runOnUiThread(()->{
                busy=false;if(isDestroyed()||isFinishing())return;
                if(rows.length()>0)p.edit().putString("date",today()).putString("rows",rows.toString()).putString("report",report).apply();
                home();if(rows.length()==0)label(report+"\n暂无匹配内容，可更换订阅或稍后重试。",16);
            });
        }).start();
    }
}
