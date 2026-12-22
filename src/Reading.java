package io.github.charleshwang497.enough;

import java.util.*;
import java.time.LocalDate;
import org.json.*;
import static io.github.charleshwang497.enough.Digest.*;

final class Reading {
    static final String[][] subjects={
        {"人工智能","人工智能","大模型","机器学习","ai","llm","agent","gpt","模型推理"},
        {"开发与开源","开源","编程","开发者","github","android","python","rust","kotlin","open source"},
        {"科学与太空","科学","科研","研究","太空","航天","物理","science","space","nasa"},
        {"设计与效率","设计","效率","工作流","笔记","design","productivity"},
        {"硬件","芯片","硬件","显卡","处理器","手机","gpu","chip","iphone"},
        {"商业","商业","经济","市场","融资","财报","economy","business"}
    };
    static String topic(String title){
        String lower=title.toLowerCase(Locale.ROOT);
        for(String[] row:subjects)for(int i=1;i<row.length;i++){
            String token=row[i];
            if(token.equals("ai")?lower.matches(".*(?<![a-z])ai(?![a-z]).*"):lower.contains(token))return row[0];
        }
        return "";
    }
    static String identity(String url){return UUID.nameUUIDFromBytes(url.getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString();}
    static JSONArray parseLog(String raw){
        try{return new JSONArray(raw);}catch(Exception ignored){return new JSONArray();}
    }
    static String record(String raw,String url,String source,String title,int amount,long day){
        JSONArray log=parseLog(raw),next=new JSONArray();
        String id=identity(url);
        if(amount!=0)next.put(new JSONArray().put(id).put(identity(source)).put(topic(title)).put(amount).put(day));
        for(int i=0;i<log.length()&&next.length()<120;i++){
            JSONArray e=log.optJSONArray(i);
            if(e!=null&&!id.equals(e.optString(0))&&day-e.optLong(4)<180)next.put(e);
        }
        return next.toString();
    }
    final Map<String,Integer> scores=new HashMap<>();
    int samples;
    Reading(String raw,long now){
        JSONArray log=parseLog(raw);
        for(int i=0;i<log.length();i++){
            JSONArray e=log.optJSONArray(i);if(e==null)continue;
            long age=now-e.optLong(4);if(age<0||age>=180)continue;
            int weight=e.optInt(3);
            if(age>=60)weight/=2;
            if(weight==0)continue;
            samples++;
            for(String key:new String[]{e.optString(1),e.optString(2)})
                if(!key.isEmpty())scores.put(key,scores.getOrDefault(key,0)+weight);
        }
    }
    int interest(String source,String title){
        int a=scores.getOrDefault(identity(source),0),b=scores.getOrDefault(topic(title),0);
        return Math.max(-6,Math.min(6,a+b));
    }
    int weight(Item x,LocalDate day){
        int fresh=x.date.isEmpty()?1:x.date.compareTo(day.minusDays(2).toString())>=0?3:
            x.date.compareTo(day.minusDays(7).toString())>=0?1:-5;
        String title=x.title.toLowerCase(Locale.ROOT);
        boolean urgent=title.matches(".*(紧急|重大更新|安全修复|召回|正式发布|重大突破|强制升级|critical update|security update|breaking change).*");
        int pref=interest(x.source,x.title);
        int points=fresh+pref+(x.score==2?4:0)+(urgent?6:0)+(x.related.isEmpty()?0:2);
        if(title.matches(".*(促销|限时优惠|抽奖|每日汇总|每日一图|周报|weekly roundup).*"))points-=4;
        if(title.matches(".*(官宣预热|例行维护|每日壁纸|新品预热|例行更新|daily digest|sponsored).*"))points-=3;
        if(x.importance>0&&fresh>=0)points+=3;
        if(x.importance<0&&x.score!=2&&!urgent)points-=4;
        if(urgent&&fresh>=0)points=Math.max(4,points);
        return points;
    }
    void prioritize(List<Item> list,LocalDate day){
        for(Item x:list)x.priority=weight(x,day);
        list.sort((a,b)->Integer.compare(b.priority,a.priority));
    }
    static boolean quiet(boolean complete,int checked,List<Item> candidates){
        if(!complete||checked==0)return false;
        for(Item x:candidates)if(x.priority>=3)return false;
        return true;
    }
    static JSONArray overlap(List<List<Item>> feeds,Reading memory){
        JSONArray best=new JSONArray();int top=0;
        for(int a=0;a<feeds.size();a++)for(int b=a+1;b<feeds.size();b++){
            List<Item> x=sample(feeds.get(a)),y=sample(feeds.get(b));
            int n=Math.min(x.size(),y.size());if(n<5)continue;
            Set<Integer> used=new HashSet<>();
            for(Item left:x)for(int j=0;j<y.size();j++)
                if(!used.contains(j)&&same(left,y.get(j))){used.add(j);break;}
            int pct=used.size()*100/n;
            if(pct<75||pct<=top)continue;
            String u=x.get(0).source,v=y.get(0).source;
            if(u.equals(v))continue;
            int su=memory.scores.getOrDefault(identity(u),0),sv=memory.scores.getOrDefault(identity(v),0);
            boolean dropA=su==sv?x.size()<y.size():su<sv;
            best=new JSONArray().put(dropA?u:v).put(dropA?v:u).put(used.size()).put(n).put(pct);
            top=pct;
        }
        return best;
    }
    static List<Item> sample(List<Item> feed){
        Set<String> keys=new HashSet<>(),urls=new HashSet<>();List<Item> out=new ArrayList<>();
        for(Item x:feed){
            if(x.title.length()<=300&&x.key().length()>=6&&keys.add(x.key())&&urls.add(x.url))out.add(x);
            if(out.size()==20)break;
        }
        return out;
    }
}
