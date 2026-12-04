#!/usr/bin/env python3
"""Native Android view checks in Robolectric/Skia. Not a physical-device benchmark.
First build the Android app, then resolve tests/android-runtime/pom.xml dependencies.
"""
import argparse, os, pathlib, subprocess, urllib.parse, zipfile

p = argparse.ArgumentParser()
p.add_argument('--platform', required=True)
p.add_argument('--deps', required=True)
p.add_argument('--output')
a = p.parse_args()
root = pathlib.Path(__file__).resolve().parents[1]
deps = pathlib.Path(a.deps).resolve()
classes = root / 'build/android-ui-tests'
classes.mkdir(parents=True, exist_ok=True)
for aar in deps.glob('*.aar'):
    with zipfile.ZipFile(aar) as archive:
        if 'classes.jar' in archive.namelist():
            (classes / (aar.stem + '-classes.jar')).write_bytes(archive.read('classes.jar'))
config = classes / 'com/android/tools/test_config.properties'
config.parent.mkdir(parents=True, exist_ok=True)
config.write_text(
    f'android_merged_manifest={root}/android/AndroidManifest.xml\n'
    f'android_merged_resources={root}/android/res\n'
    f'android_merged_assets={root}/build/android/assets\n'
    f'android_resource_apk={root}/build/android/unsigned.apk\n'
    'android_custom_package=com.dhyan.regain.v4\n')
cp = os.pathsep.join(map(str, [classes, root / 'build/android/classes',
    root / 'android/lib/zxing-core.jar', *sorted(deps.glob('*.jar')),
    *sorted(classes.glob('*.jar')), pathlib.Path(a.platform).resolve() / 'android.jar']))
subprocess.run(['java', '-m', 'jdk.compiler/com.sun.tools.javac.Main', '-cp', cp,
    '-d', str(classes), str(root / 'tests/android-runtime/NativeUiRuntimeTest.java')], check=True)
proxy = urllib.parse.urlparse(os.environ.get('HTTPS_PROXY', ''))
network = []
if proxy.hostname:
    for scheme in ['http', 'https']:
        network += [f'-D{scheme}.proxyHost={proxy.hostname}', f'-D{scheme}.proxyPort={proxy.port or 80}']
output = pathlib.Path(a.output).resolve() if a.output else root / 'build/ui16'
subprocess.run(['java', '--add-opens=java.base/java.lang=ALL-UNNAMED',
    '--add-opens=java.base/java.util=ALL-UNNAMED', '--add-opens=java.base/java.io=ALL-UNNAMED',
    *network, '-Drobolectric.dependency.repo.url=https://repo.maven.apache.org/maven2',
    f'-Ddhyan.ui.output={output}', '-cp', cp, 'org.junit.runner.JUnitCore',
    'com.dhyan.regain.v4.NativeUiRuntimeTest'], check=True, cwd=root)
