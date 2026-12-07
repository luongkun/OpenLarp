# Reproduces src/main/java from crackme.medium.jar.
#
# Requirements: JDK 21+ (javac/java), Python 3, the ASM 9.x jars (asm, asm-tree, asm-analysis, asm-commons, asm-util),
# Vineflower 1.11.1, Yarn 1.21.11+build.6 mappings.tiny and the Yarn-named Minecraft 1.21.11 merged jar
# (all available from Maven Central / maven.fabricmc.net or a Loom cache).
param(
    [Parameter(Mandatory)] [string] $InputJar,
    [Parameter(Mandatory)] [string] $AsmClasspath,   # ';'-separated ASM jars
    [Parameter(Mandatory)] [string] $Vineflower,     # vineflower-1.11.1.jar
    [Parameter(Mandatory)] [string] $YarnTiny,       # mappings/mappings.tiny from yarn-1.21.11+build.6-v2.jar
    [Parameter(Mandatory)] [string] $MinecraftNamed, # minecraft-merged-1.21.11 (yarn-named) jar
    [string] $Work = "$PSScriptRoot\..\build\pipeline"
)
$ErrorActionPreference = 'Stop'
New-Item -ItemType Directory -Force $Work | Out-Null

# 1. strip opaque predicates / keyed operators / admission stubs, remap intermediary -> yarn
java -cp $AsmClasspath "$PSScriptRoot\Deobf.java" $InputJar "$Work\stage1.jar" $YarnTiny

# 2. identifier recovery (curated maps first, heuristics for the rest)
#    members.map = semantic method names (generated from names/*.txt by names_to_map.py)
$maps = @("$PSScriptRoot\manual.map", "$PSScriptRoot\classes.map", "$PSScriptRoot\core.map", "$PSScriptRoot\members.map") -join ','
java -cp $AsmClasspath "$PSScriptRoot\Renamer.java" "$Work\stage1.jar" "$Work\stage2.jar" $maps $MinecraftNamed "$Work\rename_report.txt"

# 3. decompile
if (Test-Path "$Work\src") { Remove-Item -Recurse -Force "$Work\src" }
New-Item -ItemType Directory "$Work\src" | Out-Null
java -jar $Vineflower -dgs=1 -rsy=1 -rbr=1 -log=WARN "-e=$MinecraftNamed" "$Work\stage2.jar" "$Work\src"

# 4. local variable / parameter naming
python -I "$PSScriptRoot\polish.py" "$Work\src"

# 5. the protection runtime is dead after step 1/2 (see docs/RECONSTRUCTION.md)
Remove-Item -Recurse -Force "$Work\src\com\larpclient\protection"
Write-Host "Sources written to $Work\src"

# 6. copy $Work\src\com into ..\src\main\java, then repair decompiler artifacts until the build is clean:
#      repeat 2x:  gradlew compileJava  ->  python -I compile_fix.py <javac log>
#      python -I manual_fixes.py ..\src\main\java
#      repeat until clean:  gradlew compileJava  ->  python -I compile_fix.py <javac log>
# 7. gradlew build ; python -I verify_jar.py <original jar> build\libs\larp-client-2.2.6.jar
