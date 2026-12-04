from pathlib import Path
import zipfile,struct,json,hashlib,shutil
r=Path(__file__).resolve().parent;out=r.parent.parent/'deliverables';win=out/'Dhyan-24.0.0-Windows'
exe=(win/'Dhyan.exe').read_bytes();pe=struct.unpack_from('<I',exe,60)[0]
assert exe[pe:pe+4]==b'PE\0\0' and struct.unpack_from('<H',exe,pe+4)[0]==0x8664
assert struct.unpack_from('<H',exe,pe+24+68)[0]==2 and b'Dhyan.dll' in exe
entry=next(iter(next(iter(json.loads((win/'Dhyan.deps.json').read_text())['targets'].values())).values()))
names={'Dhyan.exe','Dhyan.runtimeconfig.json','Dhyan.deps.json','START-HERE.txt','ZXing-LICENSE.txt','WpfUi-LICENSE.txt'}
for group in ['runtime','native','resources']:names.update(entry.get(group,{}))
names.update(p.name for p in win.glob('Microsoft.*-*.TXT'))
with zipfile.ZipFile(out/'Dhyan-24.0.0-Windows-Full.zip','w',zipfile.ZIP_STORED) as z:
 for name in sorted(names):
  assert (win/name).is_file(),name
  z.write(win/name,'Dhyan-24-Windows/'+name)
with zipfile.ZipFile(out/'Dhyan-Extension-27.0.0.zip','w',zipfile.ZIP_DEFLATED,compresslevel=6) as z:
 for p in sorted((r/'extension').rglob('*')):
  rel=p.relative_to(r/'extension')
  if p.is_file() and not p.name.endswith('.source.js') and not any(x.startswith('.') for x in rel.parts):z.write(p,rel.as_posix())
exclude={'node_modules','build','private-signing','.git','.cache','__pycache__'}
with zipfile.ZipFile(out/'Dhyan-24.0.0-Source.zip','w',zipfile.ZIP_DEFLATED,compresslevel=6) as z:
 for p in sorted(r.rglob('*')):
  rel=p.relative_to(r)
  if not p.is_file() or any(x in exclude or x.startswith('.') for x in rel.parts):continue
  if p.suffix.lower() in {'.p12','.jks','.keystore','.log','.pyc'} or p.name=='signing-password.txt':continue
  z.write(p,'Regain-Dhyan-Source/'+rel.as_posix())
artifacts=[out/'Dhyan-24.0.0.apk',out/'Dhyan-24.0.0-Windows-Full.zip',out/'Dhyan-Extension-27.0.0.zip',out/'Dhyan-24.0.0-Source.zip']
for p in artifacts:
 with zipfile.ZipFile(p) as z:
  assert z.testzip() is None
  assert not any(any(term in n.lower() for term in ['private-signing/','signing-password.txt','.p12','.jks','/build/ui-']) for n in z.namelist())
with zipfile.ZipFile(artifacts[0]) as z:
 assert not any(n.endswith(('.html','.js')) for n in z.namelist())
 assert 'assets/media/Inter-OFL.txt' in z.namelist()
with zipfile.ZipFile(artifacts[2]) as z:
 assert json.loads(z.read('manifest.json'))['version']=='27.0.0'
 assert 'vendor/liquidgl/LICENSE' in z.namelist() and 'media/Inter-Regular.ttf' in z.namelist()
preview=r/'build/ui24/concept-native-today.png'
if preview.is_file():shutil.copy2(preview,out/'Dhyan-24.0.0-Native-Preview.png')
print(json.dumps({'windowsDeclaredFiles':len(names),'files':[{'name':p.name,'bytes':p.stat().st_size,'sha256':hashlib.sha256(p.read_bytes()).hexdigest()} for p in artifacts]},indent=2))
