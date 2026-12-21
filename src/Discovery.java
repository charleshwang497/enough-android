package io.github.charleshwang497.enough;

import java.io.*;
import java.net.*;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;

final class Discovery {
    interface Web { byte[] read(Hit hit)throws Exception; }
    static byte[] fetch(Hit hit)throws Exception{
        for(int hop=0;hop<=3;hop++){
            if(Thread.currentThread().isInterrupted())throw new InterruptedException();
            checkHost(hit.url);
            HttpURLConnection c=(HttpURLConnection)new URL(hit.url).openConnection();
            c.setConnectTimeout(4000);c.setReadTimeout(5000);c.setInstanceFollowRedirects(false);
            try{
                int status=c.getResponseCode();
                if(status==301||status==302||status==303||status==307||status==308){
                    hit.url=URI.create(hit.url).resolve(c.getHeaderField("Location")).toString();
                    continue;
                }
                if(status!=200)throw new IOException();
                try(InputStream in=c.getInputStream()){
                    ByteArrayOutputStream buf=new ByteArrayOutputStream();
                    byte[] bytes=new byte[8192];int n;
                    while((n=in.read(bytes))!=-1){
                        if(buf.size()+n>2000000||Thread.currentThread().isInterrupted())throw new IOException();
                        buf.write(bytes,0,n);
                    }
                    return buf.toByteArray();
                }
            }finally{c.disconnect();}
        }
        throw new IOException();
    }
    static final class Hit {
        String url;final String name,topic;
        int matches,total;
        String sample="",date="";
        Hit(String u,String n,String t){url=u;name=n;topic=t;}
    }
    static List<String> topics(String text,String updated,String old){
        Set<String> terms=new LinkedHashSet<>();
        String lead=text.trim().split("[，,。；;！\\n]|每天|每日|最多|屏蔽|不要|排除|不看",-1)[0]
            .replaceFirst("^.*?(?:关注|订阅|想看|只看|了解|搜索|找找|推荐|找一下|追踪|帮我找)","")
            .replaceFirst("^(给我|一些|几个|关于|有关|一下|我想|帮我)+","")
            .replaceFirst("(的)?(相关)?(最新)?(信息源|资讯|新闻|动态|消息|报道|进展|来源|订阅源|内容)$","").trim();
        if(lead.matches(".*(?:分钟|[条篇件]$|清空|改成|改为|取消|不限|过滤|加上|减少|调整).*"))lead="";
        if(!lead.isEmpty())for(String t:lead.split("以及|还有|和|与|、"))add(terms,t);
        if(terms.isEmpty()&&!updated.equals(old))for(String t:updated.split("[,，、]"))if(!Arrays.asList(old.split("[,，、]")).contains(t))add(terms,t);
        return new ArrayList<>(terms);
    }
    static void add(Set<String> out,String raw){
        String t=raw.trim();
        if(out.size()<2&&t.length()>=2&&t.length()<=40&&!t.matches(".*[:/@?=].*")&&!t.startsWith("sk-"))out.add(t);
    }
    static String news(String term)throws Exception{
        return "https://news.google.com/rss/search?q="+URLEncoder.encode(term,"UTF-8")+"&hl=zh-CN&gl=CN&ceid=CN:zh-Hans";
    }
    static String directory(String term)throws Exception{
        return "https://cloud.feedly.com/v3/search/feeds?query="+URLEncoder.encode(term,"UTF-8")+"&count=8";
    }
    static boolean allowed(String url){
        if(!Digest.secure(url)||url.length()>650)return false;
        URI u=URI.create(url);
        String host=u.getHost().toLowerCase(Locale.ROOT);
        return (u.getPort()==-1||u.getPort()==443)&&host.matches("[a-z0-9.-]+\\.[a-z]{2,}")&&
            !host.matches(".*\\.(local|internal|localhost|lan|home|test|invalid|onion)")&&u.getFragment()==null;
    }
    static void checkHost(String url)throws Exception{
        if(!allowed(url))throw new IOException();
        for(InetAddress ip:InetAddress.getAllByName(URI.create(url).getHost())){
            byte[] b=ip.getAddress();
            if(ip.isAnyLocalAddress()||ip.isLinkLocalAddress()||ip.isLoopbackAddress()||ip.isSiteLocalAddress()||
               ip.isMulticastAddress()||(b.length==16&&(b[0]&254)==252)||
               (b.length==4&&(b[0]&255)==100&&(b[1]&192)==64))throw new IOException();
        }
    }
    static List<Hit> candidates(String term,byte[] json)throws Exception{
        JSONArray data=new JSONObject(new String(json,"UTF-8")).getJSONArray("results");
        List<Hit> out=new ArrayList<>();
        for(int i=0;i<data.length()&&out.size()<5;i++){
            JSONObject row=data.getJSONObject(i);
            String u=row.optString("feedId",row.optString("id")).replaceFirst("^feed/","").replaceFirst("^http://","https://");
            if(allowed(u))out.add(new Hit(u,Agent.clip(Digest.clean(row.optString("title",URI.create(u).getHost())),55),term));
        }
        return out;
    }
    static Hit verify(Hit h,byte[] bytes)throws Exception{
        if(new String(bytes,"UTF-8").contains("<!DOCTYPE"))return null;
        List<Digest.Item> items=Digest.parse(new ByteArrayInputStream(bytes));
        h.total=items.size();
        String term=h.topic.toLowerCase(Locale.ROOT);

        for(Digest.Item item:items){
            if(h.sample.isEmpty())h.sample=item.title;
            if(item.date.compareTo(h.date)>0)h.date=item.date;
            if((item.title+" "+item.body).toLowerCase(Locale.ROOT).contains(term)){
                if(h.matches++==0)h.sample=item.title;
            }
        }
        if(h.total==0||h.matches==0&&(h.url.startsWith("https://news.google.com/")||!h.name.toLowerCase(Locale.ROOT).contains(term)))return null;
        if(!h.date.isEmpty()&&h.date.compareTo(LocalDate.now().minusDays(180).toString())<0)return null;
        return h;
    }
    static List<Hit> search(List<String> topics,Set<String> existing,Web web){
        ExecutorService pool=Executors.newFixedThreadPool(4);
        CompletionService<List<Hit>> queue=new ExecutorCompletionService<>(pool);
        List<Hit> found=new ArrayList<>();
        Set<String> visited=new HashSet<>(existing);
        int pending=0;
        long stop=System.nanoTime()+TimeUnit.SECONDS.toNanos(18);
        try{
            for(String term:topics){
                queue.submit(()->candidates(term,web.read(new Hit(directory(term),"",term))));pending++;
                Hit news=new Hit(news(term),"Google 新闻 · "+term,term);
                if(visited.add(news.url)){submit(queue,news,web);pending++;}
            }
            while(pending-->0){
                Future<List<Hit>> f=queue.poll(Math.max(0,stop-System.nanoTime()),TimeUnit.NANOSECONDS);
                if(f==null)break;
                try{
                    for(Hit h:f.get()){
                        if(h.total>0){if(!existing.contains(h.url)&&found.stream().noneMatch(prev->prev.url.equals(h.url)))found.add(h);}
                        else if(visited.add(h.url)){submit(queue,h,web);pending++;}
                    }
                }catch(ExecutionException ignored){}
            }
        }catch(InterruptedException e){Thread.currentThread().interrupt();}
        catch(Exception ignored){}finally{pool.shutdownNow();}
        Collections.sort(found,(a,b)->Integer.compare(b.matches,a.matches));
        return found;
    }
    static void submit(CompletionService<List<Hit>> queue,Hit hit,Web web){
        queue.submit(()->{
            Hit verified=verify(hit,web.read(hit));
            return verified==null?Collections.emptyList():Collections.singletonList(verified);
        });
    }
}
