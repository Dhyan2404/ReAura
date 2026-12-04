package com.dhyan.regain.v4;
import java.util.*;
public final class AppChoiceModelTest {
 static int checks;
 static void check(boolean value,String label){if(!value)throw new AssertionError(label);checks++;}
 public static void main(String[] args){
  List<AppChoiceModel.Entry> apps=Arrays.asList(new AppChoiceModel.Entry("app.game","Game"),new AppChoiceModel.Entry("mod.instagram.instagen","Instagen"),new AppChoiceModel.Entry("app.notes","École Notes"),new AppChoiceModel.Entry("app.game","Duplicate launcher"),new AppChoiceModel.Entry("app.empty",""));
  AppChoiceModel model=new AppChoiceModel(apps,Arrays.asList("app.game","uninstalled"));
  check(model.all.size()==4,"Duplicate launcher activities become one package");
  check(model.selection().equals(Collections.singleton("app.game")),"Only installed, eligible initial IDs survive");
  check(model.filter("  INSTAGEN  ").size()==1,"Search trims and ignores case");
  check(model.filter("instagram.instagen").size()==1,"Modified client found by package");
  check(model.filter("ecole").get(0).id.equals("app.notes"),"Diacritics can be omitted");
  check(model.filter("not present").isEmpty(),"Empty search results remain empty");
  model.toggle(model.filter("Instagen").get(0).id);
  check(model.checked("app.game")&&model.checked("mod.instagram.instagen"),"Filtering preserves selections outside result");
  model.filter("notes");check(model.selection().size()==2,"Searching does not mutate selection");
  model.toggle("mod.instagram.instagen");check(!model.checked("mod.instagram.instagen"),"Toggling a selected result removes only that ID");
  model.toggle("unknown");check(model.selection().size()==1,"Unknown IDs cannot be added");
  Set<String> copy=model.selection();copy.clear();check(model.checked("app.game"),"Callers cannot mutate stored selection");
  check(model.filter(null).size()==4,"Null query shows all eligible apps");
  check(model.filter("app.empty").get(0).label.equals("app.empty"),"Missing label falls back to package");
  List<AppChoiceModel.Entry> result=model.filter("");result.clear();check(model.filter("").size()==4,"Filtered result list is independent");
  System.out.println(checks+" app picker checks passed");
 }
}
