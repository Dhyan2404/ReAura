from pathlib import Path
import hashlib, zipfile
root=Path(__file__).resolve().parent
out=root.parent.parent/'deliverables'
apk=out/'Stillpoint-26.0.0.apk'
archive=out/'Stillpoint-26.0.0-Source.zip'
excluded={'build','private-signing','node_modules','.git','.cache','__pycache__'}
with zipfile.ZipFile(archive,'w',zipfile.ZIP_DEFLATED,compresslevel=6) as z:
 for p in sorted(root.rglob('*')):
  rel=p.relative_to(root)
  if not p.is_file() or any(k in excluded or k.startswith('.') for k in rel.parts): continue
  if p.suffix.lower() in {'.p12','.jks','.keystore','.log','.pyc'} or p.name=='signing-password.txt': continue
  z.write(p,'Regain-Dhyan-Source/'+rel.as_posix())
for path in (apk,archive):
 with zipfile.ZipFile(path) as z:
  assert z.testzip() is None
  assert not any(any(t in n.lower() for t in ('private-signing/','signing-password','.p12','.jks')) for n in z.namelist())
  if path==apk:
   assert 'classes.dex' in z.namelist() and 'AndroidManifest.xml' in z.namelist()
   assert not any(n.endswith(('.js','.html')) for n in z.namelist())
 with path.open('rb') as f: print(path.name,path.stat().st_size,hashlib.file_digest(f,'sha256').hexdigest())
