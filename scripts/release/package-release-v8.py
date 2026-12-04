#!/usr/bin/env python3
"""Package native v8 binaries and the v12 extension. Private keys and screenshots stay out."""
import argparse,pathlib,zipfile,json,hashlib,shutil
r=pathlib.Path(__file__).resolve().parent;p=argparse.ArgumentParser();p.add_argument('--output',required=True);a=p.parse_args();out=pathlib.Path(a.output).resolve();out.mkdir(parents=True,exist_ok=True)
version='8.0.0';apk=out/f'Regain-Dhyan-{version}.apk';exe=out/f'Regain-Dhyan-{version}-Windows-Native.exe'
for f in [apk,exe]:
 if not f.is_file():raise SystemExit('Build first: '+str(f))
ext=out/'Regain-Dhyan-Extension-12.0.0.zip'
with zipfile.ZipFile(ext,'w',zipfile.ZIP_DEFLATED,compresslevel=9) as z:
 for f in sorted((r/'extension').rglob('*')):
  if f.is_file() and not f.name.endswith('.source.js') and not any(x.startswith('.') for x in f.relative_to(r/'extension').parts):z.write(f,f.relative_to(r/'extension').as_posix())
source=out/f'Regain-Dhyan-{version}-Source.zip'
exclude={'node_modules','build','private-signing','.git','.cache','__pycache__'}
with zipfile.ZipFile(source,'w',zipfile.ZIP_DEFLATED,compresslevel=9) as z:
 for f in sorted(r.rglob('*')):
  rel=f.relative_to(r)
  if not f.is_file() or any(part in exclude for part in rel.parts):continue
  if f.suffix.lower() in {'.p12','.jks','.keystore','.log','.pyc'} or f.name=='signing-password.txt':continue
  if f.name.startswith('.env') and 'example' not in f.name:continue
  if any(part.startswith('.') for part in rel.parts):continue
  z.write(f,(pathlib.PurePosixPath('Regain-Dhyan-Source')/pathlib.PurePosixPath(rel.as_posix())).as_posix())
for src,name in [('SETUP-8.md','Regain-Dhyan-8-Setup.md'),('VALIDATION-8.md','Regain-Dhyan-8-Validation.md'),('PROGRESS-21.md','Regain-Dhyan-21-Task-Progress.md'),('ORIGINAL-APP-AUDIT-8.md','Regain-Dhyan-Original-App-Audit.md')]:shutil.copy2(r/'docs'/src,out/name)
files=[apk,exe,ext,source,*[out/n for n in ['Regain-Dhyan-8-Setup.md','Regain-Dhyan-8-Validation.md','Regain-Dhyan-21-Task-Progress.md','Regain-Dhyan-Original-App-Audit.md']]]
manifest={'release':version,'extension':'12.0.0','checksPassed':179,'nativeHardwareTested':False,'files':{f.name:{'bytes':f.stat().st_size,'sha256':hashlib.sha256(f.read_bytes()).hexdigest()} for f in files}}
m=out/'Regain-Release-Manifest.json';m.write_text(json.dumps(manifest,indent=2)+'\n')
complete=out/'Regain-Dhyan-8-Complete.zip'
with zipfile.ZipFile(complete,'w',zipfile.ZIP_DEFLATED,compresslevel=9) as z:
 for f in [*files,m]:z.write(f,f.name)
for archive in [ext,source,complete]:
 with zipfile.ZipFile(archive) as z:
  bad=z.testzip()
  if bad:raise SystemExit('Corrupt archive member: '+bad)
  if any(any(term in n.lower() for term in ['private-signing/','signing-password.txt','.p12','.jks','/build/ui-v8/']) for n in z.namelist()):raise SystemExit('Private material or UI screenshots in release')
with zipfile.ZipFile(ext) as z:
 assert 'manifest.json' in z.namelist()
 assert json.loads(z.read('manifest.json'))['version']=='12.0.0'
with zipfile.ZipFile(apk) as z:
 assert not any(n.endswith(('.html','.js')) for n in z.namelist())
print(json.dumps({'complete':str(complete),'bytes':complete.stat().st_size,'files':[{f.name:f.stat().st_size} for f in [*files,m]]},indent=2))
