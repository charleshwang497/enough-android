package io.github.charleshwang497.enough;

import android.app.job.*;
import android.content.*;
import java.io.*;
import java.net.*;
import java.time.*;
import java.util.*;
import org.json.*;
import static io.github.charleshwang497.enough.Digest.*;

public class Daily extends JobService {
    static boolean schedule(Context ctx,boolean enabled){
        JobScheduler jobs=ctx.getSystemService(JobScheduler.class);
        if(!enabled){jobs.cancel(31);return true;}
        return jobs.schedule(new JobInfo.Builder(31,new ComponentName(ctx,Daily.class))
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPersisted(true)
            .setPeriodic(3600000L).build())==JobScheduler.RESULT_SUCCESS;
    }
    private Thread worker;
    public boolean onStartJob(JobParameters params){
        SharedPreferences p=getSharedPreferences("enough",0);
        if(!p.getBoolean("auto",false)||LocalTime.now().getHour()<7)return false;
        worker=new Thread(()->{
            try{make(p,true);}finally{if(!Thread.currentThread().isInterrupted())jobFinished(params,false);}
        });
        worker.start();return true;
    }
    public boolean onStopJob(JobParameters params){if(worker!=null)worker.interrupt();return false;}
    static synchronized String make(SharedPreferences p,boolean auto){
        String day=LocalDate.now().toString();
        if(day.equals(p.getString("date",""))||auto&&day.equals(p.getString("attempt","")))return "";
        String sources=p.getString("sources","");
        if(sources.isEmpty())return "";
        String secret=p.getString("secret","");
        String terms=p.getString("terms",""),blocked=p.getString("blocked",""),goal=p.getString("goal","");
        int budget=Integer.parseInt(p.getString("mins","3"))*60;
        List<List<Item>> feeds=new ArrayList<>();
        String failures="";
        for(String line:sources.split("\n")){
            if(Thread.currentThread().isInterrupted())return "";
            try{
                List<Item> feed=parse(new ByteArrayInputStream(download(line.trim())));
                if(feed.isEmpty())throw new IOException();
                feeds.add(feed);
            }catch(Exception e){failures+="\n获取失败 · "+android.net.Uri.parse(line.trim()).getHost();}
        }
        List<Item> all=new ArrayList<>();
        for(int i=0;i<100;i++)for(List<Item> feed:feeds)if(i<feed.size())all.add(feed.get(i));
        String cutoff=LocalDate.now().minusDays(2).toString();
        Collections.sort(all,(a,b)->Boolean.compare(b.date.compareTo(cutoff)>=0,a.date.compareTo(cutoff)>=0));
        List<Item> choices=group(rank(all,terms,blocked,p.getStringSet("seen",Collections.emptySet()),Integer.MAX_VALUE,40,false));
        if(choices.size()>12)choices=new ArrayList<>(choices.subList(0,12));
        String mode="本地摘录";
        if(!secret.isEmpty()&&!choices.isEmpty()&&secret.equals(p.getString("secret",""))&&!Thread.currentThread().isInterrupted()){
            try{
                choices=Agent.run(choices,goal,Vault.unlock(secret));mode="AI 摘要 · 请核对原文";
            }catch(Exception e){mode="AI 不可用，已用本地摘录。请检查密钥、额度或网络。";}
        }
        JSONArray rows=new JSONArray();int time=0,merged=0;
        for(Item x:choices){
            String body=x.summary.isEmpty()?Agent.clip(x.body,180):x.summary;
            int cost=15+(x.title.length()+body.length())/5;
            if(cost+time>budget)continue;
            JSONArray links=new JSONArray();
            for(Item other:x.related)links.put(new JSONArray().put(other.url).put(other.key()).put(other.title));
            merged+=links.length();
            rows.put(new JSONArray().put(x.title).put(x.url).put(x.key()).put(x.reason).put(body).put(links).put(!x.summary.isEmpty()).put(x.date));
            time+=cost;
            if(rows.length()==10)break;
        }
        String report="获取 "+all.size()+" 条 · 入选 "+rows.length()+" 件 · 合并 "+merged+" 条 · 约 "+time+" 秒\n"+mode+failures;
        if(Thread.currentThread().isInterrupted()||!day.equals(LocalDate.now().toString()))return "";
        SharedPreferences.Editor edit=p.edit().putString("attempt",day);
        if(rows.length()>0)edit.putString("date",day).putString("report",report).putString("rows",rows.toString());
        edit.apply();return report;
    }
    static byte[] download(String source)throws Exception{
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
}
