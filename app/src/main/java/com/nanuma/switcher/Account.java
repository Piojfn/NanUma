package com.nanuma.switcher;

import org.json.JSONException;
import org.json.JSONObject;

public class Account {
    public String id, name, email, password, note;
    public boolean favorite;

    public Account(String id, String name, String email, String password, String note, boolean favorite) {
        this.id=id; this.name=name; this.email=email; this.password=password; this.note=note; this.favorite=favorite;
    }
    public JSONObject toJson() throws JSONException {
        JSONObject o=new JSONObject(); o.put("id",id); o.put("name",name); o.put("email",email);
        o.put("password",password); o.put("note",note); o.put("favorite",favorite); return o;
    }
    public static Account fromJson(JSONObject o) throws JSONException {
        return new Account(o.optString("id"),o.optString("name"),o.optString("email"),o.optString("password"),o.optString("note"),o.optBoolean("favorite"));
    }
}
