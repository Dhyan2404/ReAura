#!/usr/bin/env python3
"""Full native release. Runtime packages are stored without a size target."""
import argparse,pathlib,zipfile,json,hashlib,shutil,struct
r=pathlib.Path(__file__).resolve().parent;p=argparse.ArgumentParser();p.add_argument('--output',required=True);a=p.parse_args();out=pathlib.Path(a.output).resolve();out.mkdir(parents=True,exist_ok=True)
checks=json.loads((r/'docs/test-results-10.1.json').read_text());assert sum(checks['checks'].values())==checks['automatedChecksPassed']==225
version='10.1.0';apk=out/f'Regain-Dhyan-{version}.apk';windows=out/'Regain-Dhyan-10.1-Windows';exe=windows/'Regain-Dhyan.exe'
for f in [apk,exe,windows/'PresentationFramework.dll',windows/'System.Private.CoreLib.dll',windows/'hostfxr.dll']:
 if not f.is_file():raise SystemExit('Build first: '+str(f))
# Verify the generated launcher is an x64 Windows GUI PE and every dependency exists.
buf=exe.read_bytes();pe=struct.unpack_from('<I',buf,0x3c)[0];assert buf[pe:pe+4]==b'PE\0\0';assert struct.unpack_from('<H',buf,pe+4)[0]==0x8664;assert struct.unpack_from('<H',buf,pe+24+68)[0]==2
deps=json.loads((windows/'Regain-Dhyan.deps.json').read_text());target=next(iter(deps['targets'].values()));entry=next(iter(target.values()))
for group in ['runtime','native','resources']:
 for name in entry.get(group,{}):
  if not (windows/name).is_file():raise SystemExit('Missing runtime dependency: '+name)
winzip=out/f'Regain-Dhyan-{version}-Windows-Full.zip'
with zipfile.ZipFile(winzip,'w',zipfile.ZIP_STORED) as z:
 for f in sorted(windows.rglob('*')):
  if f.is_file():z.write(f,(pathlib.PurePosixPath('Regain-Dhyan-10.1-Windows')/f.relative_to(windows)).as_posix())
ext=out/'Regain-Dhyan-Extension-14.1.0.zip'
with zipfile.ZipFile(ext,'w',zipfile.ZIP_DEFLATED,compresslevel=6) as z:
 for f in sorted((r/'extension').rglob('*')):
  if f.is_file() and not f.name.endswith('.source.js') and not any(x.startswith('.') for x in f.relative_to(r/'extension').parts):z.write(f,f.relative_to(r/'extension').as_posix())
source=out/f'Regain-Dhyan-{version}-Source.zip';exclude={'node_modules','build','private-signing','.git','.cache','__pycache__'}
with zipfile.ZipFile(source,'w',zipfile.ZIP_DEFLATED,compresslevel=6) as z:
 for f in sorted(r.rglob('*')):
  rel=f.relative_to(r)
  if not f.is_file() or any(part in exclude or part.startswith('.') for part in rel.parts):continue
  if f.suffix.lower() in {'.p12','.jks','.keystore','.log','.pyc'} or f.name=='signing-password.txt':continue
  if f.name.startswith('.env') and 'example' not in f.name:continue
  z.write(f,(pathlib.PurePosixPath('Regain-Dhyan-Source')/rel).as_posix())
for src,name in [('SETUP-10.1.md','Regain-Dhyan-10.1-Setup.md'),('VALIDATION-10.1.md','Regain-Dhyan-10.1-Validation.md'),('PROGRESS-21.md','Regain-Dhyan-21-Task-Progress.md'),('ORIGINAL-APP-AUDIT-10.1.md','Regain-Dhyan-Original-App-Audit.md')]:shutil.copy2(r/'docs'/src,out/name)
files=[apk,winzip,ext,source,*[out/n for n in ['Regain-Dhyan-10.1-Setup.md','Regain-Dhyan-10.1-Validation.md','Regain-Dhyan-21-Task-Progress.md','Regain-Dhyan-Original-App-Audit.md']]]
manifest={'release':version,'extension':'14.1.0','automatedChecksPassed':225,'selfContainedLauncherSmoke':'Not rerun in v10.1; PE and dependency validation passed','installedChromeSmoke':'Blocked by host socket restrictions','nativeHardwareTested':False,'windowsRuntime':'8.0.32 win-x64 Core and Windows Desktop, untrimmed','files':{f.name:{'bytes':f.stat().st_size,'sha256':hashlib.file_digest(f.open('rb'),'sha256').hexdigest()} for f in files}}
m=out/'Regain-Release-Manifest.json';m.write_text(json.dumps(manifest,indent=2)+'\n');complete=out/'Regain-Dhyan-10.1-Complete.zip'
with zipfile.ZipFile(complete,'w',zipfile.ZIP_STORED) as z:
 for f in [*files,m]:z.write(f,f.name)
for archive in [winzip,ext,source,complete]:
 with zipfile.ZipFile(archive) as z:
  bad=z.testzip()
  if bad:raise SystemExit('Corrupt archive member: '+bad)
  if any(any(term in n.lower() for term in ['private-signing/','signing-password.txt','.p12','.jks','/build/ui-']) for n in z.namelist()):raise SystemExit('Private material or internal screenshots in release')
with zipfile.ZipFile(ext) as z:assert json.loads(z.read('manifest.json'))['version']=='14.1.0';assert all(n in z.namelist() for n in ['liquid-10.css','vendor/liquidgl/liquidGL.js','vendor/liquidgl/LICENSE','vendor/liquidgl/PATCHES.md'])
with zipfile.ZipFile(apk) as z:assert not any(n.endswith(('.html','.js')) for n in z.namelist())
print(json.dumps({'complete':str(complete),'bytes':complete.stat().st_size,'files':[{f.name:f.stat().st_size} for f in [*files,m]],'dependencyAndArchiveChecks':'passed'},indent=2))
