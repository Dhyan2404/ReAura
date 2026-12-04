#!/usr/bin/env python3
"""Run npm ci && npm run build first. Pass an official Electron Windows x64 ZIP."""
import argparse,pathlib,shutil,zipfile
root=pathlib.Path(__file__).resolve().parent
p=argparse.ArgumentParser();p.add_argument('--electron-zip',required=True);p.add_argument('--output',default=str(root/'build/releases'));a=p.parse_args();out=pathlib.Path(a.output).resolve();out.mkdir(parents=True,exist_ok=True)
stage=out/'Regain-Dhyan-Windows';stage.mkdir(exist_ok=True)
with zipfile.ZipFile(a.electron_zip) as z:z.extractall(stage)
exe=stage/'electron.exe'
if exe.exists():exe.rename(stage/'Regain-Dhyan.exe')
app=stage/'resources/app';app.mkdir(parents=True,exist_ok=True)
for f in (root/'desktop').iterdir():
 if f.is_file():shutil.copy2(f,app/f.name)
web=app/'web';web.mkdir(exist_ok=True)
for n in ['index.html','style.css','liquid.css','app.bundle.js']:shutil.copy2(root/'shared'/n,web/n)
shutil.copytree(root/'shared/media',web/'media',dirs_exist_ok=True)
for n in ['widget.html','widget.css','widget.js']:shutil.copy2(root/'desktop'/n,web/n)
shutil.copy2(root/'extension/icon128.png',app/'icon128.png')
shutil.copy2(root/'docs/SETUP-3.md',stage/'READ-ME.md')
for source,target,prefix in [(stage,out/'Regain-Dhyan-3.0.0-Windows.zip','Regain-Dhyan'),(root/'extension',out/'Regain-Dhyan-Extension-8.0.0.zip','')]:
 with zipfile.ZipFile(target,'w',zipfile.ZIP_DEFLATED,compresslevel=6) as z:
  for f in sorted(source.rglob('*')):
   if f.is_file():z.write(f,str(pathlib.PurePosixPath(prefix)/f.relative_to(source)))
print('Packaged Windows and extension releases.')
