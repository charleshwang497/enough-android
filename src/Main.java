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
        LinearLayout root=column();root.setBackgroundColor(PAPER);
        stage=new FrameLayout(this);
        root.addView(stage,new LinearLayout.LayoutParams(-1,0,1));
        nav=new Dock(this);
        LinearLayout.LayoutParams bar=new LinearLayout.LayoutParams(-1,-2);
        bar.setMargins(dp(18),dp(8),dp(18),dp(12));root.addView(nav,bar);setContentView(root);
        if(get("sources").isEmpty())intro();else if(state!=null&&state.getBoolean("systemPage"))systemSettings();else if(state!=null&&state.getInt("page")==2)profile();else home();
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
    void sourcesSheet(List<Discovery.Hit> found,PreferencesPlan plan){
        LinearLayout previous=container,body=column();container=body;
        label("已验证 "+found.size()+" 个来源",22);
        label("订阅时同时保存当前规则。",14);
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
                p.edit().putString("sources",TextUtils.join("\n",selected)).putString("terms",plan.terms)
                    .putString("blocked",plan.blocked).putString("goal",plan.goal).putString("mins",""+plan.minutes)
                    .putInt("limit",plan.count).putString("source:"+hit.url,hit.name).apply();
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
        label("今日已读   "+done+" / "+rows.length()+"      ·      "+get("mins")+" 分钟预算",15);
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
                if(reply.equals("希望少读一些"))settings();else home();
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
        if(index==tab&&!assistant&&!chatting&&!following&&!systemPage){
            if(android.animation.ValueAnimator.areAnimatorsEnabled())scroll.smoothScrollTo(0,0);
            else scroll.scrollTo(0,0);
            return;
        }
        if(index==0)home();else profile();
    }
    void reset(int index){reset(index,false);}
    void reset(int index,boolean child){
        if(lookup!=null)lookup.interrupt();
        lookup=null;
        if(snack!=null){stage.removeView(snack);snack=null;}
        boolean nested=assistant||chatting||following||systemPage;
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
        if(assistant||following||systemPage){profile();return;} if(chatting&&tab==2){settings();return;} if(tab==-2){intro();return;} if(tab>0||tab<0&&!get("sources").isEmpty())home();else super.onBackPressed();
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
        label("默认本地整理。需要中文摘要或每天自动生成？在「我的 → 简报助手」开启。",15);
        container=page;
        action("用一句话开始",v->chat());
        button("直接选择来源",false,v->settings());
        if(!get("sources").isEmpty())button("回到今日",false,v->home());
    }
    PreferencesPlan current(){
        return new PreferencesPlan(get("goal"),Agent.clip(get("terms"),240),Agent.clip(get("blocked"),240),Integer.parseInt(p.getString("mins","3")),p.getInt("limit",10));
    }
    Thread lookup;
    void recommendations(LinearLayout results,List<String> topics,PreferencesPlan plan){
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
                    "已验证 "+found.size()+" 个新来源 · 点击订阅会同时保存上方规则");
                if(found.isEmpty())button("重新搜索",false,v->{
                    results.removeAllViews();LinearLayout prior=container;container=results;
                    recommendations(results,topics,plan);container=prior;
                });
                if(!found.isEmpty()){
                    action("查看 "+found.size()+" 个推荐来源 ↑",v->sourcesSheet(found,plan));
                    if(hasWindowFocus()&&!(getCurrentFocus() instanceof EditText))sourcesSheet(found,plan);
                }
                if(!found.isEmpty())button("前往今日简报",false,v->{if(get("sources").isEmpty())toast("请先订阅一个来源");else home();});
                container=original;
            });
        });
        lookup.start();
    }
    void chat(){
        reset(get("sources").isEmpty()?-2:2,true);
        chatting=true;hero("关注助手","01   /   说出你的需求");
        PreferencesPlan[] draft={current()};
        List<String> lastTopics=new ArrayList<>();
        card();label("想把时间留给什么？",20);
        label(get("secret").isEmpty()?"本地识别 · 试试「关注」「只看」「屏蔽」「每天几条」「几分钟」。复杂需求可在我的 → 简报助手开启模型。":"将发送本次输入和当前规则给 "+Agent.names[p.getInt("provider",0)]+"，按用量计费。",14);
        label("发送后自动提取最多两个主题，向 Feedly 和 Google 新闻搜索并连接候选网站验证。请勿输入隐私信息。",14);
        EditText message=edit("可点示例填入，也可以自己写","unused","");
        message.setMinLines(2);message.setHint("关注 AI 和开源，每天五条，三分钟");
        message.setFilters(new InputFilter[]{new InputFilter.LengthFilter(320)});
        chips(message,true);
        TextView send=label("发送并联网找源 ↑",17);
        send.setBackground(round(accent,20));send.setTextColor(PAPER);send.setGravity(Gravity.CENTER);send.setMinHeight(dp(50));
        LinearLayout chatPage=page;
        LinearLayout thread=column();container.addView(thread,0);
        LinearLayout examples=column();container.addView(examples);container=examples;
        for(String example:new String[]{"关注 AI 和开源，每天五条，三分钟","只看科学和太空，屏蔽广告","关注效率和设计，每天两分钟"})
            button(example,false,v->{message.setText(example);message.setSelection(example.length());});
        send.setOnClickListener(v->{
            String text=message.getText().toString().trim();
            if(text.isEmpty()){toast("先写下关注需求");return;}
            ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(message.getWindowToken(),0);
            if(lookup!=null)lookup.interrupt();
            message.clearFocus();examples.removeAllViews();send.setEnabled(false);send.setText("正在整理…");message.setEnabled(false);
            Thread task=new Thread(()->{
                PreferencesPlan next=null;
                String mode="本地识别";
                Map<String,?> config=p.getAll();
                String secret=(String)config.get("secret");
                if(secret!=null&&!secret.isEmpty())try{
                    int provider=config.containsKey("provider")?(Integer)config.get("provider"):0;
                    next=Agent.plan(draft[0],text,provider,(String)config.get("workspace"),Vault.unlock(secret));
                    mode=Agent.names[provider];
                }catch(Exception e){mode="模型请求失败 · 本地识别";}
                if(next==null)try{
                    next=draft[0].local(text);
                    List<String> plain=Discovery.topics(text,next.terms,draft[0].terms);
                    if(!plain.isEmpty()&&next.terms.equals(draft[0].terms)&&!text.contains("屏蔽")&&!text.contains("清空"))
                        next=next.local("关注"+TextUtils.join("、",plain));
                }catch(Exception ignored){}
                PreferencesPlan answer=next;String caption=mode;
                runOnUiThread(()->{
                    if(chatPage!=page||isDestroyed()||isFinishing()||!send.isAttachedToWindow())return;
                    send.setEnabled(true);send.setText("继续调整 ↑");message.setEnabled(true);
                    if(answer==null){toast("请缩短描述或手动设置");return;}
                    PreferencesPlan old=draft[0];
                    boolean unchanged=old.terms.equals(answer.terms)&&old.goal.equals(answer.goal)&&old.blocked.equals(answer.blocked)&&old.minutes==answer.minutes&&old.count==answer.count;
                    draft[0]=answer;container=thread;
                    TextView bubble=label(text,16);bubble.setGravity(Gravity.END);
                    bubble.setBackground(round(accent,18));bubble.setTextColor(PAPER);
                    bubble.setPadding(dp(16),dp(12),dp(16),dp(12));
                    LinearLayout.LayoutParams msg=new LinearLayout.LayoutParams(-2,-2);msg.gravity=Gravity.END;
                    msg.setMargins(dp(26),dp(12),0,dp(8));bubble.setLayoutParams(msg);
                    label(caption,13);
                    if(unchanged)label("保留当前规则。",15);
                    label("每天最多 "+answer.count+" 条 · "+answer.minutes+" 分钟\n关注   "+(answer.terms.isEmpty()?"不限":answer.terms)+"\n屏蔽   "+(answer.blocked.isEmpty()?"无":answer.blocked),17);
                    if(!answer.goal.isEmpty())label("目标   "+answer.goal,14);
                    message.setText("");message.setHint("例如，改成每天两条");
                    examples.removeAllViews();container=examples;
                    LinearLayout results=column();examples.addView(results);container=results;
                    List<String> fresh=Discovery.topics(text,answer.terms,old.terms);
                    if(!fresh.isEmpty()||!old.terms.equals(answer.terms)){lastTopics.clear();lastTopics.addAll(fresh);}
                    recommendations(results,new ArrayList<>(lastTopics),answer);
                    container=examples;
                    button("手动确认来源与规则",false,a->configure(answer));
                    scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));
                });
            });task.start();
        });
        button("手动设置",false,v->settings());
    }
    void settings(){configure(null);}
    void configure(PreferencesPlan draft){
        boolean first=get("sources").isEmpty();
        reset(first?-2:2,true);following=!first;hero("我的关注",draft==null?"来源与阅读偏好":"02   /   确认后才会保存");
        if(draft==null)action("告诉助手想看什么 · 自动找源",v->chat());
        Set<String> urls=Sources.split(get("sources"));

        card();label("信息来源",20);
        label("最多 8 个。仅添加可信公开地址。",14);
        LinearLayout list=column();sourceTabs(list,urls);
        action("＋  添加网站或订阅",v->addSource(list,urls));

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
        action(first?"保存并前往今日":"保存关注",v->{
            if(urls.isEmpty()||urls.size()>8){toast("请选择 1–8 个来源");return;}
            try{
                PreferencesPlan result=new PreferencesPlan(goal.getText().toString().trim(),terms.getText().toString().trim(),
                    blocked.getText().toString().trim(),Integer.parseInt(mins.getText().toString()),Integer.parseInt(count.getText().toString()));
                p.edit().putString("sources",TextUtils.join("\n",urls)).putString("goal",result.goal)
                    .putString("terms",result.terms).putString("blocked",result.blocked).putInt("limit",result.count)
                    .putString("mins",""+result.minutes).apply();toast("关注已保存");home();
            }catch(Exception e){toast("请检查分钟数、条数，或缩短关键词和目标");}
        });
        button("取消",false,v->{if(first)intro();else profile();});
    }
    void renderSources(LinearLayout list,Set<String> urls){
        LinearLayout before=container;container=list;list.removeAllViews();
        int mode=(Integer)list.getTag();
        label("已选 "+urls.size()+" / 8   ·   保存后生效",14);
        if(mode!=0)for(String url:urls)button(p.getString("source:"+url,Sources.name(url)),false,v->new AlertDialog.Builder(this)
            .setTitle(p.getString("source:"+url,Sources.name(url))).setMessage(url).setPositiveButton("检查更新内容",(d,i)->probe(url,list,urls))
            .setNegativeButton("移除",(d,i)->{urls.remove(url);renderSources(list,urls);
                undo("已移除来源",()->{if(urls.size()<8){urls.add(url);renderSources(list,urls);}else toast("已达上限");});})
            .setNeutralButton("取消",null).show());
        if(mode!=1)for(String url:Sources.urls)if(!urls.contains(url)){
            button("＋  "+Sources.name(url),false,v->{
                if(urls.size()>=8){toast("最多 8 个来源");return;}
                urls.add(url);renderSources(list,urls);toast("已加入，请保存关注");
            });
        }
        if(mode==0&&urls.containsAll(Arrays.asList(Sources.urls)))label("精选来源已全部加入。",15);
        if(mode==1&&urls.isEmpty())label("点「推荐」选择来源，或添加网站。",15);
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
                    urls.add(url);renderSources(list,urls);toast("已加入，请保存关注");
                });
                b.show();
            });
        }).start();
    }
    void profile(){
        reset(2);hero(get("name").isEmpty()?"我的":get("name"),Sources.split(get("sources")).size()+" 个来源   ·   每日 "+get("mins")+" 分钟");
        card();label("阅读与订阅",18);
        action("我的关注   ›",v->settings());
        button("简报助手   ›",false,v->aiSettings());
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
    void home(){
        if(get("sources").isEmpty()){intro();return;}
        reset(0);renderedDay=today();renderedEdition=get("date");
        String name=get("name"),goal=get("goal");
        int hour=java.time.LocalTime.now().getHour();String greeting=hour<6?"夜深了":hour<12?"早安":hour<18?"下午好":"晚上好";
        String headline=name.isEmpty()?greeting:greeting+"，"+name;
        String note=goal.isEmpty()?"今天留 "+get("mins")+" 分钟，读点新鲜事。":goal;
        if(today().equals(renderedEdition))try{
            JSONArray articles=new JSONArray(get("rows"));Set<String> read=seen();int remaining=0;
            for(int i=0;i<articles.length();i++){
                JSONArray row=articles.getJSONArray(i);
                if(!read.contains(row.getString(1))&&!read.contains(row.getString(2)))remaining++;
            }
            note=remaining==0?"今日简报已读完。":"还有 "+remaining+" 件事值得了解";
        }catch(JSONException ignored){}
        hero(headline,note);
        if(busy){page.addView(new ProgressBar(this));label("正在整理你的订阅…",17);return;}
        if(!today().equals(get("date"))){
            card();label("今天想读点什么？",21);
            label(get("sources").split("\n").length+" 个订阅源   ·   "+get("mins")+" 分钟   ·   最多 "+p.getInt("limit",10)+" 条",15);
            label((get("secret").isEmpty()?"本地摘录":"AI 中文摘要")+"  ·  "+(p.getBoolean("auto",false)?"每日自动整理":"手动生成"),16);
            label("可在「我的」配置简报助手，启用模型与自动整理。",14);
            action("生成今日简报",v->fetch());
            button("和助手聊聊关注需求",false,v->chat());return;
        }
        try{
            JSONArray rows=new JSONArray(get("rows"));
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
                button("阅读原文",false,v->reader(url));
                if(links!=null&&links.length()>0)button("查看依据   ·   "+(1+links.length())+" 篇原文  ↑",false,v->related(url,r.optString(0),links));
                action("读完",v->{
                    Set<String> prior=seen();Set<String> h=new HashSet<>(prior);h.add(url);h.add(key);
                    if(links!=null)for(int j=0;j<links.length();j++){
                        h.add(links.optJSONArray(j).optString(0));h.add(links.optJSONArray(j).optString(1));
                    }
                    int y=scroll.getScrollY();
                    p.edit().putStringSet("seen",h).apply();home();
                    ScrollView target=scroll;target.post(()->target.scrollTo(0,y));
                    undo("已标记为读完",()->{
                        p.edit().putStringSet("seen",prior).apply();home();
                        ScrollView restored=scroll;restored.post(()->restored.scrollTo(0,y));
                    });
                });
            }
            if(left==0)finished(rows.length());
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
        busy=true;home();
        new Thread(()->{
            String result=Daily.make(p,false,replace);
            runOnUiThread(()->{
                busy=false;if(isDestroyed()||isFinishing())return;
                if(tab!=0){toast(today().equals(get("date"))?"简报已生成":"暂无内容");return;}
                home();
                if(replace&&get("editionId").equals(previous))toast("未生成新内容，已保留原简报");
                if(!today().equals(get("date"))){container=page;label(result+"\n暂无匹配内容，可调整关注或重试。",16);}
            });
        }).start();
    }
    void aiSettings(){
        reset(2,true);assistant=true;hero("简报助手","模型与自动整理");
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
