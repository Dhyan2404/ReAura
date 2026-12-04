#!/usr/bin/env python3
"""Build without Gradle; needs JDK 17+, Android SDK platform 35 / build-tools 35."""
import argparse,os,pathlib,shutil,subprocess,zipfile,secrets
root=pathlib.Path(__file__).resolve().parent
p=argparse.ArgumentParser();p.add_argument('--platform',required=True);p.add_argument('--build-tools',required=True);p.add_argument('--output',default=str(root/'build'/'Regain-Dhyan.apk'));args=p.parse_args()
platform=pathlib.Path(args.platform).resolve();bt=pathlib.Path(args.build_tools).resolve();work=root/'build'/'android';work.mkdir(parents=True,exist_ok=True)
def run(*cmd):subprocess.run([str(x) for x in cmd],check=True)
def tool(name):return bt/(name+('.exe' if os.name=='nt' else ''))
for name in ['aapt2','zipalign']:
 if os.name!='nt':tool(name).chmod(0o755)
res=root/'android'/'res'; assets=work/'assets'
if assets.exists():shutil.rmtree(assets)
assets.mkdir(parents=True)
shutil.copytree(root/'shared/media',assets/'media',dirs_exist_ok=True)
shutil.copy2(root/'shared/firebase-defaults.json',assets/'firebase-defaults.json')
shutil.copytree(root/'extension/licenses',assets/'licenses',dirs_exist_ok=True)
run(tool('aapt2'),'compile','--dir',res,'-o',work/'resources.zip')
run(tool('aapt2'),'link','-o',work/'unsigned.apk','-I',platform/'android.jar','--manifest',root/'android'/'AndroidManifest.xml','-A',assets,'--auto-add-overlay','--java',work/'generated',work/'resources.zip')
classes=work/'classes'
if classes.exists():shutil.rmtree(classes)
classes.mkdir(exist_ok=True)
boot=os.pathsep.join([str(bt/'core-lambda-stubs.jar'),str(platform/'android.jar')])
zxing=root/'android/lib/zxing-core.jar'
if not zxing.exists():raise SystemExit('Restore android/lib/zxing-core.jar (ZXing core 3.5.3) before building.')
run('java','-m','jdk.compiler/com.sun.tools.javac.Main','-source','8','-target','8','-bootclasspath',boot,'-classpath',zxing,'-d',classes,*sorted((root/'android'/'src').rglob('*.java')),*sorted((work/'generated').rglob('*.java')))
dex=work/'dex';dex.mkdir(exist_ok=True)
run('java','-cp',bt/'lib'/'d8.jar','com.android.tools.r8.D8','--min-api','26','--lib',platform/'android.jar','--output',dex,*sorted(classes.rglob('*.class')),zxing)
with zipfile.ZipFile(work/'unsigned.apk','a',compression=zipfile.ZIP_DEFLATED) as z:
 for f in dex.glob('*.dex'):z.write(f,f.name)
run(tool('zipalign'),'-f','-p','4',work/'unsigned.apk',work/'aligned.apk')
private=root/'private-signing';private.mkdir(exist_ok=True);key=private/'regain-dhyan.p12';pw=private/'signing-password.txt'
if not key.exists():
 pw.write_text(secrets.token_urlsafe(32));pw.chmod(0o600)
 run('keytool','-genkeypair','-alias','regain-dhyan','-keystore',key,'-storetype','PKCS12','-storepass:file',pw,'-keypass:file',pw,'-keyalg','RSA','-keysize','3072','-validity','10000','-dname','CN=Dhyan Patel, OU=Personal Regain, O=Personal, C=IN')
out=pathlib.Path(args.output);out.parent.mkdir(parents=True,exist_ok=True)
run('java','-jar',bt/'lib'/'apksigner.jar','sign','--ks',key,'--ks-key-alias','regain-dhyan','--ks-pass','file:'+str(pw),'--out',out,work/'aligned.apk')
run('java','-jar',bt/'lib'/'apksigner.jar','verify','--verbose','--print-certs',out)
print('APK:',out)
