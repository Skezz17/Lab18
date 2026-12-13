package com.example.viewmodel;
import java.util.*;
public class ImportReport {
 public int added=0,rejected=0; public final List<String> reasons=new ArrayList<>();
 public void reject(String reason){rejected++;reasons.add(reason);}
 public String toString(){StringBuilder b=new StringBuilder("Добавлено: "+added+"\nОтклонено: "+rejected);for(String s:reasons)b.append("\n• ").append(s);return b.toString();}
}