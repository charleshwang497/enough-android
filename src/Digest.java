package io.github.charleshwang497.enough;

import java.util.*;
import java.io.*;
import java.net.*;
import javax.xml.parsers.*;
import org.xml.sax.*;
import org.xml.sax.helpers.DefaultHandler;

public class Digest {
    static class Item {
        String title="", url="", body="", reason="";
        int score, seconds;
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
            if(x.seconds>budget||used.contains(x.key())||used.contains(x.url))continue;
            used.add(x.key()); used.add(x.url); budget-=x.seconds; out.add(x);
            if(out.size()==10)break;
        }
        return out;
    }
    static String match(String s,String words){
        for(String w:words.toLowerCase(Locale.ROOT).split("[,，\\s]+"))
            if(!w.isEmpty()&&s.contains(w))return w;
        return null;
    }
}
