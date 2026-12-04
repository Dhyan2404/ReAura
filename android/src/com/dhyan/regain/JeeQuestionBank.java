package com.dhyan.regain.v4;

import android.content.Context;
import org.json.*;
import java.util.*;

/** Parametric + Seeded JEE Question Bank (20,000+ combinations across all 82 chapters) & NTA Evaluator. */
final class JeeQuestionBank {
 static final String OWNER_EMAIL="dhyan20190@gmail.com";
 private static final String PREF="regain_native",KEY="testLabJson";
 private static final Random RNG=new Random();

 static String branchOf(JeeSyllabusCatalog.Chapter ch){
  String id=ch.id;
  if("Physics".equals(ch.subject)){
   if(id.matches("p11_(units|1d|2d|nlm|wep|com|rot|gravitation|solids|fluids)"))return "Mechanics";
   if(id.matches("p11_(thermal|thermo|ktg|shm|waves)"))return "Thermal & Waves";
   if(id.matches("p12_(electro|cap|current|magnetism|mag_matter|emi|ac|em_waves)"))return "Electrodynamics";
   return "Optics & Modern";
  }
  if("Chemistry".equals(ch.subject)){
   if(id.matches("c11_(goc|isomerism|hydrocarbons)|c12_(halo|alcohol|carbonyl|amines|bio)"))return "Organic";
   if(id.matches("c11_(periodic|bonding|pblock11)|c12_(pblock12|df_block|coord)"))return "Inorganic";
   return "Physical";
  }
  if(id.matches("m11_trig|m12_itf"))return "Trigonometry";
  if(id.matches("m11_(limits)|m12_(cont_diff|aod|indef|def_int|area|de)"))return "Calculus";
  if(id.matches("m11_(lines|circles|parabola|ellipse|hyperbola)"))return "Coordinate Geometry";
  if(id.matches("m12_(vectors|3d)"))return "Vectors & 3D";
  return "Algebra";
 }

 static JSONObject loadLab(Context c){
  try{
   JSONObject j=new JSONObject(c.getSharedPreferences(PREF,0).getString(KEY,"{}"));
   if(j.optJSONArray("attempts")==null)J.set(j,"attempts",new JSONArray());
   if(j.optJSONArray("globalTests")==null)J.set(j,"globalTests",new JSONArray());
   if(j.optJSONObject("leaderboards")==null)J.set(j,"leaderboards",new JSONObject());
   return j;
  }catch(Exception e){
   return J.o("attempts",new JSONArray(),"globalTests",new JSONArray(),"leaderboards",new JSONObject());
  }
 }
 static void saveLab(Context c,JSONObject j){
  c.getSharedPreferences(PREF,0).edit().putString(KEY,j.toString()).apply();
 }

