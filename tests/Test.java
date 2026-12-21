package io.github.charleshwang497.enough;
import static io.github.charleshwang497.enough.Digest.*;
import java.io.*;
import java.util.*;
public class Test {
    static List<Item> xml(String s)throws Exception{
        return parse(new ByteArrayInputStream(s.getBytes("UTF-8")));
    }
    public static void main(String[] args)throws Exception{
        List<Item> a=xml("<rss><channel><item><title>发布</title><description>AI</description><link>https://a.com</link></item></channel></rss>");
        a.addAll(xml("<feed xmlns='http://www.w3.org/2005/Atom'><entry><title>AI!</title><link href='https://b.com'/></entry></feed>"));
        assert a.size()==2;
        a.add(a.get(1));
        assert select(a,"ai","",new HashSet<>(),60).size()==2;
        assert select(a,"ai","",new HashSet<>(),16).get(0)==a.get(1);
        assert select(a,"","AI",new HashSet<>(),60).isEmpty();
        assert select(a,"","",Collections.singleton("ai"),60).size()==1;
        assert select(a,"","",new HashSet<>(),10).isEmpty();
        assert !secure("javascript:alert(1)");
        if(args.length>0)for(String path:args){
            List<Item> feed=parse(new FileInputStream(path));
            System.out.println(path+" "+feed.size());
            assert !feed.isEmpty();
        }
        System.out.println("OK");
    }
}
