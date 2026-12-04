package com.dhyan.regain.v4;

import java.text.Normalizer;
import java.util.*;

/** Package identity, not a filtered row index, owns the selection. */
final class AppChoiceModel {
 static final class Entry {
  final String id,label,search;
  Entry(String id,String label){this.id=id;this.label=label==null||label.trim().isEmpty()?id:label;this.search=searchable(this.label)+"\n"+searchable(id);}
 }
 final List<Entry> all;
 private final Set<String> selected=new LinkedHashSet<>();
 AppChoiceModel(Collection<Entry> apps,Collection<String> initial){
  Map<String,Entry> unique=new LinkedHashMap<>();
  for(Entry e:apps)if(e!=null&&e.id!=null&&!e.id.isEmpty())unique.putIfAbsent(e.id,e);
  all=new ArrayList<>(unique.values());
  all.sort(Comparator.comparing((Entry e)->e.label,String.CASE_INSENSITIVE_ORDER).thenComparing(e->e.id));
  for(String id:initial)if(unique.containsKey(id))selected.add(id);
 }
 static String searchable(String value){return Normalizer.normalize(value==null?"":value,Normalizer.Form.NFKD).replaceAll("\\p{M}+","").toLowerCase(Locale.ROOT).trim();}
 List<Entry> filter(String query){
  String q=searchable(query);if(q.isEmpty())return new ArrayList<>(all);
  List<Entry> found=new ArrayList<>();
  for(Entry e:all)if(e.search.contains(q))found.add(e);
  return found;
 }
 boolean checked(String id){return selected.contains(id);}
 void toggle(String id){for(Entry e:all)if(e.id.equals(id)){if(!selected.remove(id))selected.add(id);return;}}
 Set<String> selection(){return new LinkedHashSet<>(selected);}
}