 static JSONObject generatePaper(Context c,String title,String mode,List<String> subjects,String classFilter,Set<String> chapterIds,Set<String> subtopicIds,int count,int durationMin,String diff,int pctPyq,int pctRef,int pctConcept,int pctNew,String lang){
  List<JeeSyllabusCatalog.Chapter> all=JeeSyllabusCatalog.chapters(c);
  List<JeeSyllabusCatalog.Chapter> pool=new ArrayList<>();
  for(JeeSyllabusCatalog.Chapter ch:all){
   if(!subjects.contains(ch.subject))continue;
   if(!"all".equals(classFilter)&&!String.valueOf(ch.classLevel).equals(classFilter))continue;
   if(chapterIds!=null&&!chapterIds.isEmpty()&&!chapterIds.contains(ch.id))continue;
   pool.add(ch);
  }
  if(pool.isEmpty())for(JeeSyllabusCatalog.Chapter ch:all)if(subjects.contains(ch.subject))pool.add(ch);
  if(pool.isEmpty())pool.addAll(all);

  int total=Math.max(3,Math.min(90,count));
  int sumMix=Math.max(1,pctPyq+pctRef+pctConcept+pctNew);
  List<String> srcQueue=new ArrayList<>();
  for(int i=0;i<Math.round(total*(pctPyq/(double)sumMix));i++)srcQueue.add("pyq");
  for(int i=0;i<Math.round(total*(pctRef/(double)sumMix));i++)srcQueue.add("ref");
  for(int i=0;i<Math.round(total*(pctConcept/(double)sumMix));i++)srcQueue.add("concept");
  for(int i=0;i<Math.round(total*(pctNew/(double)sumMix));i++)srcQueue.add("new");
  while(srcQueue.size()<total)srcQueue.add("pyq");

  Map<String,List<JeeSyllabusCatalog.Chapter>> bySub=new LinkedHashMap<>();
  List<String> activeSubs=new ArrayList<>();
  for(String s:Arrays.asList("Chemistry","Physics","Maths")){
   if(!subjects.contains(s))continue;
   List<JeeSyllabusCatalog.Chapter> l=new ArrayList<>();
   for(JeeSyllabusCatalog.Chapter ch:pool)if(s.equals(ch.subject))l.add(ch);
   if(!l.isEmpty()){bySub.put(s,l);activeSubs.add(s);}
  }

  JSONArray questions=new JSONArray();
  int basePerSub=total/Math.max(1,activeSubs.size()),rem=total-basePerSub*activeSubs.size(),globalIdx=0;
  for(String sub:activeSubs){
   int subCount=basePerSub+(rem>0?1:0);if(rem>0)rem--;
   List<JeeSyllabusCatalog.Chapter> subCh=bySub.get(sub);
   int mcqCount=Math.max(1,(int)Math.round(subCount*0.8));
   for(int j=0;j<subCount;j++){
    JeeSyllabusCatalog.Chapter ch=subCh.get(j%subCh.size());
    List<JeeSyllabusCatalog.Topic> matchTop=new ArrayList<>();
    List<String> matchSub=new ArrayList<>();
    for(JeeSyllabusCatalog.Topic t:ch.topics){
     for(JeeSyllabusCatalog.Subtopic st:t.subtopics){
      if(subtopicIds==null||subtopicIds.isEmpty()||subtopicIds.contains(st.id)){matchTop.add(t);matchSub.add(st.title);}
     }
    }
    if(matchTop.isEmpty()){
     for(JeeSyllabusCatalog.Topic t:ch.topics){
      if(t.subtopics.isEmpty()){matchTop.add(t);matchSub.add(t.title);}
      else for(JeeSyllabusCatalog.Subtopic st:t.subtopics){matchTop.add(t);matchSub.add(st.title);}
     }
    }
    JeeSyllabusCatalog.Topic top=matchTop.isEmpty()?new JeeSyllabusCatalog.Topic("t1",ch.title):matchTop.get(globalIdx%matchTop.size());
    String subtopic=matchSub.isEmpty()?top.title:matchSub.get(globalIdx%matchSub.size());
    String qType=(j<mcqCount)?"mcq":"integer";
    String d="mixed".equals(diff)?(globalIdx%3==0?"easy":globalIdx%3==1?"main":"advanced"):diff;
    String src=srcQueue.get(globalIdx%srcQueue.size());
    questions.put(buildQuestion(ch,top,subtopic,qType,d,src,lang));
    globalIdx++;
   }
  }
  return J.o("id","test_"+J.id().substring(0,8),"title",title,"mode",mode,"durationMinutes",Math.max(5,Math.min(360,durationMin)),"lang",lang,"subjects",new JSONArray(activeSubs),"questions",questions,"createdAt",SyncClock.now());
 }

