#!/usr/bin/env python3
"""Compile native WPF + Win32 tracking and package official self-contained .NET packs.

This explicit compiler route also works in restricted Linux build hosts where
MSBuild cannot read process metadata. On Windows, Regain.csproj is the normal route.
"""
import argparse,json,pathlib,subprocess,shutil
p=argparse.ArgumentParser();p.add_argument('--tools',required=True);p.add_argument('--output',required=True);p.add_argument('--runtime-base',help='Reuse a previously built Dhyan x64 package with the same .NET 8.0.32 runtime');a=p.parse_args()
r=pathlib.Path(__file__).resolve().parent;t=pathlib.Path(a.tools).resolve();out=pathlib.Path(a.output).resolve();out.mkdir(parents=True,exist_ok=True)
dotnet=t/'dotnet/dotnet';sdk=t/'dotnet/sdk/8.0.426';csc=sdk/'Roslyn/bincore/csc.dll';packs=t/'net8windows';build=r/'build/windows-full';build.mkdir(parents=True,exist_ok=True)
core=next((t/'dotnet/packs/Microsoft.NETCore.App.Ref').iterdir())/'ref/net8.0';desktop=packs/'Microsoft.WindowsDesktop.App.Ref/ref/net8.0'
refs={f.name:f for f in core.glob('*.dll')};refs.update({f.name:f for f in desktop.glob('*.dll')})
base=pathlib.Path(a.runtime_base).resolve() if a.runtime_base else None
if base:
 runtime=json.loads((base/'Dhyan.runtimeconfig.json').read_text())['runtimeOptions']
 assert runtime['tfm']=='net8.0' and {x['name']:x['version'] for x in runtime['includedFrameworks']}=={'Microsoft.NETCore.App':'8.0.32','Microsoft.WindowsDesktop.App':'8.0.32'}
 assert b'Dhyan.dll' in (base/'Dhyan.exe').read_bytes()
z=base/'zxing.dll' if base else t/'zxing/lib/netstandard2.0/zxing.dll'
args=['/nologo','/target:winexe','/platform:x64','/langversion:latest','/optimize+','/deterministic+','/nostdlib+','/out:'+str(out/'Dhyan.dll'),'/win32manifest:'+str(r/'windows-compact/app.manifest'),'/win32icon:'+str(r/'windows-compact/app.ico')]
args+=['/reference:'+str(f) for f in refs.values()]+['/reference:'+str(z),'/resource:'+str(z)+',Regain.zxing.dll']
for f,name in [(r/'shared/firebase-defaults.json','Regain.firebase-defaults.json'),(r/'windows-compact/ZXing-LICENSE.txt','Regain.ZXing-LICENSE.txt'),(r/'windows-compact/WpfUi-LICENSE.txt','Regain.WpfUi-LICENSE.txt')]:args+=['/resource:'+str(f)+','+name]
args+=['/resource:'+str(f)+',Regain.media.'+f.name for f in sorted((r/'windows-compact/media').glob('*.png'))]
args+=[str(f) for f in sorted((r/'windows-compact').glob('*.cs'))]
rsp=build/'compile.rsp';rsp.write_text('\n'.join('"'+s+'"' for s in args))
subprocess.run([str(dotnet),'exec',str(csc),'@'+str(rsp)],check=True)
if base:
 for f in base.rglob('*'):
  if not f.is_file() or f.name in {'Dhyan.dll','Dhyan.deps.json','START-HERE.txt'}:continue
  dest=out/f.relative_to(base);dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(f,dest)
 deps=json.loads((base/'Dhyan.deps.json').read_text())
 for entries in deps['targets'].values():
  old=next(key for key in entries if key.startswith('Dhyan/'));entries['Dhyan/25.0.0']=entries.pop(old)
 deps['libraries']['Dhyan/25.0.0']=deps['libraries'].pop(old)
 (out/'Dhyan.deps.json').write_text(json.dumps(deps,indent=2))
 (out/'START-HERE.txt').write_text(__import__('re').sub(r'Dhyan \d+', 'Dhyan 25', (base/'START-HERE.txt').read_text(),count=1))
 print('Compiled Dhyan 25 WPF with the existing x64 .NET desktop runtime:',out)
 raise SystemExit(0)
