#!/usr/bin/env python3
"""Run native JVM checks after build-android.py; Android UI/hardware are not simulated."""
import argparse,pathlib,subprocess,os
p=argparse.ArgumentParser();p.add_argument('--platform',required=True);p.add_argument('--json-jar',required=True);p.add_argument('--http',action='store_true');a=p.parse_args()
r=pathlib.Path(__file__).resolve().parents[1];sdk=pathlib.Path(a.platform).resolve()/'android.jar';json=pathlib.Path(a.json_jar).resolve();classes=r/'build/android/classes';src=r/'android/src/com/dhyan/regain';fixture=r/'tests/native-fixtures'
def run(*args):subprocess.run([str(x) for x in args],check=True,cwd=r)
def compile(dest,files):
 dest.mkdir(parents=True,exist_ok=True);run('java','-m','jdk.compiler/com.sun.tools.javac.Main','-cp',os.pathsep.join(map(str,[json,sdk,classes])),'-d',dest,*files)
def test(dest,name):run('java','-cp',os.pathsep.join(map(str,[json,dest,classes,sdk])),'com.dhyan.regain.v4.'+name)
d=r/'build/native-tests';compile(d,[r/'tests/NativeCoreTest.java']);test(d,'NativeCoreTest')
d=r/'build/native-engine';compile(d,[fixture/'com/dhyan/regain/NativeStore.java',fixture/'com/dhyan/regain/FocusToolsService.java',src/'NativeEngine.java',r/'tests/NativeEngineTest.java']);test(d,'NativeEngineTest')
if a.http:
 d=r/'build/native-http';d.mkdir(parents=True,exist_ok=True)
 # Test subclass rewrites endpoints to localhost; production methods are otherwise unchanged.
 (d/'NativeCloud.java').write_text((src/'NativeCloud.java').read_text().replace('final class NativeCloud','class NativeCloud'))
 compile(d,[fixture/'com/dhyan/regain/NativeStore.java',fixture/'android/os/Build.java',src/'J.java',src/'SyncClock.java',src/'FirestoreLive.java',src/'TimerMath.java',d/'NativeCloud.java',r/'tests/NativeCloudTest.java',r/'tests/NativeLiveTest.java',r/'tests/NativeCompatibleTest.java']);test(d,'NativeCloudTest');test(d,'NativeLiveTest')

d=r/'build/access-budget-tests';compile(d,[src/'AccessBudget.java',r/'tests/AccessBudgetTest.java']);test(d,'AccessBudgetTest')

d=r/'build/monitor-privacy';compile(d,[r/'tests/privacy-fixtures/android/content/Context.java',src/'ActivityMonitor.java',r/'tests/MonitorPrivacyTest.java']);test(d,'MonitorPrivacyTest')