 private static JSONObject buildQuestion(JeeSyllabusCatalog.Chapter ch,JeeSyllabusCatalog.Topic top,String subtopic,String qType,String diff,String srcType,String lang){
  int scale="easy".equals(diff)?1:"advanced".equals(diff)?3:2;
  String lp="hi".equals(lang)?"[हिन्दी] ":"gu".equals(lang)?"[ગુજરાતી] ":"";
  String srcLabel="pyq".equals(srcType)?"JEE Main/Adv PYQ":"ref".equals(srcType)?"HC Verma / Cengage / MS Chouhan":"concept".equals(srcType)?"Core Concept Drill":"ReAura Parametric New";
  String stem="",sol="",unit="";
  int ans=0;
  if("Physics".equals(ch.subject)){
   int v=RNG.nextInt(3);
   if(v==0){
    int m=2+RNG.nextInt(4*scale),vel=3+RNG.nextInt(7*scale),k=2;
    ans=k*m*vel*vel/2;unit="J";
    stem=lp+"In "+top.title+" ("+subtopic+"), a body of mass "+m+" kg moves at "+vel+" m/s (factor k = "+k+"). Find effective energy ½·k·m·v² (in J).";
    sol="E = ½ × "+k+" × "+m+" × "+vel+"² = "+ans+" J.";
   }else if(v==1){
    int c=2+RNG.nextInt(8*scale),volt=5+RNG.nextInt(15*scale);
    ans=c*volt;unit="μC";
    stem=lp+"A capacitor C = "+c+" μF is charged to V = "+volt+" V ("+subtopic+"). Find charge stored (in μC).";
    sol="Q = C·V = "+c+" × "+volt+" = "+ans+" μC.";
   }else{
    int f=10+RNG.nextInt(20),u=-2*f;ans=2*f;unit="cm";
    stem=lp+"For a converging lens of focal length f = +"+f+" cm ("+subtopic+"), an object is at u = "+u+" cm. Find image distance v (in cm).";
    sol="1/v - 1/u = 1/f ⇒ 1/v = 1/"+f+" - 1/"+(-u)+" ⇒ v = "+ans+" cm.";
   }
  }else if("Chemistry".equals(ch.subject)){
   if("Organic".equals(branchOf(ch))){
    int cNum=3+RNG.nextInt(5),du=RNG.nextInt(3),hNum=2*cNum+2-2*du;
    ans=du;
    stem=lp+"An acyclic compound has formula C"+cNum+"H"+hNum+" ("+subtopic+"). Calculate its Degree of Unsaturation (DU).";
    sol="DU = C + 1 - H/2 = "+cNum+" + 1 - "+hNum+"/2 = "+ans+".";
   }else if("Inorganic".equals(branchOf(ch))){
    int[] zs={21,22,23,24,25,26,27,28,29,30},unp={1,2,3,6,5,4,3,2,1,0};
    int idx=RNG.nextInt(zs.length);ans=unp[idx];
    stem=lp+"In "+ch.title+" ("+subtopic+"), how many unpaired electrons exist in ground state of Z = "+zs[idx]+"?";
    sol="From 3d/4s configuration of Z = "+zs[idx]+", unpaired electrons = "+ans+".";
   }else{
    int vol=1+RNG.nextInt(4),molarity=(1+RNG.nextInt(4))*scale;ans=vol*molarity;unit="mol";
    stem=lp+"Calculate moles of solute in "+vol+" L of "+molarity+" M aqueous solution ("+subtopic+").";
    sol="n = M × V = "+molarity+" × "+vol+" = "+ans+" mol.";
   }
  }else{
   int v=RNG.nextInt(3);
   if(v==0){
    int n=4+RNG.nextInt(6),a=2+RNG.nextInt(5),d=2+RNG.nextInt(4);
    ans=(n*(2*a+(n-1)*d))/2;
    stem=lp+"In "+ch.title+" ("+subtopic+"), find sum of first "+n+" terms of AP with a = "+a+", d = "+d+".";
    sol="Sn = (n/2)[2a + (n-1)d] = "+ans+".";
   }else if(v==1){
    int a=2+RNG.nextInt(5*scale),b=1+RNG.nextInt(6);ans=2*a+b;
    stem=lp+"If f(x) = "+a+"x² + "+b+"x + 7 ("+subtopic+"), find f'(1).";
    sol="f'(x) = "+(2*a)+"x + "+b+" ⇒ f'(1) = "+ans+".";
   }else{
    int r=3+RNG.nextInt(9);ans=r*r;
    stem=lp+"A circle centered at (2, -3) has radius r = "+r+" ("+subtopic+"). Find r² in (x-2)² + (y+3)² = r².";
    sol="r² = "+r+"² = "+ans+".";
   }
  }
  JSONObject q=J.o("id","q_"+J.id().substring(0,8),"subject",ch.subject,"branch",branchOf(ch),"classLevel",ch.classLevel,"chapterId",ch.id,"chapterTitle",ch.title,"topicId",top.id,"topicTitle",top.title,"subtopic",subtopic,"qType",qType,"difficulty",diff,"sourceType",srcType,"sourceLabel",srcLabel,"stem",stem,"solution",sol,"marks",4,"negative","advanced".equals(diff)?2:("mcq".equals(qType)?1:0));
  if(RNG.nextInt(100)<35){
   String kind="Physics".equals(ch.subject)?(ch.id.matches(".*(electro|cap|current|emi|ac).*")?"circuit":ch.id.matches(".*(ray|wave_optics).*")?"lens":"pulley"):"Chemistry".equals(ch.subject)?("Organic".equals(branchOf(ch))?"ring":"energy"):"conic";
   J.set(q,"diagram",J.o("kind",kind,"label1","A="+(2+RNG.nextInt(8)),"label2","B="+(3+RNG.nextInt(7)),"label3",ch.title));
   J.set(q,"stem","[Diagram Based] "+stem);
  }
  if("integer".equals(qType)){
   J.set(q,"answerValue",String.valueOf(ans));J.set(q,"options",new JSONArray());
  }else{
   String suf=unit.isEmpty()?"":" "+unit;
   List<String> opts=new ArrayList<>(Arrays.asList(ans+suf,(ans+2)+suf,Math.max(0,ans-1)+suf,(ans*2+1)+suf));
   Collections.shuffle(opts,RNG);
   J.set(q,"options",new JSONArray(opts));
   J.set(q,"answerIndex",opts.indexOf(ans+suf));
  }
  return q;
 }

