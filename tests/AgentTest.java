package io.github.charleshwang497.enough;
import java.util.*;
import org.json.*;
import static io.github.charleshwang497.enough.Digest.*;

public class AgentTest {
    static Item item(String title,String url){
        Item x=new Item();x.title=title;x.url=url;x.body="测试内容";return x;
    }
    static String reply(String ids)throws Exception{
        JSONObject event=new JSONObject().put("ids",new JSONArray(ids)).put("summary","新增离线阅读功能");
        String content=new JSONObject().put("events",new JSONArray().put(event)).toString();
        return new JSONObject().put("choices",new JSONArray().put(new JSONObject()
            .put("message",new JSONObject().put("content",content)))).toString();
    }
    public static void main(String[] args)throws Exception{
        assert Agent.names.length==Agent.models.length;
        assert Agent.endpoint(3,"").equals("https://api.minimax.cn/v1/chat/completions");
        assert Agent.endpoint(4,"").equals("https://api.minimax.io/v1/chat/completions");
        assert Agent.models[3].equals("MiniMax-M4")&&Agent.models[4].equals(Agent.models[3]);
        JSONObject response=new JSONObject(reply("[0]"));
        JSONObject message=response.getJSONArray("choices").getJSONObject(0).getJSONObject("message");
        message.put("reasoning_content","ignored").put("content","```json\n{\"ok\":true}\n```");
        assert Agent.content(response.toString()).getBoolean("ok");
        Item a=item("知足应用发布新版支持离线阅读功能","https://a.test");
        Item b=item("知足应用发布新版支持离线阅读功能！详情","https://b.test");
        Item c=item("Enough adds offline reading","https://c.test");
        assert !same(item("应用推出版本 1.2 新增离线阅读","a"),item("应用推出版本 1.3 新增离线阅读","b"));
        List<Item> groups=group(Arrays.asList(a,b,c));
        assert groups.size()==2;
        assert !Agent.request(groups,"测试").toString().contains("a.test");
        List<Item> result=Agent.decode(reply("[1,0]"),groups);
        assert result.size()==1&&result.get(0).related.size()==2;
        assert result.get(0).url.equals(c.url)&&result.get(0).summary.contains("离线");
        for(String ids:new String[]{"[]","[0]","[1,1]","[2,0]"}){
            try{Agent.decode(reply(ids),groups);throw new AssertionError();}
            catch(Exception expected){}
        }
        System.out.println("Agent OK");
    }
}
