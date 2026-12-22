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
    int INK=0xff133c37,PAPER=0xfff4f6ef,MUTED=0xff526861;
    int cardColor=Color.WHITE,soft=0xffeaf1eb,accent=0xff175e54,edge=0xffdfe8e2;
    boolean night;
    static final String DEFAULTS="https://github.com/RSSNext/Folo/releases.atom\nhttps://github.com/ReadYouApp/ReadYou/releases.atom";
    SharedPreferences p;
    LinearLayout page,container;
    Dock nav;
    FrameLayout stage;
    boolean assistant,chatting;
    String renderedDay="",renderedEdition="";
    int readingY;
    ScrollView outgoing;
    ScrollView scroll;
    boolean busy,checking;
    int tab=-1;
    String version;
    String today(){return LocalDate.now().toString();}
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    String get(String k){return p.getString(k,"");}
    public void onCreate(Bundle state){
        p=getSharedPreferences("enough",0);appearance();super.onCreate(state);
        try{version=getPackageManager().getPackageInfo(getPackageName(),0).versionName;}
        catch(Exception e){throw new IllegalStateException(e);}
        getWindow().setStatusBarColor(PAPER);getWindow().setNavigationBarColor(PAPER);
        getWindow().getDecorView().setSystemUiVisibility(night?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        root=column();root.setBackgroundColor(PAPER);
        stage=new FrameLayout(this);
        root.addView(stage,new LinearLayout.LayoutParams(-1,0,1));
        nav=new Dock(this);
        LinearLayout.LayoutParams bar=new LinearLayout.LayoutParams(-1,-2);
        bar.setMargins(dp(18),dp(8),dp(18),dp(12));root.addView(nav,bar);setContentView(root);
        if(!p.contains("sources"))intro();else if(state!=null&&state.getBoolean("systemPage"))systemSettings();else if(state!=null&&state.getInt("page")==2)profile();else home();
    }
    void appearance(){
        int selected=p.getInt("appearance",0);
        night=selected==2||selected==0&&(getResources().getConfiguration().uiMode&android.content.res.Configuration.UI_MODE_NIGHT_MASK)==android.content.res.Configuration.UI_MODE_NIGHT_YES;
        if(night){
            setTheme(android.R.style.Theme_Material_NoActionBar);
            INK=0xffedf3ff;PAPER=0xff101927;MUTED=0xffb6c7dc;
            cardColor=0xff192638;soft=0xff25364b;accent=0xffa9ddcf;edge=0xff30445b;
        }
    }
    void showSheet(String title,LinearLayout body){
        Dialog dialog=new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        ScrollView content=new ScrollView(this);
        content.addView(body);
        body.setPadding(dp(20),dp(10),dp(20),dp(20));
        body.setBackground(round(cardColor,26));
        LinearLayout previous=container;container=body;
        button("收起",false,v->dialog.dismiss());container=previous;
        dialog.setContentView(content);dialog.setTitle(title);
        Window window=dialog.getWindow();
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setGravity(Gravity.BOTTOM);window.setDimAmount(.32f);
        dialog.setCanceledOnTouchOutside(true);dialog.show();
        int w=Math.min(getResources().getDisplayMetrics().widthPixels,dp(560));
        body.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(0,View.MeasureSpec.UNSPECIFIED));
        window.setLayout(w,Math.min(body.getMeasuredHeight(),(int)(getResources().getDisplayMetrics().heightPixels*.78f)));
        if(android.animation.ValueAnimator.areAnimatorsEnabled()){
            content.setTranslationY(dp(48));content.setAlpha(.1f);
            content.animate().translationY(0).alpha(1).setDuration(230)
                .setInterpolator(new android.view.animation.PathInterpolator(.18f,0,.2f,1)).start();
        }
    }
    void sourcesSheet(List<Discovery.Hit> found){
        LinearLayout previous=container,body=column();container=body;
        label("已验证 "+found.size()+" 个来源",22);
        label("只添加所选来源，保留现有阅读偏好。",14);
        for(Discovery.Hit hit:found){
            LinearLayout tile=column();tile.setPadding(dp(14),dp(12),dp(14),dp(14));tile.setBackground(round(soft,18));
            LinearLayout.LayoutParams layout=new LinearLayout.LayoutParams(-1,-2);layout.topMargin=dp(10);
            body.addView(tile,layout);container=tile;
            label(hit.name,18);
            label(Uri.parse(hit.url).getHost()+"   ·   "+hit.total+" 篇可读"+(hit.date.isEmpty()?"":"   ·   "+hit.date),13);
            label("「"+hit.topic+"」"+(hit.matches>0?"匹配 "+hit.matches+" 篇":"匹配来源名称"),14);
            label(Agent.clip(hit.sample,86),16);
            boolean subscribed=Sources.split(get("sources")).contains(hit.url);
            if(subscribed)label("✓  已订阅",15);
            else action("＋  一键订阅",v->{
                Set<String> selected=Sources.split(get("sources"));
                if(selected.size()>=8){toast("最多可订阅 8 个来源");return;}
                selected.add(hit.url);
                p.edit().putString("sources",TextUtils.join("\n",selected)).remove("paused:"+hit.url)
                    .putString("source:"+hit.url,hit.name).apply();
                ((TextView)v).setText("✓  已订阅");v.setEnabled(false);toast("已保存，可继续选择");
            });
        }
        container=previous;showSheet("推荐来源",body);
    }
    void meter(String caption,EditText value,int max){
        SeekBar bar=new SeekBar(this);
        bar.setContentDescription(caption);bar.setMin(1);bar.setMax(max);
        bar.setProgress(Integer.parseInt(value.getText().toString()));
        android.content.res.ColorStateList tint=android.content.res.ColorStateList.valueOf(accent);
        bar.setProgressTintList(tint);bar.setThumbTintList(tint);
        GradientDrawable dot=round(MUTED,2);dot.setSize(dp(3),dp(3));bar.setTickMark(dot);
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar b,int n,boolean user){if(user)value.setText(String.valueOf(n));}
            public void onStartTrackingTouch(SeekBar b){}
            public void onStopTrackingTouch(SeekBar b){}
        });
        LinearLayout controls=new LinearLayout(this);
        container.addView(controls);
        for(int direction:new int[]{-1,1}){
            TextView step=option(direction<0?"−":"＋");
            step.setContentDescription((direction<0?"减少":"增加")+caption);
            step.setOnClickListener(v->{int n=Math.max(1,Math.min(max,bar.getProgress()+direction));value.setText(""+n);});
            if(direction==1)controls.addView(bar,new LinearLayout.LayoutParams(0,dp(48),1));
            controls.addView(step,dp(48),dp(48));
        }
        value.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int i,int n,int k){}
            public void onTextChanged(CharSequence s,int i,int n,int k){}
            public void afterTextChanged(Editable s){
                try{int n=Integer.parseInt(s.toString());if(n>=1&&n<=max)bar.setProgress(n);}catch(NumberFormatException ignored){}
            }
        });

    }
    void progress(JSONArray rows,Set<String> history)throws JSONException{
        int done=0;
        for(int i=0;i<rows.length();i++){
            JSONArray row=rows.getJSONArray(i);
            if(history.contains(row.getString(1))||history.contains(row.getString(2)))done++;
        }
        label("今日已读   "+done+" / "+rows.length()+"      ·      "+p.getString("mins","3")+" 分钟预算",15);
        ProgressBar track=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        track.setProgressTintList(android.content.res.ColorStateList.valueOf(accent));
        track.setMax(rows.length());track.setProgress(done);
        container.addView(track,-1,dp(10));
    }
    void finished(int count){
        card();label("✓",32).setTextColor(accent);
        label("今天就到这里。",23);label("已读完 "+count+" 件事。剩下的时间，留给自己。",16);
        if(!today().equals(get("feedbackDay"))){
            label("今天的内容有帮助吗？",15);
            for(String reply:new String[]{"有帮助","希望少读一些"})button(reply,false,v->{
                p.edit().putString("feedbackDay",today()).putString("feedback",reply).apply();
                if(reply.equals("希望少读一些"))configure(current());else home();
            });
        }else label("本机反馈   ·   "+get("feedback"),14);
        action("结束阅读",v->finish());
    }
    protected void onSaveInstanceState(Bundle state){state.putInt("page",tab);state.putBoolean("systemPage",systemPage);super.onSaveInstanceState(state);}
    LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    GradientDrawable round(int color,int radius){
        GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));return g;
    }
    boolean following,systemPage;
    View snack;
    void undo(String text,Runnable restore){
        if(snack!=null)stage.removeView(snack);
        LinearLayout row=new LinearLayout(this);snack=row;
        row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(16),0,dp(8),0);
        row.setBackground(round(INK,18));row.setElevation(dp(5));
        TextView info=new TextView(this);info.setText(text);info.setTextColor(PAPER);
        row.addView(info,new LinearLayout.LayoutParams(0,-2,1));
        TextView cancel=new TextView(this);cancel.setText("撤销");cancel.setGravity(Gravity.CENTER);
        cancel.setTypeface(Typeface.DEFAULT_BOLD);cancel.setTextColor(PAPER);
        row.addView(cancel,dp(72),dp(54));
        FrameLayout.LayoutParams pos=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM);
        pos.setMargins(dp(20),0,dp(20),dp(8));stage.addView(row,pos);
        cancel.setOnClickListener(v->{if(snack==row){stage.removeView(row);snack=null;restore.run();}});
        info.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        reveal(row);
        row.postDelayed(()->{
            if(snack!=row)return;
            snack=null;
            if(android.animation.ValueAnimator.areAnimatorsEnabled())
                row.animate().alpha(0).translationY(dp(8)).setDuration(140).withEndAction(()->stage.removeView(row)).start();
            else stage.removeView(row);
        },6000);
    }
    void reveal(View view){
        view.animate().cancel();
        if(!android.animation.ValueAnimator.areAnimatorsEnabled()){view.setAlpha(1);view.setTranslationY(0);return;}
        view.setAlpha(.45f);view.setTranslationY(dp(8));
        view.animate().translationY(0).alpha(1).setDuration(180).start();
    }
    TextView option(String title){
        TextView b=new TextView(this);b.setTextSize(14);b.setText(title);
        b.setGravity(Gravity.CENTER);b.setMinHeight(dp(48));b.setPadding(dp(4),dp(6),dp(4),dp(6));
        paintChoice(b,false);return b;
    }
    void paintChoice(TextView b,boolean on){
        b.setSelected(on);b.setTextColor(on?PAPER:INK);
        b.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x4477a899),round(on?accent:soft,22),null));
    }
    void chips(EditText field,boolean conversation){
        String[] tags={"AI","开源","科学","设计","效率","太空"};
        LinearLayout row=null;
        for(int i=0;i<tags.length;i++){
            if(i%3==0){row=new LinearLayout(this);container.addView(row);}
            String tag=tags[i];TextView b=option(tag);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(2),dp(4),dp(2),0);
            row.addView(b,lp);
            Runnable update=()->paintChoice(b,keywordList(field,conversation).contains(tag));
            update.run();
            field.addTextChangedListener(new TextWatcher(){
                public void beforeTextChanged(CharSequence s,int i,int n,int k){}
                public void onTextChanged(CharSequence s,int i,int n,int k){}
                public void afterTextChanged(Editable s){update.run();}
            });
            b.setOnClickListener(v->{
                String original=field.getText().toString();
                if(conversation&&!original.isEmpty()&&!original.matches("关注(?:AI|开源|科学|设计|效率|太空)(?:、(?:AI|开源|科学|设计|效率|太空))*")){
                    field.append("，关注"+tag);return;
                }
                Set<String> tagsNow=keywordList(field,conversation);
                if(!tagsNow.remove(tag))tagsNow.add(tag);
                field.setText((conversation&&!tagsNow.isEmpty()?"关注":"")+TextUtils.join(conversation?"、":",",tagsNow));
                field.setSelection(field.length());
            });
        }
    }
    Set<String> keywordList(EditText field,boolean conversation){
        String s=field.getText().toString();
        if(conversation)s=s.replaceFirst("^关注","");
        Set<String> list=new LinkedHashSet<>(Arrays.asList(s.split("[,，、]+")));list.remove("");return list;
    }
    void sourceTabs(LinearLayout list,Set<String> urls){
        LinearLayout segment=new LinearLayout(this);container.addView(segment);
        String[] names={"推荐","已订阅","全部"};
        list.setTag(urls.isEmpty()?0:1);
        for(int i=0;i<names.length;i++){
            int selected=i;TextView item=option(names[i]);
            segment.addView(item,new LinearLayout.LayoutParams(0,-2,1));
            paintChoice(item,i==(Integer)list.getTag());
            item.setOnClickListener(v->{
                if((Integer)list.getTag()==selected)return;
                list.setTag(selected);
                for(int j=0;j<3;j++)paintChoice((TextView)segment.getChildAt(j),j==selected);
                renderSources(list,urls);reveal(list);
            });
        }
        container.addView(list);renderSources(list,urls);
    }
    void reader(String url){
        if(secure(url))startActivity(new Intent(this,Reader.class).putExtra("url",url));
        else toast("无法打开该链接");
    }
    void navigate(int index){
        if(index==1&&chatting){bottom();return;}
        if(index==tab&&!assistant&&!chatting&&!following&&!systemPage){
            if(android.animation.ValueAnimator.areAnimatorsEnabled())scroll.smoothScrollTo(0,0);
            else scroll.scrollTo(0,0);
            return;
        }
        if(index==0)home();else if(index==1)chat();else profile();
    }
    void reset(int index){reset(index,false);}
    void reset(int index,boolean child){
        if(composer!=null){root.removeView(composer);composer=null;}
        if(lookup!=null)lookup.interrupt();
        lookup=null;
        if(snack!=null){stage.removeView(snack);snack=null;}
        boolean nested=assistant||following||systemPage;
        following=false;systemPage=false;
        int prev=tab;
        boolean motion=prev>=0&&(prev!=index||nested||child)&&index>=0&&android.animation.ValueAnimator.areAnimatorsEnabled();
        if(prev==0&&index!=0)readingY=scroll.getScrollY();
        if(outgoing!=null){
            outgoing.animate().cancel();stage.getOverlay().remove(outgoing);outgoing=null;
        }
        if(scroll!=null){
            ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(scroll.getWindowToken(),0);
            scroll.animate().cancel();
            if(motion){
                outgoing=scroll;
                outgoing.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
                stage.getOverlay().add(outgoing);
            }else stage.removeView(scroll);
        }
        tab=index;assistant=false;chatting=false;
        scroll=new ScrollView(this);scroll.setVerticalScrollBarEnabled(false);
        page=column();container=page;
        page.setPadding(dp(20),dp(14),dp(20),dp(22));scroll.addView(page);
        stage.addView(scroll,-1,-1);
        nav.select(index,motion&&prev!=index);
        if(motion){
            int travel=prev==index?(child?dp(18):-dp(18)):dp(30)*Integer.signum(index-prev);
            ScrollView old=outgoing;
            old.animate().translationX(-travel).alpha(0).setDuration(125).withEndAction(()->{
                stage.getOverlay().remove(old);if(old==outgoing)outgoing=null;
            }).start();
            scroll.setTranslationX(travel);scroll.setAlpha(0);
            scroll.animate().alpha(1).translationX(0).setDuration(245)
                .setInterpolator(new android.view.animation.PathInterpolator(.22f,.1f,.2f,1)).start();
        }
        if(index==0&&prev!=0&&readingY>0&&renderedDay.equals(today())){
            ScrollView target=scroll;int y=readingY;
            target.post(()->target.scrollTo(0,y));
        }
        LinearLayout mast=new LinearLayout(this);mast.setGravity(Gravity.CENTER_VERTICAL);
        page.addView(mast);container=mast;
        if(child){
            TextView back=label("‹  返回",16);back.setMinHeight(dp(48));back.setGravity(Gravity.CENTER_VERTICAL);
            back.setOnClickListener(v->onBackPressed());
            back.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        }else{
        TextView brand=label("Enough",23);brand.setTypeface(Typeface.create("serif",Typeface.BOLD));
        brand.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        }
        label(LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("M 月 d 日   E",Locale.CHINA)),13);
        container=page;
    }
    public void onBackPressed(){
        if(assistant||following||systemPage){profile();return;} if(chatting){home();return;} if(tab==-2){intro();return;} if(tab>0||tab<0&&!get("sources").isEmpty())home();else super.onBackPressed();
    }
    TextView label(String s,int size){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setLineSpacing(dp(size==16?6:3),1);
        t.setTextColor(size<16?MUTED:INK);if(size>=20)t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0,dp(6),0,dp(6));container.addView(t);return t;
    }
    void card(){
        container=column();GradientDrawable surface=round(cardColor,24);surface.setStroke(1,edge);container.setBackground(surface);
        container.setPadding(dp(18),dp(14),dp(18),dp(18));
        LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,-2);l.topMargin=dp(14);page.addView(container,l);
    }
    void hero(String title,String sub){
        FrameLayout frame=new FrameLayout(this);
        GradientDrawable sky=new GradientDrawable(GradientDrawable.Orientation.TL_BR,night?new int[]{0xff202c47,0xff354968}:new int[]{0xffcce7df,0xfff9e9c9});
        sky.setCornerRadius(dp(26));frame.setBackground(sky);frame.setClipToOutline(true);
        LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,-2);l.setMargins(0,dp(14),0,dp(4));page.addView(frame,l);
        frame.addView(new Horizon(this,tab),-1,-1);
        container=column();container.setGravity(Gravity.CENTER_VERTICAL);container.setMinimumHeight(dp(176));
        container.setPadding(dp(21),dp(16),dp(98),dp(48));frame.addView(container);
        TextView heading=label(title,25);heading.setMaxLines(2);heading.setEllipsize(TextUtils.TruncateAt.END);
        TextView note=label(sub,14);note.setTextColor(INK);note.setMaxLines(2);note.setEllipsize(TextUtils.TruncateAt.END);container=page;
    }
    void button(String title,boolean primary,View.OnClickListener listener){
        TextView b=new TextView(this);b.setGravity(Gravity.CENTER);b.setText(title);b.setTextSize(15);b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        b.setTextColor(primary?PAPER:INK);b.setMinHeight(dp(50));b.setPadding(dp(10),dp(10),dp(10),dp(10));
        b.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x4488aa99),
            round(primary?accent:soft,20),null));b.setOnClickListener(listener);
        LinearLayout.LayoutParams l=new LinearLayout.LayoutParams(-1,-2);l.topMargin=dp(10);container.addView(b,l);
    }
    void action(String s,View.OnClickListener f){button(s,true,f);}
    EditText edit(String title,String key,String initial){
        label(title,15);EditText e=new EditText(this);e.setText(p.getString(key,initial));
        e.setTextSize(16);e.setTextColor(INK);e.setHintTextColor(MUTED);e.setMinHeight(dp(50));
        e.setPadding(dp(12),dp(10),dp(12),dp(10));e.setBackground(round(soft,14));
        container.addView(e);return e;
    }
    void intro(){
        reset(-1);hero("每天，刚刚好","三步定制你的简报");
        card();label("01    说说你关心什么",19);
        label("比如「关注 AI 和开源，每天五条，三分钟，屏蔽广告」。无需密钥也能识别常见句式。",15);
        label("02    选来源，确认规则",19);
        label("助手会联网检查来源。先看文章样例，再一键订阅。",15);
        label("03    获取今日简报",19);
        label("默认本地整理。需要中文摘要或每天自动生成？在「我的 → 小知与自动整理」开启。",15);
        container=page;
        action("用一句话开始",v->chat());
        button("直接选择来源",false,v->settings());
        if(!get("sources").isEmpty())button("回到今日",false,v->home());
    }
    PreferencesPlan current(){
        return new PreferencesPlan(get("goal"),Agent.clip(get("terms"),240),Agent.clip(get("blocked"),240),Integer.parseInt(p.getString("mins","3")),p.getInt("limit",10));
    }
    Thread lookup;
    void recommendations(LinearLayout results,List<String> topics){
        if(lookup!=null)lookup.interrupt();
        if(topics.isEmpty()){
            label("没有新主题。发送「关注机器人」即可联网找源。",14);return;
        }
        TextView status=label("正在搜索并验证 · "+TextUtils.join("、",topics),15);
        LinearLayout originPage=page;
        lookup=new Thread(()->{
            List<Discovery.Hit> found=Discovery.search(topics,Sources.split(get("sources")),Discovery::fetch);
            if(Thread.currentThread().isInterrupted())return;
            runOnUiThread(()->{
                if(originPage!=page||isDestroyed()||isFinishing()||!status.isAttachedToWindow())return;
                LinearLayout original=container;container=results;
                status.setText(found.isEmpty()?"未发现新的可用来源。可能已订阅或网络受限，试试更短的主题。":
                    "已验证 "+found.size()+" 个可用来源，挑选想保留的订阅");
                if(found.isEmpty())button("重新搜索",false,v->{
                    results.removeAllViews();LinearLayout prior=container;container=results;
                    recommendations(results,topics);container=prior;
                });
                if(!found.isEmpty()){
                    cachedHits=found;foundButton(results,found);
                    if(hasWindowFocus()&&!(getCurrentFocus() instanceof EditText))sourcesSheet(found);
                }
                if(!found.isEmpty())button("前往今日简报",false,v->{if(get("sources").isEmpty())toast("请先订阅一个来源");else home();});
                container=original;bottom();
            });
        });
        lookup.start();
    }
    LinearLayout root,composer;
    final List<String> dialogue=new ArrayList<>();
    String pendingText="",lastSearch="";
    PreferencesPlan pendingPlan;
    List<Discovery.Hit> cachedHits;
    void bottom(){
        ScrollView target=scroll;
        target.post(()->target.scrollTo(0,target.getChildAt(0).getHeight()));
    }
    void say(boolean user,String text){
        dialogue.add((user?"U":"Z")+text);
        if(dialogue.size()>16)dialogue.remove(0);
        bubble(user,text);bottom();
    }
    void bubble(boolean user,String text){
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.TOP|(user?Gravity.END:Gravity.START));
        row.setPadding(user?dp(35):0,dp(6),user?0:dp(8),dp(6));page.addView(row);
        if(!user)row.addView(new Bird(this),dp(34),dp(34));
        TextView t=new TextView(this);t.setText(text);t.setTextSize(16);t.setLineSpacing(dp(4),1);
        t.setTextColor(user?PAPER:INK);t.setTextIsSelectable(true);t.setBackground(round(user?accent:cardColor,18));
        t.setPadding(dp(15),dp(11),dp(15),dp(11));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2);lp.leftMargin=dp(6);row.addView(t,lp);
    }
    void chat(){
        reset(1);chatting=true;
        LinearLayout heading=new LinearLayout(this);heading.setGravity(Gravity.CENTER_VERTICAL);page.addView(heading);
        heading.addView(new Bird(this),dp(52),dp(52));container=heading;
        TextView title=label("  小知",24);title.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        TextView clear=option("新对话");heading.addView(clear);
        clear.setOnClickListener(v->{dialogue.clear();pendingText="";lastSearch="";pendingPlan=null;cachedHits=null;chat();});
        container=page;
        if(dialogue.isEmpty()){
            bubble(false,"我是小知。告诉我最近想读什么，我会帮你挑来源。也可以让我看看订阅，或把每天的简报调短一点。");
        }else for(String line:dialogue)bubble(line.startsWith("U"),line.substring(1));
        LinearLayout actions=column();page.addView(actions);
        composer=column();composer.setPadding(dp(16),dp(4),dp(16),0);
        root.addView(composer,root.indexOfChild(nav));
        LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);composer.addView(bar);
        EditText input=new EditText(this);input.setTextSize(16);input.setTextColor(INK);input.setHintTextColor(MUTED);
        input.setHint("和小知说说…");input.setMaxLines(3);input.setBackground(round(cardColor,18));
        input.setPadding(dp(12),dp(9),dp(12),dp(9));input.setMinHeight(dp(48));input.setText(pendingText);
        input.setSelection(input.length());input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(320)});
        bar.addView(input,new LinearLayout.LayoutParams(0,-2,1));
        TextView send=option("发送");paintChoice(send,true);bar.addView(send,dp(64),-2);
        input.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int i,int n,int k){}
            public void onTextChanged(CharSequence s,int i,int n,int k){pendingText=s.toString();}
            public void afterTextChanged(Editable s){}
        });
        LinearLayout session=page;
        if(dialogue.isEmpty()){
            container=actions;
            button("找源   ·   帮我找 AI 编程的博客",false,v->{input.setText("帮我找 AI 编程的博客");input.setSelection(input.length());});
            button("查看我的订阅",false,v->{input.setText("我的订阅");send.performClick();});
            button("调整   ·   每天三条，两分钟",false,v->{input.setText("每天三条，两分钟");send.performClick();});
            container=page;
        }else{
            if(pendingPlan!=null)planButton(actions,pendingPlan);
            if(cachedHits!=null&&!cachedHits.isEmpty())foundButton(actions,cachedHits);
        }
        label((get("secret").isEmpty()?"本地指令模式 · 在「我的 → 小知与自动整理」开启模型对话。":"对话和近期上下文会发给 "+Agent.names[p.getInt("provider",0)]+"，可能计费。")+"找源会向 Feedly、Google 新闻发送主题并访问候选网站。",13);
        page.removeView(actions);page.addView(actions);
        if(!dialogue.isEmpty())bottom();
        send.setOnClickListener(v->{
            String text=input.getText().toString().trim();if(text.isEmpty())return;
            ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(input.getWindowToken(),0);
            input.clearFocus();input.setText("");actions.removeAllViews();page.removeView(actions);
            if(lookup!=null)lookup.interrupt();lookup=null;
            String history=TextUtils.join("\n",dialogue);
            say(true,text);container=page;cachedHits=null;
            Zhi.Intent intent=Zhi.intent(text);
            if(localAction(intent,text,actions)){page.addView(actions);bottom();return;}
            PreferencesPlan base=pendingPlan==null?current():pendingPlan;
            Map<String,?> config=p.getAll();String secret=(String)config.get("secret");
            String previousQuery=lastSearch;
            send.setEnabled(false);send.setText("…");
            TextView status=label("小知正在整理…",14);
            new Thread(()->{
                Zhi.Reply response=null;
                if(secret!=null&&!secret.isEmpty())try{
                    response=Zhi.answer(text,history,base,config.containsKey("provider")?(Integer)config.get("provider"):0,(String)config.get("workspace"),Vault.unlock(secret));
                }catch(Exception ignored){}
                if(response==null)response=Zhi.offline(text,base,previousQuery,secret!=null&&!secret.isEmpty());
                Zhi.Reply result=response;
                runOnUiThread(()->{
                    if(page!=session||isFinishing()||isDestroyed())return;
                    page.removeView(status);send.setEnabled(true);send.setText("发送");
                    say(false,result.words);page.addView(actions);
                    if(result.rules!=null){pendingPlan=result.rules;planButton(actions,pendingPlan);}
                    if(!result.query.isEmpty()&&!result.query.equals("null")){
                        lastSearch=result.query;cachedHits=null;container=actions;
                        recommendations(actions,Discovery.topics(lastSearch,"",""));container=page;
                    }
                    bottom();
                });
            }).start();
        });
    }
    void foundButton(LinearLayout actions,List<Discovery.Hit> hits){
        LinearLayout before=container;container=actions;
        action("挑选来源  ·  "+hits.size()+" 个已验证",v->sourcesSheet(hits));
        button("管理订阅",false,v->settings());container=before;
    }
    void planButton(LinearLayout actions,PreferencesPlan plan){
        LinearLayout before=container;container=actions;
        label("草案   ·   每天 "+plan.count+" 条以内，"+plan.minutes+" 分钟\n关注词   "+(plan.terms.isEmpty()?"不限":plan.terms)+"\n屏蔽词   "+(plan.blocked.isEmpty()?"无":plan.blocked)+"\n阅读目标   "+(plan.goal.isEmpty()?"未设置":plan.goal),15);
        action("应用阅读偏好",v->{
            savePlan(plan);pendingPlan=null;v.setEnabled(false);((TextView)v).setText("已应用 ✓");toast("下次生成时生效");
        });
        button("微调草案",false,v->configure(plan));container=before;
    }
    boolean localAction(Zhi.Intent intent,String text,LinearLayout actions){
        if(text.matches(".*(记住了什么|阅读记忆|我的偏好|了解我|精简订阅|重复来源|重复的来源).*")){
            say(false,memoryText());container=actions;action("阅读记忆与来源检查",v->memoryPage());container=page;return true;
        }
        String known=Zhi.known(text);
        if(known!=null){
            Set<String> current=Sources.split(get("sources"));
            boolean exists=current.contains(known);
            say(false,(exists?"已在订阅中":"在精选目录找到")+"「"+sourceName(known)+"」\n"+Uri.parse(known).getHost());
            container=actions;
            if(!exists)action("确认订阅",v->{
                if(current.size()>=8){toast("最多 8 个来源，请先移除一个");return;}
                current.add(known);storeSources(current);v.setEnabled(false);
                ((TextView)v).setText("已订阅 ✓");toast("已订阅，下次生成生效");
            });
            else if(paused(known))action("恢复订阅",v->{pause(known,false);v.setEnabled(false);((TextView)v).setText("已恢复");});
            button("管理订阅",false,v->settings());container=page;return true;
        }
        switch(intent){
            case HELP:say(false,"我叫小知。试试「帮我找机器人资讯」「暂停少数派」「今天还有什么」或「每天只读三条」。换来源不会改变你的阅读规则。");return true;
            case TODAY:
                if(quietDay()){say(false,"今天可以不用阅读。已检查的订阅中没有需要优先看的内容。");return true;}
                StringBuilder outline=new StringBuilder();
                if(today().equals(get("date")))try{
                    JSONArray rows=new JSONArray(get("rows"));Set<String> read=seen();
                    for(int i=0;i<rows.length();i++){
                        JSONArray r=rows.getJSONArray(i);
                        if(!read.contains(r.getString(1))&&!read.contains(r.getString(2)))outline.append("• ").append(r.getString(0)).append("\n");
                    }
                }catch(Exception ignored){}
                say(false,outline.length()>0?"今天还没读的内容\n"+outline:(today().equals(get("date"))?"今天已经读完了。":"今天还没有简报。"));
                container=actions;action("打开今日",v->home());container=page;return true;
            case LIST:case PAUSE:case RESUME:case REMOVE:
                Set<String> urls=Sources.split(get("sources"));int matches=0;
                container=actions;
                for(String u:urls){
                    String name=sourceName(u);
                    if(intent!=Zhi.Intent.LIST&&!Zhi.matches(text,name,Uri.parse(u).getHost()))continue;
                    matches++;
                    boolean paused=paused(u);
                    TextView state=label(name+"  ·  "+(paused?"已暂停":"接收中"),16);
                    if(intent==Zhi.Intent.REMOVE)button("确认移除",false,v->removeSource(u,urls,()->chat()));
                    else if(intent==Zhi.Intent.LIST||(intent==Zhi.Intent.RESUME)==paused)
                        button(paused?"恢复订阅":"暂停订阅",false,v->{
                            pause(u,!paused);state.setText(name+"  ·  "+(paused?"接收中":"已暂停"));((TextView)v).setText(paused?"已恢复 ✓":"已暂停 ✓");v.setEnabled(false);
                        });
                }
                container=page;say(false,matches==0?"没找到匹配的订阅。你可以告诉我想找什么。":"找到 "+matches+" 个来源。点选后才会更改。");
                container=actions;button("打开订阅管理",false,v->settings());container=page;return true;
            default:return false;
        }
    }
    void configure(PreferencesPlan draft){
        reset(2,true);following=true;hero("阅读偏好","只更改筛选与阅读预算");
        card();label("阅读偏好",20);
        PreferencesPlan plan=draft==null?current():draft;
        EditText mins=edit("每日分钟数 · 1–15","unused",""+plan.minutes);
        mins.setInputType(2);meter("阅读分钟数",mins,15);
        EditText count=edit("最多条数 · 1–10","unused",""+plan.count);
        count.setInputType(2);meter("简报条数",count,10);
        EditText terms=edit("关注词 · 任一命中，留空不限","unused",plan.terms);
        chips(terms,false);
        EditText blocked=edit("屏蔽词 · 逗号分隔","unused",plan.blocked);
        EditText goal=edit("阅读目标 · 供模型排序","unused",plan.goal);
        container=page;
        label("已有简报会保留，新规则从下次生成起生效。",14);
        action("保存偏好",v->{

            try{
                PreferencesPlan result=new PreferencesPlan(goal.getText().toString().trim(),terms.getText().toString().trim(),
                    blocked.getText().toString().trim(),Integer.parseInt(mins.getText().toString()),Integer.parseInt(count.getText().toString()));
                savePlan(result);pendingPlan=null;toast("阅读偏好已保存");settings();
            }catch(Exception e){toast("请检查分钟数、条数，或缩短关键词和目标");}
        });
        button("取消",false,v->settings());
    }
    String filter="";
    String sourceName(String url){
        String name=p.getString("source:"+url,Sources.name(url));
        if(!name.equals(url))return name;
        Uri uri=Uri.parse(url);
        return "github.com".equals(uri.getHost())?uri.getPath().replace("/releases.atom",""):uri.getHost();
    }
    boolean paused(String url){return p.getBoolean("paused:"+url,false);}
    void pause(String url,boolean stop){
        p.edit().putBoolean("paused:"+url,stop).apply();
        toast(stop?"已暂停，下次整理将跳过":"已恢复订阅");
    }
    void storeSources(Set<String> urls){
        p.edit().putString("sources",TextUtils.join("\n",urls)).apply();
    }
    void removeSource(String url,Set<String> urls,Runnable refresh){
        boolean stopped=paused(url);
        urls.remove(url);storeSources(urls);p.edit().remove("paused:"+url).apply();refresh.run();
        undo("已移除订阅",()->{
            Set<String> latest=Sources.split(get("sources"));
            if(latest.size()>=8){toast("已达上限");return;}
            latest.add(url);urls.clear();urls.addAll(latest);storeSources(urls);
            p.edit().putBoolean("paused:"+url,stopped).apply();refresh.run();
        });
    }
    void savePlan(PreferencesPlan result){
        p.edit().putString("goal",result.goal).putString("terms",result.terms)
         .putString("blocked",result.blocked).putInt("limit",result.count)
         .putString("mins",""+result.minutes).apply();
    }
    void settings(){
        reset(2,true);following=true;hero("订阅管理","即时保存 · 暂停可随时恢复");
        filter="";Set<String> urls=Sources.split(get("sources"));
        LinearLayout list=column();card();
        action("让小知帮我找源",v->chat());
        LinearLayout pair=new LinearLayout(this);container.addView(pair);
        TextView manual=option("＋ 添加网址"),prefs=option("阅读偏好");
        manual.setOnClickListener(v->addSource(list,urls));prefs.setOnClickListener(v->configure(current()));
        pair.addView(manual,new LinearLayout.LayoutParams(0,-2,1));pair.addView(prefs,new LinearLayout.LayoutParams(0,-2,1));
        EditText search=edit("搜索来源","unused","");search.setHint("名称或域名");search.setSingleLine();
        sourceTabs(list,urls);
        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){}
            public void afterTextChanged(Editable s){filter=s.toString().trim().toLowerCase(Locale.ROOT);renderSources(list,urls);}
        });
        container=page;
        button("前往今日",false,v->home());
    }
    void renderSources(LinearLayout list,Set<String> urls){
        LinearLayout before=container;container=list;list.removeAllViews();
        int mode=(Integer)list.getTag(),active=0;
        for(String u:urls)if(!paused(u))active++;
        label("已订阅 "+urls.size()+" / 8   ·   接收中 "+active+"   ·   暂停 "+(urls.size()-active),14);
        Set<String> visible=new LinkedHashSet<>();
        if(mode!=0)visible.addAll(urls);
        if(mode!=1)for(String u:Sources.urls)if(!urls.contains(u))visible.add(u);
        int count=0;
        for(String url:visible){
            String name=sourceName(url);
            if(!(name+" "+url).toLowerCase(Locale.ROOT).contains(filter))continue;
            count++;boolean selected=urls.contains(url),stop=paused(url);
            TextView title=label(name,18);title.setOnClickListener(v->probe(url,list,urls));
            label(Uri.parse(url).getHost()+(selected?(stop?"  ·  已暂停":"  ·  接收中"):"  ·  未订阅"),13);
            LinearLayout row=new LinearLayout(this);list.addView(row);
            TextView preview=option("预览");preview.setOnClickListener(v->probe(url,list,urls));
            row.addView(preview,new LinearLayout.LayoutParams(0,-2,1));
            if(selected){
                TextView toggle=option(stop?"恢复":"暂停");toggle.setOnClickListener(v->{pause(url,!stop);renderSources(list,urls);});
                row.addView(toggle,new LinearLayout.LayoutParams(0,-2,1));
                TextView remove=option("移除");remove.setOnClickListener(v->removeSource(url,urls,()->renderSources(list,urls)));
                row.addView(remove,new LinearLayout.LayoutParams(0,-2,1));
            }else{
                TextView add=option("＋ 订阅");paintChoice(add,true);
                add.setOnClickListener(v->{
                    if(urls.size()>=8){toast("最多 8 个来源");return;}
                    urls.add(url);storeSources(urls);renderSources(list,urls);toast("已订阅 "+name);
                });
                row.addView(add,new LinearLayout.LayoutParams(0,-2,1));
            }
            View rule=new View(this);rule.setBackgroundColor(edge);
            LinearLayout.LayoutParams line=new LinearLayout.LayoutParams(-1,1);line.setMargins(0,dp(12),0,dp(6));list.addView(rule,line);
        }
        if(count==0)label(!filter.isEmpty()?"没有匹配结果，试试切换到「全部」。":mode==0?"推荐来源均已加入。":"还没有订阅，试试让小知找源。",15);
        container=before;
    }
    void addSource(LinearLayout list,Set<String> urls){
        EditText input=new EditText(this);input.setHint("例如 github.com/RSSNext/Folo");
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("添加信息源")
            .setMessage("粘贴 RSS、Atom、网站首页或 GitHub 作者/仓库。网站需公开声明订阅链接。")
            .setView(input).setPositiveButton("检测并预览",null).setNegativeButton("取消",null).show();
        dialog.getButton(-1).setOnClickListener(v->{
            try{
                String url=Sources.normalize(input.getText().toString());
                if(urls.contains(url)){input.setError("已经添加");return;}
                dialog.dismiss();probe(url,list,urls);
            }catch(Exception e){input.setError("请输入 HTTPS 网址或作者/仓库");}
        });
    }
    void probe(String url,LinearLayout list,Set<String> urls){
        AlertDialog wait=new AlertDialog.Builder(this).setTitle("正在检测订阅…").setMessage(url).setNegativeButton("取消",null).show();
        new Thread(()->{
            List<Item> items=new ArrayList<>();Set<String> links=new LinkedHashSet<>();
            try{
                byte[] data=Daily.download(url,true);
                String html=new String(data,"UTF-8");
                if(!html.contains("<!DOCTYPE"))try{items.addAll(parse(new ByteArrayInputStream(data)));}catch(Exception ignored){}
                if(items.isEmpty())links.addAll(Sources.discover(url,html));
            }catch(Exception ignored){}
            runOnUiThread(()->{
                if(!wait.isShowing()||isDestroyed()||isFinishing())return;
                wait.dismiss();if(!list.isAttachedToWindow())return;
                if(items.isEmpty()){
                    if(links.isEmpty()){toast("未找到可读内容，请检查网络或粘贴直达订阅地址");return;}
                    String[] options=links.toArray(new String[0]);
                    new AlertDialog.Builder(this).setTitle("发现订阅 · 确认地址后检测").setItems(options,(d,i)->probe(options[i],list,urls)).show();return;
                }
                StringBuilder preview=new StringBuilder(url);
                for(int i=0;i<Math.min(3,items.size());i++)preview.append("\n\n•  ").append(Agent.clip(items.get(i).title,95));
                AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle("可读取 "+items.size()+" 条内容").setMessage(preview).setNegativeButton("关闭",null);
                if(!urls.contains(url))b.setPositiveButton("加入列表",(d,i)->{
                    if(urls.size()>=8){toast("最多 8 个来源");return;}
                    urls.add(url);storeSources(urls);renderSources(list,urls);toast("已订阅");
                });
                b.show();
            });
        }).start();
    }
    void profile(){
        reset(2);hero(get("name").isEmpty()?"我的":get("name"),Sources.split(get("sources")).size()+" 个来源   ·   每日 "+p.getString("mins","3")+" 分钟");
        card();label("阅读与订阅",18);
        action("订阅管理   ›",v->settings());
        button("小知与自动整理   ›",false,v->aiSettings());
        button("阅读记忆与来源检查   ›",false,v->memoryPage());
        button("个人资料   ›",false,v->personal());
        button("系统设置   ›",false,v->systemSettings());
    }
    void personal(){
        reset(2,true);assistant=true;hero("个人资料","昵称与阅读目标");
        card();EditText name=edit("昵称","name","");name.setHint("如何称呼你？");
        EditText goal=edit("阅读目标","goal","");goal.setHint("例如，跟进独立开发工具");
        name.setSingleLine();goal.setSingleLine();
        name.setFilters(new InputFilter[]{new InputFilter.LengthFilter(16)});
        goal.setFilters(new InputFilter[]{new InputFilter.LengthFilter(160)});
        label("开启模型后，阅读目标会发送给所选服务。",14);
        action("保存个人资料",v->{p.edit().putString("name",name.getText().toString().trim())
            .putString("goal",goal.getText().toString().trim()).apply();toast("已保存");profile();});
        button("返回我的",false,v->profile());
    }
    void systemSettings(){
        reset(2,true);systemPage=true;hero("系统设置","外观、版本与帮助");
        card();label("Enough   /   "+version,17);

        String[] modes={"跟随系统","晨光与潮汐","深夜月相"};
        button("外观   ·   "+modes[p.getInt("appearance",0)],false,v->new AlertDialog.Builder(this)
            .setTitle("选择外观").setSingleChoiceItems(modes,p.getInt("appearance",0),(d,i)->{
                d.dismiss();p.edit().putInt("appearance",i).apply();recreate();
            }).show());
        button("检查更新",false,v->check());
        button("重看入门指南",false,v->intro());
        button("开源项目 ↗",false,v->open("https://github.com/charleshwang497/enough-android"));
        button("返回我的",false,v->profile());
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
                JSONObject data=new JSONObject(new String(Daily.download("https://api.github.com/repos/charleshwang497/enough-android/releases/latest"),"UTF-8"));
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
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    Set<String> seen(){return new HashSet<>(p.getStringSet("seen",Collections.emptySet()));}
    Reading memory(){
        return new Reading(p.getBoolean("learn",true)?get("signals"):"",LocalDate.now().toEpochDay());
    }
    void signal(JSONArray item,int amount){
        if(!p.getBoolean("learn",true))return;
        String url=item.optString(1),source=item.optString(8,Uri.parse(url).getHost());
        if(amount==1){
            JSONArray signals=Reading.parseLog(get("signals"));
            for(int i=0;i<signals.length();i++){
                JSONArray entry=signals.optJSONArray(i);
                if(entry!=null&&entry.optString(0).equals(Reading.identity(url)))return;
            }
        }
        p.edit().putString("signals",Reading.record(get("signals"),url,source,item.optString(0),amount,LocalDate.now().toEpochDay())).apply();
    }
    void feedback(JSONArray item){
        if(!p.getBoolean("learn",true))return;
        LinearLayout controls=new LinearLayout(this);container.addView(controls);
        int value=0;JSONArray log=Reading.parseLog(get("signals"));String id=Reading.identity(item.optString(1));
        for(int i=0;i<log.length();i++){
            JSONArray e=log.optJSONArray(i);
            if(e!=null&&id.equals(e.optString(0)))value=e.optInt(3);
        }
        final int[] choice={value};
        TextView more=option("多看这类"),less=option("少看这类");
        paintChoice(more,value==3);paintChoice(less,value==-3);
        for(TextView b:new TextView[]{more,less}){
            int amount=b==more?3:-3;
            controls.addView(b,new LinearLayout.LayoutParams(0,-2,1));
            b.setOnClickListener(v->{
                choice[0]=choice[0]==amount?0:amount;
                signal(item,choice[0]);paintChoice(more,choice[0]==3);paintChoice(less,choice[0]==-3);
                toast(choice[0]==0?"已取消反馈":"已记住，下次整理生效");
            });
        }
    }
    String memoryText(){
        Reading m=memory();
        if(!p.getBoolean("learn",true))return "本机学习已暂停，原有偏好保留。";
        if(m.samples==0)return "还在了解你。读完或点「多看这类」「少看这类」，下次整理时我会参考。";
        List<String> up=new ArrayList<>(),down=new ArrayList<>();
        for(String[] row:Reading.subjects){
            int n=m.scores.getOrDefault(row[0],0);
            if(n>0)up.add(row[0]);if(n<0)down.add(row[0]);
        }
        for(String url:Sources.split(get("sources"))){
            int n=m.scores.getOrDefault(Reading.identity(url),0);
            if(n>0)up.add(sourceName(url));if(n<0)down.add(sourceName(url));
        }
        return "参考了 "+m.samples+" 条阅读反馈"+(up.isEmpty()?"":"\n优先看  ·  "+TextUtils.join("、",up))+
            (down.isEmpty()?"":"\n少推荐  ·  "+TextUtils.join("、",down));
    }
    void memoryPage(){
        reset(2,true);assistant=true;hero("阅读记忆","只保存在这台设备上");
        card();label("小知记住了什么",20);label(memoryText(),16);
        label("根据文章标题识别主题。读完是弱信号，主动反馈权重更高。最多参考 120 篇，60 天后减弱，180 天后不再参与。不会保存完整聊天记录。",14);
        boolean learning=p.getBoolean("learn",true);
        button(learning?"暂停学习与个性化":"恢复学习与个性化",false,v->{
            p.edit().putBoolean("learn",!learning).remove("overlap").apply();memoryPage();
        });
        button("清空阅读记忆",false,v->new AlertDialog.Builder(this).setTitle("清空已学习的偏好？")
            .setMessage("保留订阅、已读记录和手动规则。已生成的简报不变。")
            .setPositiveButton("清空",(d,i)->{p.edit().remove("signals").remove("overlap").apply();memoryPage();})
            .setNegativeButton("取消",null).show());
        overlapAdvice(true);
    }
    boolean quietDay(){return today().equals(get("date"))&&p.getBoolean("quiet",false);}
    void overlapAdvice(boolean explain){
        JSONArray sample=Reading.parseLog(get("overlap"));
        String a=sample.optString(0),b=sample.optString(1);
        Set<String> urls=Sources.split(get("sources"));
        if(!today().equals(get("overlapDay"))||(today().equals(get("dismissDay"))&&get("dismissPair").equals(Reading.identity(a+b)))||sample.length()<5||!urls.contains(a)||!urls.contains(b)||paused(a)||paused(b)){
            if(explain){card();label("来源检查",19);label("暂无足够证据建议精简。生成简报时，每个来源取前 20 条，至少各有 5 条且较小样本重合达 75% 才提示。",14);}
            return;
        }
        card();label("小知 · 来源重合 "+sample.optInt(4)+"%",19);
        label(sourceName(a)+" 和 "+sourceName(b)+" 的较小样本有 "+sample.optInt(3)+" 篇，其中 "+sample.optInt(2)+" 篇链接或标题相似。",15);
        label("建议先暂停「"+sourceName(a)+"」，保留另一份。可在订阅管理中恢复。",15);
        button("暂停「"+sourceName(a)+"」",false,v->{
            pause(a,true);if(tab==0)home();else memoryPage();
            undo("已暂停这个来源",()->{pause(a,false);if(tab==0)home();else memoryPage();});
        });
        button("保留两者",false,v->{
            p.edit().putString("dismissPair",Reading.identity(a+b)).putString("dismissDay",today()).apply();
            if(tab==0)home();else memoryPage();
        });
    }
    void home(){
        if(get("sources").isEmpty()){
            if(!p.contains("sources")){intro();return;}
            reset(0);hero("今天想读什么？","还没有订阅来源");action("让小知帮我找源",v->chat());button("管理订阅",false,v->settings());return;
        }
        reset(0);renderedDay=today();renderedEdition=get("date");
        String name=get("name"),goal=get("goal");
        int hour=java.time.LocalTime.now().getHour();String greeting=hour<6?"夜深了":hour<12?"早安":hour<18?"下午好":"晚上好";
        String headline=name.isEmpty()?greeting:greeting+"，"+name;
        String note=goal.isEmpty()?"今天留 "+p.getString("mins","3")+" 分钟，读点新鲜事。":goal;
        if(today().equals(renderedEdition))try{
            JSONArray articles=new JSONArray(get("rows"));Set<String> read=seen();int remaining=0;
            for(int i=0;i<articles.length();i++){
                JSONArray row=articles.getJSONArray(i);
                if(!read.contains(row.getString(1))&&!read.contains(row.getString(2)))remaining++;
            }
            note=remaining==0?"今日简报已读完。":"还有 "+remaining+" 件事值得了解";
        }catch(JSONException ignored){}
        hero(headline,quietDay()?"今天可以不用阅读":note);
        if(busy){page.addView(new ProgressBar(this));label("正在整理你的订阅…",17);return;}
        if(!today().equals(get("date"))){
            card();label("今天想读点什么？",21);
            label(get("sources").split("\n").length+" 个订阅源   ·   "+p.getString("mins","3")+" 分钟   ·   最多 "+p.getInt("limit",10)+" 条",15);
            label((get("secret").isEmpty()?"本地摘录":"AI 中文摘要")+"  ·  "+(p.getBoolean("auto",false)?"每日自动整理":"手动生成"),16);
            label("在「我的 → 小知与自动整理」开启模型或自动整理。",14);
            action("生成今日简报",v->fetch());
            button("和小知聊聊",false,v->chat());return;
        }
        try{
            JSONArray rows=new JSONArray(get("rows"));
            if(quietDay()){
                card();label("小知 · 今天可以不用阅读",21);
                label("这次检查的订阅里，没有符合当前规则且值得优先看的新内容。",16);
                label(get("report"),14);
                button("仍想看看 · 重新检查，可能产生模型费用",false,v->fetch(true));
                button("结束阅读",false,v->finish());overlapAdvice(false);return;
            }
            Set<String> history=seen();progress(rows,history);
            label(get("report"),14);
            if(rows.length()>1){
                StringBuilder outline=new StringBuilder();
                for(int i=0;i<rows.length();i++){
                    JSONArray r=rows.getJSONArray(i);
                    if(!history.contains(r.getString(1))&&!history.contains(r.getString(2)))
                        outline.append("•  ").append(Agent.clip(r.getString(0),54)).append("\n\n");
                }
                if(outline.length()>0)button("展开今日速览",false,v->new AlertDialog.Builder(this)
                    .setTitle("今日速览").setMessage(outline.toString().trim()).setPositiveButton("开始阅读",null).show());
            }
            int left=0;
            for(int i=0;i<rows.length();i++){
                JSONArray r=rows.getJSONArray(i);
                String url=r.getString(1),key=r.getString(2);
                if(history.contains(url)||history.contains(key))continue;
                left++;card();
                label(String.format(Locale.ROOT,"%02d   /   ",i+1)+Uri.parse(url).getHost()+"   ·   "+r.getString(3),13);
                if(!r.optString(7).isEmpty())label("发布于 "+r.optString(7),13);
                label(r.getString(0),21).setOnClickListener(v->reader(url));
                if(!r.getString(4).isEmpty())label((r.optBoolean(6)?"AI 摘要   ":"摘录   ")+r.getString(4),16);
                JSONArray links=r.optJSONArray(5);
                feedback(r);
                button("阅读原文",false,v->reader(url));
                if(links!=null&&links.length()>0)button("查看依据   ·   "+(1+links.length())+" 篇原文  ↑",false,v->related(url,r.optString(0),links));
                action("读完",v->{
                    String previousSignals=get("signals");signal(r,1);
                    Set<String> prior=seen();Set<String> h=new HashSet<>(prior);h.add(url);h.add(key);
                    if(links!=null)for(int j=0;j<links.length();j++){
                        h.add(links.optJSONArray(j).optString(0));h.add(links.optJSONArray(j).optString(1));
                    }
                    int y=scroll.getScrollY();
                    p.edit().putStringSet("seen",h).apply();home();
                    ScrollView target=scroll;target.post(()->target.scrollTo(0,y));
                    undo("已标记为读完",()->{
                        p.edit().putStringSet("seen",prior).putString("signals",previousSignals).apply();home();
                        ScrollView restored=scroll;restored.post(()->restored.scrollTo(0,y));
                    });
                });
            }
            if(left==0)finished(rows.length());
            overlapAdvice(false);
        }catch(JSONException e){label("简报读取失败",16);}
        container=page;
        button("按新规则重新生成",false,v->new AlertDialog.Builder(this).setTitle("替换今天的简报？")
            .setMessage("保留已读记录，按最新规则重新选择未读内容。开启 AI 时可能再次计费。")
            .setPositiveButton("重新生成",(d,i)->fetch(true)).setNegativeButton("取消",null).show());
    }
    void fetch(){fetch(false);}
    void fetch(boolean replace){
        String previous=get("editionId");
        if(busy)return;
        boolean active=false;
        for(String u:Sources.split(get("sources")))if(!paused(u))active=true;
        if(!active){toast("请先恢复至少一个订阅");settings();return;}
        busy=true;home();
        new Thread(()->{
            String result=Daily.make(p,false,replace);
            runOnUiThread(()->{
                busy=false;if(isDestroyed()||isFinishing())return;
                if(tab!=0){toast(today().equals(get("date"))?"简报已生成":"暂无内容");return;}
                home();
                if(replace&&today().equals(get("date"))&&get("editionId").equals(previous))toast("未生成新内容，已保留原简报。"+result);
                if(!today().equals(get("date"))){container=page;label(result+"\n暂无匹配内容，可调整关注或重试。",16);}
            });
        }).start();
    }
    void aiSettings(){
        reset(2,true);assistant=true;hero("小知","对话模型与自动整理");
        card();label("每日自动整理",20);
        label("每天 07:00 后联网时尝试一次，系统可能延迟。开启 AI 后也会自动调用并产生费用。",15);
        Switch daily=new Switch(this);daily.setMinHeight(dp(52));daily.setTextColor(INK);
        daily.setChecked(p.getBoolean("auto",false));
        daily.setText(daily.isChecked()?"已开启自动整理":"仅手动生成");
        daily.setOnClickListener(v->{
            boolean enabled=daily.isChecked();
            if(Daily.schedule(this,enabled))p.edit().putBoolean("auto",enabled).apply();
            else{daily.setChecked(!enabled);toast("系统未能安排任务");}
            daily.setText(daily.isChecked()?"已开启自动整理":"仅手动生成");
        });
        container.addView(daily);
        card();label(get("secret").isEmpty()?"AI · 未开启":"当前使用 "+Agent.names[p.getInt("provider",0)],18);
        label("测试会向所选服务发送一次简短请求。启用后，助手发送输入和规则，简报发送阅读目标和最多 12 条标题、日期及摘录。可能计费，勿输入隐私数据。更换服务需要新密钥。",14);
        Spinner providers=new Spinner(this);
        providers.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,Agent.names));
        providers.setSelection(p.getInt("provider",0));container.addView(providers,-1,dp(56));
        TextView hint=label("通义千问 · 北京工作空间 ID",14);
        EditText workspace=new EditText(this);workspace.setText(get("workspace"));container.addView(workspace);
        EditText token=edit("服务商 API Key","unused","");
        token.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
        token.setHint("请输入所选服务的密钥");token.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        providers.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            int last=p.getInt("provider",0);
            public void onItemSelected(AdapterView<?> a,View v,int i,long id){
                if(last!=i)token.setText("");last=i;
                hint.setVisibility(i==2?View.VISIBLE:View.GONE);workspace.setVisibility(hint.getVisibility());
            }
            public void onNothingSelected(AdapterView<?> a){}
        });
        action("同意并测试连接",v->{
            int id=providers.getSelectedItemPosition();
            String space=id==2?workspace.getText().toString().trim():"";
            String key=token.getText().toString().trim();
            if(!key.matches("[!-~]{12,512}")){toast("请输入有效的 API Key");return;}
            try{Agent.endpoint(id,space);}catch(Exception e){toast("请核对工作空间 ID");return;}
            AlertDialog wait=new AlertDialog.Builder(this).setTitle("正在测试 "+Agent.names[id]).setNegativeButton("取消",null).show();
            new Thread(()->{
                String encrypted=null;
                try{
                    JSONObject result=Agent.content(Agent.call(Agent.prompt("Return only JSON: {\"ok\":true}","test"),id,space,key));
                    if(result.getBoolean("ok"))encrypted=Vault.lock(key);
                }catch(Exception ignored){}
                String saved=encrypted;
                runOnUiThread(()->{
                    if(isFinishing()||isDestroyed()||!wait.isShowing())return;
                    wait.dismiss();if(!token.isAttachedToWindow())return;
                    if(saved==null){toast("测试失败，原配置保留。请检查网络、密钥、额度和加密支持");return;}
                    new AlertDialog.Builder(this).setTitle("连接成功").setMessage("使用 "+Agent.names[id]+" 整理简报和理解对话？")
                        .setPositiveButton("启用",(d,i)->{
                            p.edit().putInt("provider",id).putString("workspace",space).putString("secret",saved).apply();
                            token.setText("");toast("已启用");aiSettings();
                        }).setNegativeButton("暂不启用",null).show();
                });
            }).start();
        });
        if(!get("secret").isEmpty())button("停用并移除密钥",false,v->{p.edit().remove("secret").remove("provider").remove("workspace").apply();aiSettings();});
        container=page;button("返回个人空间",false,v->profile());
    }
    void related(String url,String title,JSONArray links){
        LinearLayout previous=container,body=column();container=body;
        label("事件依据",22);
        label("主要来源   ·   "+Uri.parse(url).getHost(),14);
        button(title,false,v->reader(url));
        if(links!=null)for(int i=0;i<links.length();i++){
            JSONArray link=links.optJSONArray(i);String other=link.optString(0);
            label("相关报道   ·   "+Uri.parse(other).getHost(),14);
            button(link.optString(2),false,v->reader(other));
        }
        container=previous;showSheet("事件依据",body);
    }
    public void onDestroy(){if(lookup!=null)lookup.interrupt();super.onDestroy();}
    public void onResume(){
        super.onResume();
        if(tab==0&&!busy&&(!today().equals(renderedDay)||!get("date").equals(renderedEdition)))home();
    }
}
