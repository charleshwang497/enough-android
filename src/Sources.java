package io.github.charleshwang497.enough;

import java.net.*;
import java.util.*;
import java.util.regex.*;

final class Sources {
    static final String[] names={"少数派 · 效率生活","IT之家 · 科技快讯","Science · 科学新闻","Ars Technica · 深度科技","Google · 官方博客","Folo · 版本更新","Read You · 版本更新"};
    static final String[] urls={"https://sspai.com/feed","https://www.ithome.com/rss/","https://www.science.org/rss/news_current.xml","https://feeds.arstechnica.com/arstechnica/index","https://blog.google/rss/","https://github.com/RSSNext/Folo/releases.atom","https://github.com/ReadYouApp/ReadYou/releases.atom"};
    static String name(String url){
        int i=Arrays.asList(urls).indexOf(url);
        return i<0?url:names[i];
    }
    static String normalize(String raw){
        String s=raw.trim();
        Matcher repo=Pattern.compile("(?i)(?:(?:https://)?github\\.com/)?([a-z0-9_.-]+/[a-z0-9_.-]+?)(?:\\.git)?(?:/releases)?/?").matcher(s);
        if(repo.matches()&&(s.contains("github.com/")||!s.split("/")[0].contains(".")))s="https://github.com/"+repo.group(1)+"/releases.atom";
        else if(!s.contains("://")&&s.contains("."))s="https://"+s;
        if(!Digest.secure(s))throw new IllegalArgumentException();
        URI u=URI.create(s).normalize();
        return u.toString().split("#",2)[0];
    }
    static Set<String> discover(String base,String html){
        Set<String> result=new LinkedHashSet<>();
        Matcher tags=Pattern.compile("(?i)<link\\s+[^>]{1,2048}>").matcher(html);
        while(tags.find()&&result.size()<6){
            String tag=tags.group();
            if(!tag.toLowerCase(Locale.ROOT).matches("(?s).*application/(rss|atom)\\+xml.*"))continue;
            Matcher href=Pattern.compile("(?i)\\shref\\s*=\\s*['\"]([^'\"]+)['\"]").matcher(tag);
            if(href.find())try{
                String url=URI.create(base).resolve(href.group(1).replace("&amp;","&")).toString();
                if(Digest.secure(url))result.add(normalize(url));
            }catch(IllegalArgumentException ignored){}
        }
        return result;
    }
    static Set<String> split(String text){
        Set<String> out=new LinkedHashSet<>();
        for(String s:text.split("\n"))if(!s.trim().isEmpty())out.add(s.trim());
        return out;
    }
}
