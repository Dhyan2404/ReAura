#!/usr/bin/env python3
"""Package compact Windows output and the bundled extension after npm run build."""
import argparse,pathlib,shutil,zipfile,json,hashlib
root=pathlib.Path(__file__).resolve().parent
p=argparse.ArgumentParser();p.add_argument('--compiled',required=True);p.add_argument('--webview-sdk',help='Official WebView2 NuGet extraction; needed for manually compiled EXE');p.add_argument('--output',default=str(root/'build/releases'));a=p.parse_args();out=pathlib.Path(a.output).resolve();out.mkdir(parents=True,exist_ok=True)
stage=out/'windows-stage'/'Regain-Dhyan';shutil.rmtree(stage.parent,ignore_errors=True);shutil.copytree(pathlib.Path(a.compiled).resolve(),stage)
if a.webview_sdk:
 sdk=pathlib.Path(a.webview_sdk).resolve()
 for f in ['Microsoft.Web.WebView2.Core.dll','Microsoft.Web.WebView2.WinForms.dll']:shutil.copy2(sdk/'lib/net462'/f,stage/f)
 shutil.copy2(sdk/'runtimes/win-x64/native/WebView2Loader.dll',stage/'WebView2Loader.dll')
 for f in ['LICENSE.txt','NOTICE.txt']:shutil.copy2(sdk/f,stage/('WebView2-'+f))
shutil.copytree(root/'windows-compact/media',stage/'media',dirs_exist_ok=True)
web=stage/'web';web.mkdir(exist_ok=True)
for n in ['index.html','style.css','liquid.css','upgrade.css','app.bundle.js']:shutil.copy2(root/'shared'/n,web/n)
shutil.copytree(root/'shared/media',web/'media',dirs_exist_ok=True);shutil.copy2(root/'windows-compact/bridge.js',stage/'bridge.js');shutil.copy2(root/'docs/SETUP-5.md',stage/'READ-ME.md')
for doc in ['VALIDATION-5.md','ORIGINAL-APP-AUDIT-5.md']:shutil.copy2(root/'docs'/doc,stage/doc)
(stage/'Regain-Dhyan.exe.config').write_text('<?xml version="1.0"?><configuration><startup><supportedRuntime version="v4.0" sku=".NETFramework,Version=v4.8"/></startup></configuration>')
manifest={}
for source,name,prefix in [(stage,'Regain-Dhyan-5.0.0-Windows-Compact.zip','Regain-Dhyan'),(root/'extension','Regain-Dhyan-Extension-10.0.0.zip','')]:
 files=[f for f in sorted(source.rglob('*')) if f.is_file() and not f.name.endswith('.source.js')]
 with zipfile.ZipFile(out/name,'w',zipfile.ZIP_DEFLATED,compresslevel=9) as z:
  for f in files:z.write(f,str(pathlib.PurePosixPath(prefix)/f.relative_to(source)))
 manifest[name]={'bytes':(out/name).stat().st_size,'extractedBytes':sum(f.stat().st_size for f in files),'sha256':hashlib.sha256((out/name).read_bytes()).hexdigest()}
(out/'Regain-Release-Manifest.json').write_text(json.dumps(manifest,indent=2));print(json.dumps(manifest,indent=2))
