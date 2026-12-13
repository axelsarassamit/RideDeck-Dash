package com.axelsarassamit.ridedeck.dash;

import android.content.Context;
import android.os.Bundle;
import android.os.Parcel;
import android.util.AtomicFile;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** App-private UTF-8 JSON edit recipes, never copies or modifies source media. */
final class StudioDrafts {
    private static final int SCHEMA = 2;
    private static final int MAX_BYTES = 1024 * 1024;
    static File folder(Context c){File f=new File(c.getFilesDir(),"studio-drafts");f.mkdirs();return f;}
    static File file(Context c,String id)throws IOException{if(id==null||!id.matches("[a-zA-Z0-9-]{1,80}"))throw new IOException("Invalid draft");return new File(folder(c),id+".draft");}
    static void save(Context c,String id,Bundle project,Bundle recipe)throws IOException {
        JSONObject root=new JSONObject();
        try { root.put("schema",SCHEMA);root.put("project",toJson(project));root.put("recipe",toJson(recipe)); }
        catch(JSONException error){throw new IOException("Draft contains unsupported data",error);}
        byte[] bytes=root.toString().getBytes(StandardCharsets.UTF_8);if(bytes.length>MAX_BYTES)throw new IOException("Draft too large");
        AtomicFile atomic=new AtomicFile(file(c,id));FileOutputStream out=null;
        try{out=atomic.startWrite();out.write(bytes);atomic.finishWrite(out);}
        catch(IOException error){if(out!=null)atomic.failWrite(out);throw error;}
    }
    static Bundle read(Context c,String id)throws IOException {
        AtomicFile atomic=new AtomicFile(file(c,id));byte[] bytes;
        try(InputStream in=atomic.openRead();ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] buffer=new byte[8192];int n;while((n=in.read(buffer))!=-1){if(out.size()+n>MAX_BYTES)throw new IOException("Draft too large");out.write(buffer,0,n);}bytes=out.toByteArray();
        }
        int first=0;while(first<bytes.length&&Character.isWhitespace(bytes[first]))first++;
        if(first<bytes.length&&bytes[first]=='{'){
            try{JSONObject root=new JSONObject(new String(bytes,StandardCharsets.UTF_8));if(root.getInt("schema")!=SCHEMA)throw new IOException("Unsupported draft");Bundle result=new Bundle();result.putInt("schema",SCHEMA);result.putBundle("project",fromJson(root.getJSONObject("project")));result.putBundle("recipe",fromJson(root.getJSONObject("recipe")));return result;}
            catch(JSONException error){throw new IOException("Unreadable draft JSON",error);}
        }
        return readLegacyParcel(bytes);
    }
    private static Bundle readLegacyParcel(byte[] bytes)throws IOException {
        Parcel p=Parcel.obtain();try{p.unmarshall(bytes,0,bytes.length);p.setDataPosition(0);Bundle b=p.readBundle(StudioDrafts.class.getClassLoader());if(b==null||b.getInt("schema")!=1)throw new IOException("Unsupported legacy draft");b.putInt("schema",SCHEMA);return b;}catch(RuntimeException e){throw new IOException("Unreadable legacy draft",e);}finally{p.recycle();}
    }
    private static JSONObject toJson(Bundle bundle)throws JSONException,IOException {
        JSONObject json=new JSONObject();if(bundle==null)return json;
        for(String key:bundle.keySet()){
            Object value=bundle.get(key);
            if(value instanceof String||value instanceof Boolean||value instanceof Integer||value instanceof Long)json.put(key,value);
            else if(value instanceof ArrayList){JSONArray array=new JSONArray();for(Object item:(ArrayList<?>)value){if(!(item instanceof String))throw new IOException("Unsupported list in draft");array.put(item);}json.put(key,array);}
            else if(value instanceof long[]){JSONArray array=new JSONArray();for(long item:(long[])value)array.put(item);json.put(key,array);}
            else if(value instanceof int[]){JSONArray array=new JSONArray();for(int item:(int[])value)array.put(item);json.put(key,array);}
            else throw new IOException("Unsupported value in draft: "+key);
        }
        return json;
    }
    private static Bundle fromJson(JSONObject json)throws JSONException,IOException {
        Bundle bundle=new Bundle();Iterator<String> keys=json.keys();
        while(keys.hasNext()){
            String key=keys.next();Object value=json.get(key);
            if(value==JSONObject.NULL)continue;
            if(value instanceof String)bundle.putString(key,(String)value);
            else if(value instanceof Boolean)bundle.putBoolean(key,(Boolean)value);
            else if(value instanceof Number){long n=((Number)value).longValue();if(n<Integer.MIN_VALUE||n>Integer.MAX_VALUE)throw new IOException("Draft integer out of range");bundle.putInt(key,(int)n);}
            else if(value instanceof JSONArray){JSONArray array=(JSONArray)value;
                if("paths".equals(key)){ArrayList<String> values=new ArrayList<>();for(int i=0;i<array.length();i++)values.add(array.getString(i));bundle.putStringArrayList(key,values);}
                else {long[] values=new long[array.length()];for(int i=0;i<array.length();i++)values[i]=array.getLong(i);bundle.putLongArray(key,values);}
            } else throw new IOException("Unsupported JSON value in draft: "+key);
        }
        return bundle;
    }
    static List<File> list(Context c){File[] files=folder(c).listFiles((d,n)->n.endsWith(".draft"));List<File> result=new ArrayList<>(files==null?Collections.emptyList():Arrays.asList(files));result.sort((a,b)->Long.compare(b.lastModified(),a.lastModified()));return result;}
    static void delete(Context c,String id)throws IOException {
        File f=file(c,id);new AtomicFile(f).delete();
        if(f.exists()||new File(f.getPath()+".bak").exists()||new File(f.getPath()+".new").exists())throw new IOException("Could not remove draft");
    }
}