managed={'Dhyan.dll':{}};native={};resources={}
for name in ['Microsoft.NETCore.App.Runtime.win-x64','Microsoft.WindowsDesktop.App.Runtime.win-x64']:
 pack=packs/name;runtime=pack/'runtimes/win-x64'
 for kind,folder in [('runtime',runtime/'lib/net8.0'),('native',runtime/'native')]:
  for f in folder.rglob('*'):
   if f.is_file() and f.suffix.lower() not in {'.pdb','.xml'}:
    rel=f.relative_to(folder);dest=out/rel;dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(f,dest)
    if kind=='runtime':
     if len(rel.parts)>1 and f.name.endswith('.resources.dll'):resources[rel.as_posix()]={'locale':rel.parts[0]}
     else:managed[rel.as_posix()]={}
    else:native[rel.as_posix()]={}
 for fn in ['LICENSE.TXT','THIRD-PARTY-NOTICES.TXT']:
  if (pack/fn).exists():shutil.copy2(pack/fn,out/(name+'-'+fn))
shutil.copy2(z,out/'zxing.dll');managed['zxing.dll']={}
(out/'Dhyan.runtimeconfig.json').write_text(json.dumps({'runtimeOptions':{'tfm':'net8.0','includedFrameworks':[{'name':'Microsoft.NETCore.App','version':'8.0.32'},{'name':'Microsoft.WindowsDesktop.App','version':'8.0.32'}],'configProperties':{'System.Reflection.Metadata.MetadataUpdater.IsSupported':False}}},indent=2))
target='.NETCoreApp,Version=v8.0/win-x64';entry='Dhyan/25.0.0'
(out/'Dhyan.deps.json').write_text(json.dumps({'runtimeTarget':{'name':target,'signature':''},'compilationOptions':{},'targets':{target:{entry:{'runtime':managed,'native':native,'resources':resources}}},'libraries':{entry:{'type':'project','serviceable':False,'sha512':''}}},indent=2))
helper=build/'CreateHost.cs';helper.write_text('using Microsoft.NET.HostModel.AppHost;class CreateHost{static void Main(string[] a){HostWriter.CreateAppHost(a[0],a[1],"Dhyan.dll",System.IO.Path.GetExtension(a[0])==".exe",a[2]);}}')
hargs=['/nologo','/target:exe','/nostdlib+','/out:'+str(build/'CreateHost.dll')]+['/reference:'+str(f) for f in core.glob('*.dll')]+['/reference:'+str(sdk/'Microsoft.NET.HostModel.dll'),str(helper)]
hrsp=build/'host.rsp';hrsp.write_text('\n'.join('"'+s+'"' for s in hargs));subprocess.run([str(dotnet),'exec',str(csc),'@'+str(hrsp)],check=True)
shutil.copy2(sdk/'Microsoft.NET.HostModel.dll',build/'Microsoft.NET.HostModel.dll');(build/'CreateHost.runtimeconfig.json').write_text(json.dumps({'runtimeOptions':{'framework':{'name':'Microsoft.NETCore.App','version':'8.0.0'}}}))
subprocess.run([str(dotnet),'exec',str(build/'CreateHost.dll'),str(packs/'Microsoft.NETCore.App.Host.win-x64/runtimes/win-x64/native/apphost.exe'),str(out/'Dhyan.exe'),str(out/'Dhyan.dll')],check=True)
shutil.copy2(r/'windows-compact/ZXing-LICENSE.txt',out/'ZXing-LICENSE.txt')
shutil.copy2(r/'windows-compact/WpfUi-LICENSE.txt',out/'WpfUi-LICENSE.txt')
(out/'START-HERE.txt').write_text('Dhyan 25 — native Windows liquid glass edition\n\n1. Extract this entire folder to a permanent location.\n2. Quit the previous Dhyan from its tray menu.\n3. Open Dhyan.exe. Keep all supplied DLLs beside it.\n4. Approve this PC QR using your primary Android phone.\n\nWindows 10/11 x64. The complete .NET 8 desktop runtime is included.\nExisting history and protected keys remain in LocalAppData/RegainDhyan4.\nNo browser engine or WebView is used.\n')
print(json.dumps({'output':str(out),'files':len(list(out.rglob('*'))),'bytes':sum(f.stat().st_size for f in out.rglob('*') if f.is_file())},indent=2))
