import os
import sys
import shutil
import zipfile
import subprocess
from pathlib import Path

SRC_ROOT = r'D:\04-profile\test\house_pro\code\server\src\main\java'
RES_ROOT = r'D:\04-profile\test\house_pro\code\server\src\main\resources'
ORIGINAL_JAR = r'C:\tmp\housepro-server.jar'
WORK_DIR = r'D:\04-profile\test\house_pro\tools\rebuild'
EXTRACT_DIR = os.path.join(WORK_DIR, 'extract')
CLASSES_DIR = os.path.join(WORK_DIR, 'classes')
OUTPUT_JAR = os.path.join(WORK_DIR, 'house-pro-server.jar')
JAVAC = r'C:\Program Files\Java\jdk-17\bin\javac.exe'

def clean_and_make(d):
    if os.path.exists(d):
        shutil.rmtree(d)
    os.makedirs(d, exist_ok=True)

clean_and_make(WORK_DIR)
clean_and_make(EXTRACT_DIR)
clean_and_make(CLASSES_DIR)

print('Extracting original jar...')
with zipfile.ZipFile(ORIGINAL_JAR, 'r') as z:
    z.extractall(EXTRACT_DIR)

print('Collecting source files...')
src_root = Path(SRC_ROOT)
java_files = [str(p) for p in src_root.rglob('*.java')]
if not java_files:
    print('No java files found')
    sys.exit(1)

lib_dir = os.path.join(EXTRACT_DIR, 'BOOT-INF', 'lib')
classes_entry = os.path.join(EXTRACT_DIR, 'BOOT-INF', 'classes')
jar_files = [str(p) for p in Path(lib_dir).glob('*.jar')]
lombok_jars = [j for j in jar_files if 'lombok' in os.path.basename(j).lower()]
if not lombok_jars:
    m2_lombok = list(Path(r'C:\\Users\\CMIT\\.m2\\repository\\org\\projectlombok\\lombok').rglob('lombok-*.jar'))
    if m2_lombok:
        lombok_jars = [str(m2_lombok[0])]
if not lombok_jars:
    print('Lombok jar not found')
    sys.exit(1)
processorpath = lombok_jars[0]

cp = ';'.join(jar_files + [processorpath, classes_entry])

lombok_jars = [j for j in jar_files if 'lombok' in os.path.basename(j).lower()]
if not lombok_jars:
    m2_lombok = list(Path(r'C:\\Users\\CMIT\\.m2\\repository\\org\\projectlombok\\lombok').rglob('lombok-*.jar'))
    if m2_lombok:
        lombok_jars = [str(m2_lombok[0])]
if not lombok_jars:
    print('Lombok jar not found')
    sys.exit(1)
processorpath = lombok_jars[0]

argfile = os.path.join(WORK_DIR, 'javac_args.txt')
with open(argfile, 'w', encoding='utf-8') as f:
    f.write('-encoding\nUTF-8\n')
    f.write('-parameters\n')
    f.write('-cp\n')
    f.write(cp.replace('\\', '/') + '\n')
    f.write('-processorpath\n')
    f.write(processorpath.replace('\\', '/') + '\n')
    f.write('-d\n')
    f.write(CLASSES_DIR.replace('\\', '/') + '\n')
    for jf in java_files:
        f.write(jf.replace('\\', '/') + '\n')

print(f'Compiling {len(java_files)} source files...')
result = subprocess.run([JAVAC, f'@{argfile}'], capture_output=True, text=True)
if result.returncode != 0:
    print('javac stdout:', result.stdout)
    print('javac stderr:', result.stderr)
    sys.exit(1)
print('Compile OK')

if os.path.isdir(RES_ROOT):
    print('Copying resources...')
    for p in Path(RES_ROOT).rglob('*'):
        if p.is_file():
            rel = p.relative_to(RES_ROOT)
            dest = Path(CLASSES_DIR) / rel
            dest.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(p, dest)

print('Repackaging jar...')
with zipfile.ZipFile(ORIGINAL_JAR, 'r') as src, zipfile.ZipFile(OUTPUT_JAR, 'w', zipfile.ZIP_DEFLATED) as dst:
    for item in src.infolist():
        if item.filename.startswith('BOOT-INF/classes/'):
            continue
        dst.writestr(item, src.read(item.filename))
    classes_base = Path(CLASSES_DIR)
    for p in classes_base.rglob('*'):
        if p.is_file():
            rel = p.relative_to(classes_base).as_posix()
            arcname = 'BOOT-INF/classes/' + rel
            dst.write(p, arcname)

print('Output jar:', OUTPUT_JAR)
DOCKERFILE = os.path.join(WORK_DIR, 'Dockerfile')
with open(DOCKERFILE, 'w', encoding='utf-8') as f:
    f.write('FROM eclipse-temurin:17-jre\n')
    f.write('WORKDIR /app\n')
    f.write('COPY classes /app/classes\n')
    f.write('COPY extract/BOOT-INF/lib /app/lib\n')
    f.write('EXPOSE 8080\n')
    f.write('ENTRYPOINT ["java", "-cp", "/app/classes:/app/lib/*", "com.housepro.server.HouseProApplication"]\n')
print('Generated Dockerfile:', DOCKERFILE)
