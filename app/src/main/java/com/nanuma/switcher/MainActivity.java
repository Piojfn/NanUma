package com.nanuma.switcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class MainActivity extends Activity {
    // 若台服遊戲套件名稱有變更，可在此修改。
    public static final String GAME_PACKAGE="com.komoe.kmumamusumegp";
    private final List<Account> accounts=new ArrayList<>();
    private LinearLayout list;
    private EditText search;
    private String selectedId="";
    private TextView countLabel;

    @Override public void onCreate(Bundle b){ super.onCreate(b); load(); buildUi(); }
    private void load(){ try { accounts.clear(); accounts.addAll(SecureStore.load(this)); } catch(Exception e){ toast("讀取保險庫失敗："+e.getMessage()); } }
    private void persist(){ try { SecureStore.save(this,accounts); } catch(Exception e){ toast("保存失敗："+e.getMessage()); } }
    private int dp(float v){ return (int)(v*getResources().getDisplayMetrics().density+.5f); }
    private TextView text(String s,int size){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(0xFF242033); return t; }
    private void buildUi(){
        LinearLayout root=new LinearLayout(this); root.setOrientation(1); root.setPadding(dp(18),dp(18),dp(18),dp(12)); root.setBackgroundColor(0xFFF7F5FA);
        TextView title=text("🐎 NanUma",28); title.setTypeface(null,1); root.addView(title);
        TextView sub=text("台服賽馬娘・帳號管理器",14); sub.setTextColor(0xFF777181); root.addView(sub);
        countLabel=text("已保存 "+accounts.size()+" 個帳號",14); countLabel.setPadding(0,dp(12),0,dp(8)); root.addView(countLabel);
        search=new EditText(this); search.setSingleLine(true); search.setHint("搜尋名稱或電子郵件"); search.setCompoundDrawablePadding(dp(8)); root.addView(search,new LinearLayout.LayoutParams(-1,dp(52)));
        search.addTextChangedListener(new android.text.TextWatcher(){ public void beforeTextChanged(CharSequence s,int st,int c,int a){} public void onTextChanged(CharSequence s,int st,int before,int count){ render(); } public void afterTextChanged(android.text.Editable e){} });
        LinearLayout actions=new LinearLayout(this); actions.setOrientation(0);
        Button add=new Button(this); add.setText("＋ 新增帳號"); add.setOnClickListener(v->editAccount(null)); actions.addView(add,new LinearLayout.LayoutParams(0,dp(52),1));
        Button autofill=new Button(this); autofill.setText("啟用自動填入"); autofill.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE, Uri.parse("package:"+getPackageName())))); actions.addView(autofill,new LinearLayout.LayoutParams(0,dp(52),1)); root.addView(actions);
        ScrollView sc=new ScrollView(this); list=new LinearLayout(this); list.setOrientation(1); sc.addView(list); root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        TextView foot=text("提示：選擇帳號後可啟動遊戲；登入畫面若支援 Android 自動填入，可從系統填入選單選擇 NanUma。",12); foot.setTextColor(0xFF777181); foot.setPadding(0,dp(10),0,0); root.addView(foot);
        setContentView(root); render();
    }
    private void render(){
        if(list==null)return; list.removeAllViews(); String q=search==null?"":search.getText().toString().toLowerCase(Locale.ROOT); countLabel.setText("已保存 "+accounts.size()+" 個帳號");
        for(Account a:accounts){ if(!(a.name+" "+a.email).toLowerCase(Locale.ROOT).contains(q)) continue;
            LinearLayout card=new LinearLayout(this); card.setOrientation(1); card.setPadding(dp(14),dp(12),dp(10),dp(8)); card.setBackgroundColor(a.id.equals(selectedId)?0xFFE9E2F5:0xFFFFFFFF);
            LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout labels=new LinearLayout(this); labels.setOrientation(1); TextView name=text((a.favorite?"★ ":"")+a.name,17); name.setTypeface(null,1); labels.addView(name); TextView email=text(a.email,12); email.setTextColor(0xFF777181); labels.addView(email); row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
            Button choose=new Button(this); choose.setText(a.id.equals(selectedId)?"已選擇":"選擇"); choose.setOnClickListener(v->{selectedId=a.id; render(); launchGame();}); row.addView(choose); card.addView(row);
            LinearLayout tools=new LinearLayout(this); Button edit=new Button(this); edit.setText("編輯"); edit.setOnClickListener(v->editAccount(a)); tools.addView(edit); Button fav=new Button(this); fav.setText(a.favorite?"取消收藏":"收藏"); fav.setOnClickListener(v->{a.favorite=!a.favorite; persist(); render();}); tools.addView(fav); Button del=new Button(this); del.setText("刪除"); del.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("確定刪除「"+a.name+"」？").setNegativeButton("取消",null).setPositiveButton("刪除",(d,w)->{accounts.remove(a); if(selectedId.equals(a.id))selectedId=""; persist(); render();}).show()); tools.addView(del); card.addView(tools);
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=dp(9); list.addView(card,p);
        }
        if(list.getChildCount()==0){ TextView empty=text(q.isEmpty()?"尚無帳號，按「新增帳號」開始建立。":"找不到符合的帳號。",14); empty.setPadding(dp(8),dp(24),dp(8),dp(24)); list.addView(empty); }
    }
    private void editAccount(Account old){
        LinearLayout form=new LinearLayout(this); form.setOrientation(1); form.setPadding(dp(18),dp(8),dp(18),0);
        EditText name=field("帳號名稱",false), email=field("小萌帳號／電子郵件",false), pass=field("密碼",true), note=field("備註（選填）",false);
        if(old!=null){name.setText(old.name);email.setText(old.email);pass.setText(old.password);note.setText(old.note);}
        form.addView(name);form.addView(email);form.addView(pass);form.addView(note);
        new AlertDialog.Builder(this).setTitle(old==null?"新增帳號":"編輯帳號").setView(form).setNegativeButton("取消",null).setPositiveButton("保存",(d,w)->{
            String n=name.getText().toString().trim(), e=email.getText().toString().trim(), p=pass.getText().toString();
            if(n.isEmpty()||e.isEmpty()||p.isEmpty()){toast("名稱、帳號及密碼不可留空");return;}
            if(old==null) accounts.add(new Account(UUID.randomUUID().toString(),n,e,p,note.getText().toString(),false)); else {old.name=n;old.email=e;old.password=p;old.note=note.getText().toString();}
            persist();render();
        }).show();
    }
    private EditText field(String hint,boolean password){ EditText e=new EditText(this);e.setHint(hint);e.setSingleLine(true);if(password)e.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);else e.setInputType(InputType.TYPE_CLASS_TEXT);return e; }
    private void launchGame(){ Intent i=getPackageManager().getLaunchIntentForPackage(GAME_PACKAGE); if(i==null){toast("找不到台服賽馬娘。請確認已安裝遊戲及套件名稱。");return;} try{startActivity(i);}catch(Exception e){toast("無法啟動遊戲："+e.getMessage());} }
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
