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
import android.graphics.*;
import android.graphics.drawable.*;
import android.text.*;
import android.view.inputmethod.InputMethodManager;

public class Main extends Activity {
    static final int INK=0xff143e38, PAPER=0xfff7f5ee, MUTED=0xff536860, SUN=0xffffba77;
    static final String DEFAULTS="https://github.com/RSSNext/Folo/releases.atom\nhttps://github.com/ReadYouApp/ReadYou/releases.atom";
    SharedPreferences p;
    LinearLayout page,nav,container;
    ScrollView scroll;
    boolean busy,checking;
    int tab;
    String version;
    String today(){return LocalDate.now().toString();}
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    String get(String k){return p.getString(k,"");}
    public void onCreate(Bundle state){
        super.onCreate(state);
        p=getSharedPreferences("enough",0);
        try{version=getPackageManager().getPackageInfo(getPackageName(),0).versionName;}
        catch(Exception e){throw new IllegalStateException(e);}
        getWindow().setStatusBarColor(INK); getWindow().setNavigationBarColor(INK);
        LinearLayout root=column(); root.setBackgroundColor(PAPER);
        scroll=new ScrollView(this);page=column();
        page.setPadding(dp(21),dp(22),dp(21),dp(30));scroll.addView(page);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        nav=new LinearLayout(this);nav.setBackgroundColor(INK);root.addView(nav);setContentView(root);
        if(get("sources").isEmpty())intro();else home();
    }
    LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    GradientDrawable round(int color,int radius){
        GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));return g;
    }
    void reset(int index){
        ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(page.getWindowToken(),0);
        tab=index;page.removeAllViews();container=page;scroll.scrollTo(0,0);
        nav.removeAllViews();
        if(index>=0){
            String[] titles={"今日","关注","我的"};
            for(int i=0;i<3;i++){
                final int pos=i;
                TextView t=new TextView(this);t.setGravity(Gravity.CENTER);
                t.setText((pos==tab?"●  ":"")+titles[i]);t.setTextSize(16);
                t.setTextColor(pos==tab?SUN:0xffe5ede7);
                t.setOnClickListener(v->{if(pos==0)home();else if(pos==1)settings();else profile();});
                nav.addView(t,new LinearLayout.LayoutParams(0,dp(60),1));
            }
        }
        page.setAlpha(.45f);page.animate().alpha(1).setDuration(200).start();
        label("E N O U G H     /     知 足                         "+today(),12);
    }
    public void onBackPressed(){
        if(tab==-2){intro();return;} if(tab>0||tab<0&&!get("sources").isEmpty())home();else super.onBackPressed();
    }
    TextView label(String s,int size){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setLineSpacing(dp(3),1);
        t.setTextColor(size<16?MUTED:INK);if(size>=20)t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0,dp(6),0,dp(6));container.addView(t);return t;
    }
    void card(){
        container=column();container.setBackground(round(Color.WHITE,22));
        container.setPadding(dp(18),dp(14),dp(18),dp(18));
        LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,-2);l.topMargin=dp(14);page.addView(container,l);
    }
    void hero(String title,String sub){
        FrameLayout frame=new FrameLayout(this);
        frame.setBackground(round(INK,24));frame.setClipToOutline(true);
        LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,-2);l.setMargins(0,dp(12),0,dp(12));page.addView(frame,l);
        frame.addView(new View(this){
            protected void onDraw(Canvas c){
                Paint brush=new Paint(1);brush.setColor(SUN);
                float x=getWidth()-dp(46),y=getHeight()-dp(52);
                c.drawCircle(x,y,dp(23),brush);
                brush.setColor(INK);c.drawRect(0,y,getWidth(),getHeight(),brush);
                brush.setColor(0xff77a89a);brush.setStrokeWidth(dp(1));
                for(int i=0;i<6;i++)c.drawLine(x-dp(38-i*4),y+dp(i*6+3),getWidth(),y+dp(i*6+3),brush);
            }
        },-1,-1);
        container=column();container.setPadding(dp(20),dp(22),dp(86),dp(22));frame.addView(container);
        label(title,26).setTextColor(PAPER);label(sub,14).setTextColor(0xffc7ded4);container=page;
    }
    void button(String title,boolean primary,View.OnClickListener listener){
        TextView b=new TextView(this);b.setGravity(Gravity.CENTER);b.setText(title);b.setTextSize(16);
        b.setTextColor(primary?Color.WHITE:INK);b.setMinHeight(dp(50));b.setPadding(dp(10),dp(10),dp(10),dp(10));
        b.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x4488aa99),
            round(primary?INK:0xffe7eee7,16),null));b.setOnClickListener(listener);
        LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,-2);l.topMargin=dp(10);container.addView(b,l);
    }
    void action(String s,View.OnClickListener f){button(s,true,f);}
    EditText edit(String title,String key,String initial){
        label(title,15);EditText e=new EditText(this);e.setText(p.getString(key,initial));
        e.setTextSize(16);e.setTextColor(INK);e.setHintTextColor(MUTED);e.setMinHeight(dp(50));
        e.setPadding(dp(12),dp(10),dp(12),dp(10));e.setBackground(round(0xffeeefe9,12));
        container.addView(e);return e;
    }
    void intro(){
        reset(-1);hero("留一点空白","每天一份简报\n读完，回到生活。");
        card();label("01   选来源",18);label("先试试两个开源项目的更新，或换成常看的博客。",15);
        label("02   定时间",18);label("默认每天 3 分钟。关注词留空，就能看到所有主题。",15);
        label("03   读完就停",18);label("手动生成，最多十条。点「读完」后不再补位。",15);
        container=page;
        if(get("sources").isEmpty()){
            action("用示例订阅开始",v->{p.edit().putString("sources",DEFAULTS).putString("mins","3").apply();home();});
            button("自己选择订阅",false,v->settings());
        }else action("回到今日",v->home());
    }
    void profile(){
        reset(2);hero("个人空间","资料只保存在本机");
        card();EditText name=edit("昵称","name","");name.setHint("如何称呼你？");
        EditText goal=edit("阅读目标","goal","");goal.setHint("例如，跟进独立开发工具");
        name.setSingleLine();goal.setSingleLine();
        name.setFilters(new InputFilter[]{new InputFilter.LengthFilter(16)});
        goal.setFilters(new InputFilter[]{new InputFilter.LengthFilter(48)});
        label("目标会显示在首页，筛选规则在「关注」里设置。",14);
        action("保存个人资料",v->{p.edit().putString("name",name.getText().toString().trim())
            .putString("goal",goal.getText().toString().trim()).apply();toast("已保存");home();});
        card();label("Enough   /   "+version,17);
        button("检查更新",false,v->check());
        button("重看入门指南",false,v->intro());
        button("开源项目 ↗",false,v->open("https://github.com/charleshwang497/enough-android"));
    }
    void open(String url){
        try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}
        catch(ActivityNotFoundException e){toast("未找到浏览器");}
    }
    void check(){
        if(checking)return;
        checking=true;toast("正在检查 GitHub 最新版本…");
        new Thread(()->{
            try{
                JSONObject data=new JSONObject(new String(download("https://api.github.com/repos/charleshwang497/enough-android/releases/latest"),"UTF-8"));
                String tag=data.getString("tag_name");
                boolean update=Version.newer(tag,version);
                String link=Version.ROOT+"/download/"+tag+"/Enough.apk";
                JSONArray assets=data.getJSONArray("assets");boolean found=false;
                for(int i=0;i<assets.length();i++)if(link.equals(assets.getJSONObject(i).optString("browser_download_url")))found=true;
                if(update&&!found)throw new IOException();
                runOnUiThread(()->{
                    checking=false;if(isFinishing()||isDestroyed())return;
                    if(!update){toast("已是最新版本 "+version);return;}
                    new AlertDialog.Builder(this).setTitle("发现新版 "+tag)
                    .setMessage("当前版本 "+version+"。浏览器下载完成后，请打开 Enough.apk 并在系统中确认更新。")
                    .setPositiveButton("下载更新",(d,i)->open(link)).setNeutralButton("版本说明",(d,i)->open(Version.ROOT+"/tag/"+tag))
                    .setNegativeButton("稍后",null).show();
                });
            }catch(Exception e){
                runOnUiThread(()->{
                    checking=false;if(isFinishing()||isDestroyed())return;
                    new AlertDialog.Builder(this).setTitle("暂时无法检查更新").setMessage("请检查网络，或前往 GitHub 查看发布记录。")
                    .setPositiveButton("查看发布页",(d,i)->open(Version.ROOT)).setNegativeButton("关闭",null).show();
                });
            }
        }).start();
    }
    void settings(){
        boolean first=get("sources").isEmpty();
        reset(first?-2:1);label("我的关注",28);
        card();EditText mins=edit("每日预算   /   1–15 分钟","mins","3");
        mins.setInputType(2);
        EditText terms=edit("关注词   ·   匹配任一，留空不限","terms","");
        terms.setHint("Android，AI，设计");
        EditText blocked=edit("屏蔽词   ·   用逗号分隔","blocked","");
        blocked.setHint("广告，促销");
        card();EditText sources=edit("HTTPS 订阅   ·   每行一个，最多 8 个","sources",DEFAULTS);
        sources.setMinLines(3);sources.setGravity(Gravity.TOP);
        button("＋  添加订阅",false,v->{
            EditText url=new EditText(this);url.setHint("HTTPS 地址或 GitHub 作者/仓库");
            new AlertDialog.Builder(this).setTitle("添加 RSS 或 GitHub 项目").setView(url)
            .setPositiveButton("加入列表",(d,i)->{
                String s=url.getText().toString().trim();
                if(s.matches("[a-zA-Z0-9_.-]+/[a-zA-Z0-9_.-]+"))s="https://github.com/"+s+"/releases.atom";
                if(!secure(s)){toast("地址格式不正确");return;}
                sources.setText((sources.getText().toString().trim()+"\n"+s).trim());
            }).setNegativeButton("取消",null).show();
        });
        container=page;label("只添加可信公开源。当天已有简报时，修改将在下一份简报生效。",14);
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
        action("取消",v->{if(first)intro();else home();});
    }
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    Set<String> seen(){return new HashSet<>(p.getStringSet("seen",Collections.emptySet()));}
    void home(){
        if(get("sources").isEmpty()){intro();return;}
        reset(0);
        String name=get("name"),goal=get("goal");
        hero(name.isEmpty()?"今日简报":"你好，"+name,goal.isEmpty()?"今日预算  /  "+get("mins")+" 分钟":goal);
        if(busy){page.addView(new ProgressBar(this));label("正在整理你的订阅…",17);return;}
        if(!today().equals(get("date"))){
            card();label("今天想读点什么？",21);
            label(get("sources").split("\n").length+" 个订阅源   ·   "+get("mins")+" 分钟   ·   最多 10 条",15);
            label("优先展示与你的关注词匹配的内容。生成后，今天的清单就固定了。",16);
            action("生成今日简报",v->fetch());
            button("调整阅读偏好",false,v->settings());return;
        }
        try{
            JSONArray rows=new JSONArray(get("rows"));
            label(get("report"),14);
            Set<String> history=seen();
            int left=0;
            for(int i=0;i<rows.length();i++){
                JSONArray r=rows.getJSONArray(i);
                String url=r.getString(1),key=r.getString(2);
                if(history.contains(url)||history.contains(key))continue;
                left++;card();
                label(String.format(Locale.ROOT,"%02d   /   ",i+1)+Uri.parse(url).getHost()+"   ·   "+r.getString(3),13);
                label(r.getString(0),21);
                if(!r.getString(4).isEmpty())label("摘录   "+r.getString(4),16);
                button("查看原文  ↗",false,v->open(url));
                action("读完",v->{
                    Set<String> h=seen();h.add(url);h.add(key);
                    int y=scroll.getScrollY();
                    p.edit().putStringSet("seen",h).apply();home();
                    scroll.post(()->scroll.scrollTo(0,y));
                });
            }
            if(left==0){card();label("今天就读到这里。",22);label("已读完 "+rows.length()+" 条简报，明天见。",16);}
        }catch(JSONException e){label("简报读取失败",16);}
    }
    byte[] download(String source)throws Exception{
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
                return buf.toByteArray();
            }
        }finally{c.disconnect();}
    }
    void fetch(){
        if(busy)return;
        busy=true;home();
        new Thread(()->{
            List<Item> all=new ArrayList<>();
            String failures="";
            for(String line:get("sources").split("\n")){
                try{all.addAll(parse(new ByteArrayInputStream(download(line.trim()))));}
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
                if(tab!=0){toast(rows.length()==0?"暂无内容":"简报已生成");return;} home();if(rows.length()==0)label(report+"\n暂无匹配内容，可更换订阅或稍后重试。",16);
            });
        }).start();
    }
}
