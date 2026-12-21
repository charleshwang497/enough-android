package io.github.charleshwang497.enough;
public class SetupTest {
    public static void main(String[] args)throws Exception{
        PreferencesPlan initial=new PreferencesPlan("","","",3,10);
        PreferencesPlan a=initial.local("我想关注 AI 和开源，每天五条，三分钟，屏蔽广告");
        assert a.count==5&&a.minutes==3&&a.terms.contains("GitHub")&&a.blocked.equals("广告"):a.json();
        PreferencesPlan b=a.local("改成每天两条，十五分钟");
        assert b.count==2&&b.minutes==15&&b.terms.equals(a.terms);
        assert PreferencesPlan.decode(b.json()).count==2;
        assert b.local("清空屏蔽").blocked.isEmpty();
        assert b.local("只看科学和太空").terms.startsWith("科学,太空");
        assert Sources.normalize("github.com/RSSNext/Folo").equals(Sources.urls[5]);
        assert Sources.normalize("RSSNext/Folo").equals(Sources.urls[5]);
        assert Sources.normalize("https://github.com/RSSNext/Folo/releases").equals(Sources.urls[5]);
        assert Sources.normalize("sspai.com/feed").equals(Sources.urls[0]);
        assert Sources.discover("https://example.org/about","<link type='application/rss+xml' href='/feed'>").contains("https://example.org/feed");
        assert Sources.discover("https://example.org/","<link type='application/atom+xml' href='http://example.org/feed'>").isEmpty();
        assert Agent.endpoint(1,"").contains("api.deepseek.com");
        assert Agent.endpoint(2,"abc").startsWith("https://abc.cn-beijing.");
        try{Agent.endpoint(2,"bad.com/");throw new AssertionError();}catch(IllegalArgumentException ok){}
        System.out.println("Setup OK");
    }
}
