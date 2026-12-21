package io.github.charleshwang497.enough;

public class ZhiTest {
    public static void main(String[] args){
        PreferencesPlan p=new PreferencesPlan("读书","科技","广告",4,8);
        assert Zhi.known("帮我订阅少数派").equals(Sources.urls[0]);
        assert Zhi.known("取消订阅少数派")==null;
        assert Zhi.known("Google 的市场份额")==null;
        assert Zhi.intent("我订阅了哪些来源？")==Zhi.Intent.LIST;
        assert Zhi.intent("帮我暂停少数派")==Zhi.Intent.PAUSE;
        assert Zhi.intent("恢复订阅少数派")==Zhi.Intent.RESUME;
        assert Zhi.intent("取消订阅少数派")==Zhi.Intent.REMOVE;
        assert Zhi.intent("今天还有什么")==Zhi.Intent.TODAY;
        assert Zhi.matches("暂停少数派","少数派 · 效率生活","sspai.com");
        assert !Zhi.matches("暂停少数派","IT之家","ithome.com");
        Zhi.Reply a=Zhi.offline("帮我找 AI 编程的博客",p,"",false);
        assert a.query.equals("AI 编程"):a.query;
        assert a.rules==null;
        Zhi.Reply b=Zhi.offline("每天三条，两分钟",p,"",false);
        assert b.query.isEmpty()&&b.rules.minutes==2&&b.rules.count==3;
        assert b.rules.terms.equals(p.terms);
        assert Zhi.offline("帮我找量子计算的信息源",p,"",true).query.equals("量子计算");
        assert Zhi.offline("再找一些",p,"机器人",false).query.equals("机器人");
        System.out.println("Zhi OK");
    }
}