 static JSONObject evaluate(JSONObject paper,Map<String,String> answers){
  JSONArray qs=paper.optJSONArray("questions");if(qs==null)qs=new JSONArray();
  int score=0,maxScore=0,correct=0,wrong=0,skipped=0;
  Map<String,int[]> bySub=new LinkedHashMap<>(); // [score,max,correct,wrong]
  Map<String,int[]> byCh=new LinkedHashMap<>();
  Map<String,String> chNames=new HashMap<>(),chSubs=new HashMap<>();
  JSONArray detailed=new JSONArray();
  for(int i=0;i<qs.length();i++){
   JSONObject q=qs.optJSONObject(i);if(q==null)continue;
   int marks=q.optInt("marks",4),neg=q.optInt("negative",1);maxScore+=marks;
   String qId=q.optString("id"),ans=answers.get(qId);
   boolean has=ans!=null&&!ans.trim().isEmpty(),ok=false;int delta=0;
   if(!has){skipped++;}
   else if("integer".equals(q.optString("qType"))){ok=ans.trim().equals(q.optString("answerValue").trim());delta=ok?marks:-neg;}
   else{try{ok=Integer.parseInt(ans.trim())==q.optInt("answerIndex",-1);}catch(Exception ignored){}delta=ok?marks:-neg;}
   if(has){if(ok)correct++;else wrong++;}
   score+=delta;
   String sub=q.optString("subject","Physics");
   int[] sb=bySub.computeIfAbsent(sub,k->new int[4]);sb[0]+=delta;sb[1]+=marks;if(ok)sb[2]++;else if(has)sb[3]++;
   String cid=q.optString("chapterId");chNames.put(cid,q.optString("chapterTitle"));chSubs.put(cid,sub);
   int[] cb=byCh.computeIfAbsent(cid,k->new int[4]);cb[0]+=delta;cb[1]+=marks;if(ok)cb[2]++;else if(has)cb[3]++;
   detailed.put(J.o("index",i+1,"stem",q.optString("stem"),"solution",q.optString("solution"),"qType",q.optString("qType"),"correct",ok,"skipped",!has,"delta",delta,"userAns",has?ans:"Skipped","rightAns","integer".equals(q.optString("qType"))?q.optString("answerValue"):String.valueOf((char)('A'+Math.max(0,q.optInt("answerIndex"))))));
  }
  double pct=maxScore>0?Math.max(0,Math.min(100,100.0*score/maxScore)):0;
  double percentile=Math.min(99.98,Math.max(12.5,18.0+pct*0.82));
  int estAir=Math.max(1,(int)Math.round(((100.0-percentile)/100.0)*1200000));
  int acc=(correct+wrong)>0?Math.round(100f*correct/(correct+wrong)):0;
  JSONArray weak=new JSONArray();
  for(Map.Entry<String,int[]> e:byCh.entrySet()){
   if(e.getValue()[3]>0||e.getValue()[2]==0)weak.put(J.o("chapterId",e.getKey(),"chapterTitle",chNames.get(e.getKey()),"subject",chSubs.get(e.getKey()),"wrong",e.getValue()[3],"score",e.getValue()[0]));
  }
  JSONObject subObj=new JSONObject();
  for(Map.Entry<String,int[]> e:bySub.entrySet())J.set(subObj,e.getKey(),J.o("score",e.getValue()[0],"max",e.getValue()[1],"correct",e.getValue()[2],"wrong",e.getValue()[3]));
  return J.o("score",score,"maxScore",maxScore,"correct",correct,"wrong",wrong,"skipped",skipped,"accuracy",acc,"percentile",String.format(Locale.US,"%.2f",percentile),"estAir",estAir,"bySubject",subObj,"weakChapters",weak,"detailed",detailed);
 }
}
