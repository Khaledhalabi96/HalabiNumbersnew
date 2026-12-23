
package com.halabi.numbers
import android.content.Context;import android.os.Bundle
import androidx.activity.ComponentActivity;import androidx.activity.compose.setContent
import androidx.compose.foundation.background;import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn;import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*;import androidx.compose.runtime.*
import androidx.compose.ui.Modifier;import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext;import androidx.compose.ui.unit.dp
import org.json.JSONArray;import org.json.JSONObject
data class Contact(val name:String,val phone:String)
class MainActivity:ComponentActivity(){override fun onCreate(b:Bundle?){super.onCreate(b);setContent{App()}}}
fun load(c:Context):MutableList<Contact>{val a=JSONArray(c.getSharedPreferences("data",0).getString("contacts","[]"));return MutableList(a.length()){val o=a.getJSONObject(it);Contact(o.getString("name"),o.getString("phone"))}}
fun save(c:Context,l:List<Contact>){val a=JSONArray();l.forEach{a.put(JSONObject().put("name",it.name).put("phone",it.phone))};c.getSharedPreferences("data",0).edit().putString("contacts",a.toString()).apply()}
@Composable fun App(){val ctx=LocalContext.current;var contacts by remember{mutableStateOf(load(ctx))};var input by remember{mutableStateOf("")};var msg by remember{mutableStateOf("")}
MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFF1DB954),background=Color.Black,surface=Color(0xFF161616))){
Column(Modifier.fillMaxSize().background(Color.Black).padding(16.dp)){
Text("حفظ الارقام دفعة واحدة",color=Color(0xFF25D366),style=MaterialTheme.typography.headlineSmall)
Text("المحفوظ: ${contacts.size} رقم",color=Color.White);Spacer(Modifier.height(12.dp))
OutlinedTextField(input,{input=it},Modifier.fillMaxWidth().height(160.dp),label={Text("الصق الأرقام هون")});Spacer(Modifier.height(8.dp))
Button(onClick={val found=Regex("""\+?\d[\d\s\-]{6,}\d""").findAll(input).map{it.value.replace(Regex("[\\s\\-]"),"")};val ex=contacts.map{it.phone.filter{ch->ch.isDigit()}}.toMutableSet();val list=contacts.toMutableList();var added=0;for(p in found){val k=p.filter{it.isDigit()};if(k.length in 7..15&&ex.add(k)){list.add(Contact("عميل ${list.size+1}",p));added++}};contacts=list;save(ctx,list);input="";msg="انضاف $added رقم"},Modifier.fillMaxWidth()){Text("استخراج وحفظ دفعة واحدة")}
OutlinedButton(onClick={val seen=mutableSetOf<String>();val clean=contacts.filter{seen.add(it.phone.filter{ch->ch.isDigit()})};val fixed=clean.mapIndexed{i,c->Contact("عميل ${i+1}",c.phone)};contacts=fixed.toMutableList();save(ctx,fixed);msg="تصلح الترقيم"},Modifier.fillMaxWidth()){Text("إصلاح الترقيم وشيل المكرر")}
if(msg.isNotEmpty())Text(msg,color=Color(0xFF1DB954))
LazyColumn{items(contacts.reversed()){Text("${it.name}  ${it.phone}",color=Color.White,modifier=Modifier.padding(vertical=4.dp))}}
}}}
