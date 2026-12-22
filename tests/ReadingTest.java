package io.github.charleshwang497.enough;

import java.util.*;
import java.time.LocalDate;
import static io.github.charleshwang497.enough.Digest.*;
public class ReadingTest {
    static Item article(String src,int i){
        Item item=new Item();
        item.source=src;item.title="开源开发者工具更新 "+i;item.date="2026-01-02";item.url=src+"/"+i;
        return item;
    }
    public static void main(String[] args){
        LocalDate day=LocalDate.parse("2026-01-02");
        long n=day.toEpochDay();
        String raw=Reading.record("","one","A","Android 研发",3,n);
        assert new Reading(raw,n).interest("A","开源软件")==6;
        assert new Reading(raw,n+65).interest("A","开源软件")==2;
        assert new Reading(raw,n+180).samples==0;
        raw=Reading.record(raw,"one","A","Android 研发",-3,n);
        assert new Reading(raw,n).samples==1;
        assert new Reading(raw,n).interest("A","科技")==-3;
        assert new Reading(Reading.record(raw,"one","A","Android 研发",0,n),n).samples==0;
        Reading m=new Reading(raw,n);
        List<Item> a=new ArrayList<>(),b=new ArrayList<>();
        for(int i=0;i<5;i++){a.add(article("A",i));b.add(article("B",i));}
        assert Reading.overlap(Arrays.asList(a,b),m).optInt(4)==100;
        b.set(0,article("B",42));
        assert Reading.overlap(Arrays.asList(a,b),m).optInt(4)==80;
        assert Reading.overlap(Arrays.asList(a,b),m).optString(0).equals("A");
        assert Reading.overlap(Arrays.asList(a,b.subList(0,4)),m).length()==0;
        b.set(1,article("B",44));
        assert Reading.overlap(Arrays.asList(a,b),m).length()==0;
        m.prioritize(a,day);
        assert Reading.quiet(true,1,a);
        assert !Reading.quiet(false,1,a);
        assert !Reading.quiet(true,0,a);
        a.get(2).title="重大更新：安全修复";
        m.prioritize(a,day);assert !Reading.quiet(true,1,a);
        assert a.get(0).title.startsWith("重大");
        Item routine=article("B",1);routine.importance=-1;
        assert new Reading("",n).weight(routine,day)<3;
        for(int i=0;i<130;i++)raw=Reading.record(raw,"id"+i,"A","AI",1,n);
        assert new Reading(raw,n).samples==120;
        System.out.println("Reading OK");
    }
}
