package io.github.charleshwang497.enough;

import java.util.*;
import java.util.regex.*;
import org.json.*;

final class Zhi {
    enum Intent {LIST, PAUSE, RESUME, REMOVE, TODAY, HELP, SEARCH, RULES, TALK}
    static Intent intent(String text){
        String s=text.trim();
        if(s.matches(".*(暂停|停一下|停用).*"))return Intent.PAUSE;
        if(s.matches(".*(恢复订阅|恢复|重新启用).*"))return Intent.RESUME;
        if(s.matches(".*(取消订阅|删除来源|退订|移除).*"))return Intent.REMOVE;
        if(s.matches(".*(我的订阅|我的来源|订阅列表|订阅了|订了哪些|管理订阅|关注了|查看订阅).*"))return Intent.LIST;
        if(s.matches(".*(今日简报|今天的简报|今天有什么|今天还有|今天读什么).*"))return Intent.TODAY;
        if(s.matches("(你好|嗨|小知|你好小知|帮助|你是谁|你能做什么|怎么用|谢谢)[！!。？?]*"))return Intent.HELP;
        if(s.matches(".*(找|搜|推荐|订阅|添加|来源|信息源).*"))return Intent.SEARCH;
        if(s.matches(".*(分钟|[0-9一二三四五六七八九十两]条|清空|屏蔽|不限主题|只看|过滤|排除).*"))return Intent.RULES;
        return Intent.TALK;
    }
    static String topic(String input){
        return input.trim().replaceFirst("^(?:小知[，, ]*|请|帮我|我想|给我|一下|搜一搜|搜索|搜|找一下|找找|找|推荐|几个|一些|有关|关于|订阅|添加|看|了解|关注)+","")
            .split("[，,。？?！!]|每天|每日|最多",-1)[0].replaceFirst("(相关)?的?(信息源|订阅源|来源|资讯|新闻|博客|内容|报道|动态)$","").trim();
    }
    static String known(String input){
        String s=input.trim().replaceFirst("^(?:小知[，, ]*|请|帮我|我想|直接|添加|订阅|关注|一下|把|给我)+","")
            .replaceFirst("(的订阅|的更新|加入订阅|加进来)?[。！! ]*$","").trim();
        for(int i=0;i<Sources.names.length;i++){
            if(Sources.names[i].split(" · ")[0].equalsIgnoreCase(s))return Sources.urls[i];
        }
        return null;
    }
    static boolean matches(String request,String name,String host){
        String term=request.replaceAll("暂停|停一下|停用|恢复订阅|恢复|重新启用|取消订阅|删除来源|退订|移除|帮我|一下|请|[，。！？ ]","").toLowerCase(Locale.ROOT);
        return term.isEmpty()||term.equals("全部")||term.equals("所有")||(name+" "+host).toLowerCase(Locale.ROOT).contains(term);
    }
    static final class Reply {
        final String words,query;
        final PreferencesPlan rules;
        Reply(String w,String q,PreferencesPlan r){words=w;query=q;rules=r;}
    }
    static Reply offline(String text,PreferencesPlan base,String previous,boolean failed){
        String prefix=failed?"模型暂时不可用，已切到本地。":"";
        boolean rules=intent(text)==Intent.RULES||text.matches(".*(分钟|[0-9一二三四五六七八九十两]条|屏蔽|过滤|只看|不限主题).*");
        String q=topic(text);
        if(text.matches(".*(换一批|再找一些|继续找|再找几个).*"))q=previous;
        if(text.matches(".*(是什么|为什么|怎么|？|吗|你好|谢谢).*")&&intent(text)==Intent.TALK)
            return new Reply(prefix+"本地模式可以找来源和管理订阅。自由问答需要在「我的 → 小知与自动整理」连接模型。","",null);
        if(rules&&!text.matches(".*(找|关注|搜|订阅|推荐|只看|想看|了解).*"))q="";
        PreferencesPlan draft=null;
        if(rules)try{draft=base.local(text);}catch(Exception ignored){}
        if(q.length()<2||q.length()>40||q.matches(".*[:/@?=].*")||q.startsWith("sk-"))q="";
        String words=q.isEmpty()?"":"我来查找「"+q+"」的来源，验证后由你选择。";
        if(draft!=null)words+="阅读偏好已拟好，确认后才生效。";
        if(words.isEmpty())words="想找什么主题？可以说「帮我找独立开发的博客」。";
        return new Reply(prefix+words,q,draft);
    }
    static Reply answer(String text,String history,PreferencesPlan draft,int provider,String workspace,String key)throws Exception{
        String role="你叫小知，是 Enough 的阅读助手。帮用户选来源、解释知识和减少信息负担。简洁自然回答，避免虚构来源、实时新闻或已完成操作。只返回 JSON，reply 是简短中文答复，query 是仅在本轮明确找源或延续找源时返回的核心主题（最多40字，非网址，否则空串），rules 仅在明确修改偏好时为完整对象，否则为 null。rules 字段 goal 目标，terms 关注词，blocked 屏蔽词（均字符串，关键词逗号分隔），minutes 1至15，count 1至10。保留未改字段。订阅和规则修改由用户点按确认。";
        JSONObject data=new JSONObject().put("recent",history).put("preferences",draft.json()).put("message",text);
        JSONObject result=Agent.content(Agent.call(Agent.prompt(role,data.toString()),provider,workspace,key));
        JSONObject plan=result.optJSONObject("rules");
        return new Reply(Agent.clip(result.getString("reply"),650),result.optString("query",""),plan==null?null:PreferencesPlan.decode(plan));
    }
}
