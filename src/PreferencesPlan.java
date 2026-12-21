package io.github.charleshwang497.enough;

import java.util.*;
import java.util.regex.*;
import org.json.*;

final class PreferencesPlan {
    String goal,terms,blocked;
    int minutes,count;
    PreferencesPlan(String g,String t,String b,int m,int n){
        if(m<1||m>15||n<1||n>10||g.length()>160||t.length()>240||b.length()>240)throw new IllegalArgumentException();
        goal=g;terms=t;blocked=b;minutes=m;count=n;
    }
    JSONObject json()throws Exception{
        return new JSONObject().put("goal",goal).put("terms",terms).put("blocked",blocked).put("minutes",minutes).put("count",count);
    }
    static PreferencesPlan decode(JSONObject o)throws Exception{
        return new PreferencesPlan(o.getString("goal"),o.getString("terms"),o.getString("blocked"),o.getInt("minutes"),o.getInt("count"));
    }
    static int number(String text,String unit,int old,int max){
        Matcher m=Pattern.compile("([0-9]+|十五|十四|十三|十二|十一|十|[一二两三四五六七八九])\\s*"+unit).matcher(text);
        if(!m.find())return old;
        String v=m.group(1).replace("两","二");
        int n=Arrays.asList("零","一","二","三","四","五","六","七","八","九","十","十一","十二","十三","十四","十五").indexOf(v);
        if(n<0)n=Integer.parseInt(v);
        return Math.min(max,Math.max(1,n));
    }
    static String join(String terms,String more){
        Set<String> words=new LinkedHashSet<>(Arrays.asList((terms+","+more).split("[,，、\\s]+")));
        words.remove("");return String.join(",",words);
    }
    PreferencesPlan local(String input){
        String t=terms,b=blocked,g=goal;
        if(input.contains("清空关注")||input.contains("不限主题")){t="";g="";}
        if(input.contains("清空屏蔽"))b="";
        for(String part:input.split("[，,。；;！\\n]")){
            String s=part.trim();
            Matcher minus=Pattern.compile("(?:不要看?|不想看|排除|屏蔽|过滤掉?|不看)(.+)").matcher(s);
            if(minus.find()&&!s.contains("清空屏蔽")){b=join(b,minus.group(1));continue;}
            Matcher plus=Pattern.compile("(关注|只看|想看|订阅|加上|增加)(.+)").matcher(s);
            if(plus.find()&&!s.contains("清空关注")){
                String topic=plus.group(2).split("每天|每日|每次|最多|控制在",-1)[0].trim();
                if(topic.isEmpty())continue;
                if(plus.group(1).equals("只看"))t="";
                t=join(t,topic.replaceAll("以及|还有|和|与",","));
                if(t.toLowerCase(Locale.ROOT).contains("ai"))t=join(t,"AI,人工智能");
                if(t.contains("科学"))t=join(t,"science,research");
                if(t.contains("太空"))t=join(t,"space,NASA");
                if(t.contains("编程"))t=join(t,"programming,coding");
                if(t.contains("开源"))t=join(t,"GitHub,open-source");
                g=Agent.clip("关注"+t,150);
            }
        }
        return new PreferencesPlan(g,t,b,number(input,"分钟",minutes,15),number(input,"[条篇件]",count,10));
    }
    int[] recommend(){
        String s=(terms+goal).toLowerCase(Locale.ROOT);
        if(s.matches(".*(科学|研究|太空|物理|生物).*"))return new int[]{2,3};
        if(s.matches(".*(开源|开发|编程|github).*"))return new int[]{0,1,3,4};
        if(s.matches(".*(生活|效率|设计).*"))return new int[]{0,4};
        return new int[]{1,4,3};
    }
}
