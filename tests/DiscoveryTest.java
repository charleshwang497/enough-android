package io.github.charleshwang497.enough;
import java.nio.file.*;
import java.util.*;
import java.io.*;

public class DiscoveryTest {
    static byte[] data(String path)throws Exception{return Files.readAllBytes(Paths.get("build/"+path));}
    public static void main(String[] args)throws Exception{
        assert Discovery.topics("我想关注 AI 和开源，每天五条","","").equals(Arrays.asList("AI","开源"));
        assert Discovery.topics("我想了解量子计算的最新进展","","").get(0).equals("量子计算");
        assert Discovery.topics("改成每天两条","","").isEmpty();
        for(String url:new String[]{"http://example.org/rss","https://127.0.0.1/feed","https://localhost/","https://internal.local/","https://secret@example.com","https://example.org:8443"})assert !Discovery.allowed(url);
        String xml="<rss><channel><item><title>Android SDK</title><link>https://example.org/test</link></item></channel></rss>";
        assert Discovery.verify(new Discovery.Hit("","test","Android"),xml.getBytes())!=null;
        assert Discovery.verify(new Discovery.Hit("","test","other"),xml.getBytes())==null;
        assert Discovery.verify(new Discovery.Hit("","test","Android"),xml.replace("<item>","<item><pubDate>Wed, 02 Oct 2002 13:00:00 GMT</pubDate>").getBytes())==null;
        if(args.length>0){
            List<Discovery.Hit> found=Discovery.search(Arrays.asList("Android"),Collections.emptySet(),h->{
                if(h.url.startsWith("https://cloud.feedly"))return data("cloud.feedly.com.tmp");
                if(h.url.startsWith("https://news.google.com"))return data("news.google.com.tmp");
                if(h.url.contains("www.androidcentral.com")){h.url="https://www.androidcentral.com/feeds.xml";return data("www.androidcentral.com.feed");}
                if(h.url.contains("www.androidguys.com"))return data("www.androidguys.com.feed");
                throw new IOException();
            });
            for(Discovery.Hit h:found)System.out.println(h.url+" "+h.total+" articles, "+h.matches+" matches");
            assert found.size()>=2;
        }
        System.out.println("Discovery OK");
    }
}
