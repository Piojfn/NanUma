package com.nanuma.switcher;

import android.app.assist.AssistStructure;
import android.os.CancellationSignal;
import android.service.autofill.*;
import android.view.autofill.AutofillId;
import android.view.autofill.AutofillValue;
import android.widget.RemoteViews;
import java.util.ArrayList;
import java.util.List;

/** Offers saved credentials through Android's official Autofill framework. Apps/games must expose compatible fields. */
public class NanUmaAutofillService extends AutofillService {
    @Override public void onFillRequest(FillRequest request, CancellationSignal cancellationSignal, FillCallback callback) {
        try {
            AssistStructure structure=request.getFillContexts().get(request.getFillContexts().size()-1).getStructure();
            List<AutofillId> userIds=new ArrayList<>(), passIds=new ArrayList<>();
            findFields(structure.getWindowNodeAt(0).getRootViewNode(),userIds,passIds);
            if(userIds.isEmpty() && passIds.isEmpty()){callback.onSuccess(null);return;}
            List<Account> accounts=SecureStore.load(this); FillResponse.Builder response=new FillResponse.Builder(); int count=0;
            for(Account a:accounts){
                RemoteViews presentation=new RemoteViews(getPackageName(),R.layout.autofill_item); presentation.setTextViewText(R.id.autofill_title,"🐎 "+a.name+" · "+a.email);
                Dataset.Builder dataset=new Dataset.Builder(presentation);
                for(AutofillId id:userIds) dataset.setValue(id,AutofillValue.forText(a.email),presentation);
                for(AutofillId id:passIds) dataset.setValue(id,AutofillValue.forText(a.password),presentation);
                response.addDataset(dataset.build()); count++;
            }
            callback.onSuccess(count==0?null:response.build());
        } catch(Exception e){ callback.onFailure("NanUma 無法讀取帳號保險庫"); }
    }
    private void findFields(AssistStructure.ViewNode node,List<AutofillId> users,List<AutofillId> passwords){
        String[] hints=node.getAutofillHints();
        if(node.getAutofillId()!=null && hints!=null){
            for(String h:hints){String x=h.toLowerCase(); if(x.contains("password")) {if(!passwords.contains(node.getAutofillId()))passwords.add(node.getAutofillId());}
                else if(x.contains("username")||x.contains("email")){if(!users.contains(node.getAutofillId()))users.add(node.getAutofillId());}}
        }
        for(int i=0;i<node.getChildCount();i++)findFields(node.getChildAt(i),users,passwords);
    }
    @Override public void onSaveRequest(SaveRequest request, SaveCallback callback){ callback.onSuccess(); }
}
