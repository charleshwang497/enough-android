package io.github.charleshwang497.enough;

import java.util.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.io.*;
import java.net.*;
import javax.xml.parsers.*;
import org.xml.sax.*;
import org.xml.sax.helpers.DefaultHandler;

public class Digest {
    static class Item {
        String title="", url="", body="", reason="";
        int score, seconds, priority, importance;
        String source="";
        List<Item> related=new ArrayList<>();
        String summary="",date="";
        Set<String> grams;
        Set<String> tokens(){
            if(grams==null){
                grams=new HashSet<>();
                String k=key();
                for(int i=1;i<k.length();i++)grams.add(k.substring(i-1,i+1));
            }
            return grams;
        }
        String key(){return title.toLowerCase(Locale.ROOT).replaceAll("[\\p{P}\\s]+","");}
    }
    static boolean secure(String url){
        try {
            URI u=URI.create(url);
            return "https".equalsIgnoreCase(u.getScheme()) && u.getHost()!=null && u.getUserInfo()==null;
        } catch(Exception e){return false;}
    }
    static String clean(String s){
        return s.replaceAll("<[^>]*>"," ").replaceAll("\\s+"," ").trim();
    }
    static List<Item> parse(InputStream in) throws Exception {
        List<Item> result=new ArrayList<>();
        SAXParserFactory factory=SAXParserFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.newSAXParser().parse(in,new DefaultHandler(){
            Item item;
            StringBuilder value=new StringBuilder();
            int depth, fieldDepth;
            String field="";
            public InputSource resolveEntity(String p,String s) throws SAXException {throw new SAXException();}
            public void startElement(String u,String n,String q,Attributes a) throws SAXException {
                if(++depth>64) throw new SAXException();
                if(depth==1 && !Arrays.asList("feed","rss","RDF").contains(n)) throw new SAXException();
                if(item==null){
                    if(n.equals("entry")||n.equals("item")) item=new Item();
                } else if(fieldDepth==0){
                    fieldDepth=depth; field=n; value.setLength(0);
                    if(n.equals("link") && secure(a.getValue("href")) &&
                      (a.getValue("rel")==null || "alternate".equals(a.getValue("rel"))))
                        item.url=a.getValue("href");
                }
            }
            public void characters(char[] c,int i,int len){
                if(fieldDepth>0 && value.length()<8192)value.append(c,i,Math.min(len,8192-value.length()));
            }
            public void endElement(String u,String n,String q){
                if(depth==fieldDepth){
                    String v=clean(value.toString());
                    if(field.equals("title"))item.title=v;
                    if(field.equals("published")||field.equals("pubDate")||field.equals("date")||
                       field.equals("updated")&&item.date.isEmpty()){
                        try{
                            item.date=(v.contains("T")&&v.matches("[0-9]{4}-.*")?
                                OffsetDateTime.parse(v).toZonedDateTime():ZonedDateTime.parse(v,DateTimeFormatter.RFC_1123_DATE_TIME))
                                .withZoneSameInstant(ZoneId.systemDefault()).toLocalDate().toString();
                        }catch(Exception ignored){}
                    }
                    if(field.equals("link")&&secure(v))item.url=v;
                    if(Arrays.asList("description","summary","content","encoded").contains(field)&&item.body.isEmpty())item.body=v;
                    fieldDepth=0;
                }else if(fieldDepth==0 && item!=null && (n.equals("entry")||n.equals("item"))){
                    if(!item.key().isEmpty()&&secure(item.url)&&result.size()<100)result.add(item);
                    item=null;
                }
                depth--;
            }
        });
        return result;
    }
    static List<Item> select(List<Item> input,String terms,String blocked,Set<String> seen,int budget){
        return rank(input,terms,blocked,seen,budget,10,true);
    }
    static List<Item> rank(List<Item> input,String terms,String blocked,Set<String> seen,int budget,int limit,boolean uniqueTitles){
        List<Item> sorted=new ArrayList<>(), out=new ArrayList<>();
        for(Item x:input){
            if(seen.contains(x.key())||seen.contains(x.url))continue;
            String title=x.title.toLowerCase(Locale.ROOT), all=title+" "+x.body.toLowerCase(Locale.ROOT);
            if(match(all,blocked)!=null)continue;
            String hit=match(title,terms);
            x.score=hit==null?1:2;
            if(hit==null)hit=match(all,terms);
            if(hit==null&&!terms.trim().isEmpty())continue;
            x.reason=hit==null?"来自订阅":(x.score==2?"标题":"正文")+"匹配「"+hit+"」";
            x.seconds=15+(x.title.length()+Math.min(x.body.length(),180))/5;
            sorted.add(x);
        }
        Collections.sort(sorted,(a,b)->b.score-a.score);
        Set<String> used=new HashSet<>();
        for(Item x:sorted){
            if(x.seconds>budget||uniqueTitles&&used.contains(x.key())||used.contains(x.url))continue;
            used.add(x.key()); used.add(x.url); budget-=x.seconds; out.add(x);
            if(out.size()==limit)break;
        }
        return out;
    }
    static boolean same(Item a,Item b){
        if(a.url.equals(b.url)||a.key().equals(b.key()))return true;
        Set<String> x=a.tokens(), y=b.tokens();
        if(Math.min(x.size(),y.size())<8 ||
           !a.title.replaceAll("[^0-9]","").equals(b.title.replaceAll("[^0-9]","")))return false;
        int common=0;
        for(String t:x)if(y.contains(t))common++;
        return 200*common>=78*(x.size()+y.size());
    }
    static List<Item> group(List<Item> items){
        List<Item> groups=new ArrayList<>();
        outer:for(Item x:items){
            for(Item g:groups)if(same(g,x)){
                if(!g.url.equals(x.url))g.related.add(x);
                continue outer;
            }
            groups.add(x);
        }
        return groups;
    }
    static String match(String s,String words){
        for(String w:words.toLowerCase(Locale.ROOT).split("[,，\\s]+"))
            if(!w.isEmpty()&&s.contains(w))return w;
        return null;
    }
}
