#!/usr/bin/env python3
"""Cross-compile the native Windows Forms app with explicit .NET 4.8 and ZXing references."""
import argparse,pathlib,subprocess
p=argparse.ArgumentParser();p.add_argument('--dotnet',required=True);p.add_argument('--csc',required=True);p.add_argument('--references',required=True);p.add_argument('--zxing',required=True);p.add_argument('--output',required=True);a=p.parse_args()
r=pathlib.Path(__file__).resolve().parent;out=pathlib.Path(a.output).resolve();out.parent.mkdir(parents=True,exist_ok=True);work=r/'build/windows-native';work.mkdir(parents=True,exist_ok=True)
args=['/nologo','/target:winexe','/platform:x64','/langversion:latest','/optimize+','/nostdlib+','/out:'+str(out),'/win32manifest:'+str(r/'windows-compact/app.manifest'),'/win32icon:'+str(r/'windows-compact/app.ico')]
args+=['/reference:'+str(x.resolve()) for x in pathlib.Path(a.references).glob('*.dll') if x.name not in ['System.EnterpriseServices.Thunk.dll','System.EnterpriseServices.Wrapper.dll']]
z=pathlib.Path(a.zxing).resolve();args+=['/reference:'+str(z),'/resource:'+str(z)+',Regain.zxing.dll']
for path,name in [(r/'shared/firebase-defaults.json','Regain.firebase-defaults.json'),(r/'windows-compact/ZXing-LICENSE.txt','Regain.ZXing-LICENSE.txt')]:args.append('/resource:'+str(path)+','+name)
args+=['/resource:'+str(x)+',Regain.media.'+x.name for x in sorted((r/'windows-compact/media').glob('*.png'))]
args+=[str(x) for x in sorted((r/'windows-compact').glob('*.cs'))]
rsp=work/'compile.rsp';rsp.write_text('\n'.join('"'+x+'"' for x in args)+'\n')
subprocess.run([str(pathlib.Path(a.dotnet).resolve()),'exec',str(pathlib.Path(a.csc).resolve()),'@'+str(rsp)],check=True)
print('Native Windows executable:',out)
